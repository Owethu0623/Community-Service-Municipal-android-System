package com.municipal.msmp.core.storage

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.UUID

/**
 * Result of validating and copying a picked photograph into application-managed internal storage.
 */
sealed class StoredAttachmentResult {
    data class Success(
        val fileName: String,
        val relativeStoragePath: String,
        val mimeType: String,
        val fileSizeBytes: Long
    ) : StoredAttachmentResult()

    data class ValidationError(val message: String) : StoredAttachmentResult()
}

/**
 * Copies user-picked image URIs into application-managed internal storage under
 * `filesDir/maintenance_attachments/` after verifying format, size, and path confinement.
 *
 * Temporary picker `content://` URIs are never stored directly as permanent database references.
 * Structured cleanly so Module 6 (Document Management) can adopt this storage root later.
 */
class AttachmentStorageManager(
    context: Context
) {
    private val appContext = context.applicationContext
    private val baseAttachmentsDir: File = File(appContext.filesDir, BASE_DIRECTORY_NAME).apply {
        mkdirs()
    }

    fun copyPickedImageToManagedStorage(uri: Uri): StoredAttachmentResult {
        val resolver = appContext.contentResolver
        val rawMimeType = resolver.getType(uri)?.lowercase(Locale.US)
        val originalName = queryDisplayName(uri) ?: "photo_${System.currentTimeMillis()}.jpg"
        val resolvedMime = resolveSupportedMimeType(rawMimeType, originalName)
            ?: return StoredAttachmentResult.ValidationError(
                "Unsupported image format for \"$originalName\". Please choose JPG, PNG, or WEBP."
            )

        val extension = extensionForMime(resolvedMime)
        val generatedName = "img_${UUID.randomUUID()}.$extension"
        val relativePath = "$BASE_DIRECTORY_NAME/$generatedName"
        val destinationFile = resolveManagedFile(relativePath)
            ?: return StoredAttachmentResult.ValidationError("Invalid storage destination path.")

        return try {
            var totalBytes = 0L
            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destinationFile).use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        totalBytes += read
                        if (totalBytes > MAX_ATTACHMENT_SIZE_BYTES) {
                            output.flush()
                            destinationFile.delete()
                            return StoredAttachmentResult.ValidationError(
                                "\"$originalName\" exceeds the 5 MB photograph limit."
                            )
                        }
                        output.write(buffer, 0, read)
                    }
                    output.flush()
                }
            } ?: return StoredAttachmentResult.ValidationError(
                "Unable to read selected image \"$originalName\"."
            )

            if (totalBytes <= 0L) {
                destinationFile.delete()
                return StoredAttachmentResult.ValidationError("Selected image \"$originalName\" is empty.")
            }

            StoredAttachmentResult.Success(
                fileName = sanitizeDisplayFileName(originalName, extension),
                relativeStoragePath = relativePath,
                mimeType = resolvedMime,
                fileSizeBytes = totalBytes
            )
        } catch (exception: Exception) {
            destinationFile.delete()
            StoredAttachmentResult.ValidationError(
                exception.message ?: "Unable to copy photograph into local storage."
            )
        }
    }

    fun resolveManagedFile(relativeStoragePath: String): File? {
        val cleanRelative = relativeStoragePath.trimStart('/')
        if (!cleanRelative.startsWith("$BASE_DIRECTORY_NAME/")) return null
        val candidate = File(appContext.filesDir, cleanRelative)
        val baseCanonical = baseAttachmentsDir.canonicalPath
        val candidateCanonical = candidate.canonicalPath
        if (!candidateCanonical.startsWith("$baseCanonical${File.separator}")) {
            return null
        }
        return candidate
    }

    fun deleteManagedFile(relativeStoragePath: String): Boolean {
        val target = resolveManagedFile(relativeStoragePath) ?: return false
        return if (target.exists()) target.delete() else false
    }

    private fun queryDisplayName(uri: Uri): String? {
        appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) return cursor.getString(idx)
                }
            }
        return uri.lastPathSegment
    }

    companion object {
        const val BASE_DIRECTORY_NAME = "maintenance_attachments"
        const val MAX_ATTACHMENT_SIZE_BYTES = 5L * 1024L * 1024L
        const val MAX_ATTACHMENTS_PER_REQUEST = 5

        private val SUPPORTED_MIMES = setOf("image/jpeg", "image/jpg", "image/png", "image/webp")

        fun resolveSupportedMimeType(mimeType: String?, fileName: String): String? {
            if (mimeType != null && SUPPORTED_MIMES.contains(mimeType.lowercase(Locale.US))) {
                return if (mimeType.equals("image/jpg", ignoreCase = true)) "image/jpeg" else mimeType.lowercase(Locale.US)
            }
            return when (fileName.substringAfterLast('.', "").lowercase(Locale.US)) {
                "jpg", "jpeg" -> "image/jpeg"
                "png" -> "image/png"
                "webp" -> "image/webp"
                else -> null
            }
        }

        fun isValidAttachmentMetadata(mimeType: String, fileSizeBytes: Long): Boolean {
            return SUPPORTED_MIMES.contains(mimeType.lowercase(Locale.US)) &&
                fileSizeBytes in 1L..MAX_ATTACHMENT_SIZE_BYTES
        }

        private fun extensionForMime(mimeType: String): String = when (mimeType) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }

        private fun sanitizeDisplayFileName(rawName: String, fallbackExt: String): String {
            val base = rawName.substringAfterLast('/').substringAfterLast('\\').trim()
            return if (base.isBlank()) "photo.$fallbackExt" else base.take(80)
        }
    }
}
