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
    private val baseBookingDocsDir: File = File(appContext.filesDir, BOOKING_DOCS_DIRECTORY_NAME).apply {
        mkdirs()
    }
    private val baseRecruitmentDocsDir: File = File(appContext.filesDir, RECRUITMENT_DOCS_DIRECTORY_NAME).apply {
        mkdirs()
    }
    private val baseFinanceProofsDir: File = File(appContext.filesDir, FINANCE_PROOFS_DIRECTORY_NAME).apply {
        mkdirs()
    }
    private val baseDocumentCentreDir: File = File(appContext.filesDir, DOCUMENT_CENTRE_DIRECTORY_NAME).apply {
        mkdirs()
    }
    private val baseComplaintEvidenceDir: File = File(appContext.filesDir, COMPLAINT_EVIDENCE_DIRECTORY_NAME).apply {
        mkdirs()
    }
    private val baseAppealEvidenceDir: File = File(appContext.filesDir, APPEAL_EVIDENCE_DIRECTORY_NAME).apply {
        mkdirs()
    }
    private val baseFleetDocsDir: File = File(appContext.filesDir, FLEET_DOCS_DIRECTORY_NAME).apply {
        mkdirs()
    }
    private val baseProjectAttachmentsDir: File = File(appContext.filesDir, PROJECT_ATTACHMENTS_DIRECTORY_NAME).apply {
        mkdirs()
    }
    private val baseProcurementDocsDir: File = File(appContext.filesDir, PROCUREMENT_DOCS_DIRECTORY_NAME).apply {
        mkdirs()
    }
    private val baseComplianceEvidenceDir: File = File(appContext.filesDir, COMPLIANCE_EVIDENCE_DIRECTORY_NAME).apply {
        mkdirs()
    }
    private val basePerformanceEvidenceDir: File = File(appContext.filesDir, PERFORMANCE_EVIDENCE_DIRECTORY_NAME).apply {
        mkdirs()
    }
    private val baseFieldTaskEvidenceDir: File = File(appContext.filesDir, FIELD_TASK_EVIDENCE_DIRECTORY_NAME).apply {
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
        return copyStreamToRelativePath(
            uri = uri,
            originalName = originalName,
            resolvedMime = resolvedMime,
            extension = extension,
            relativePath = relativePath,
            maxBytes = MAX_ATTACHMENT_SIZE_BYTES,
            limitLabel = "5 MB photograph limit"
        )
    }

    fun copyPickedBookingDocumentToManagedStorage(uri: Uri): StoredAttachmentResult {
        val resolver = appContext.contentResolver
        val rawMimeType = resolver.getType(uri)?.lowercase(Locale.US)
        val originalName = queryDisplayName(uri) ?: "document_${System.currentTimeMillis()}.pdf"
        val resolvedMime = resolveSupportedDocumentMimeType(rawMimeType, originalName)
            ?: return StoredAttachmentResult.ValidationError(
                "Unsupported document format for \"$originalName\". Please choose PDF, JPG, PNG, WEBP, or TXT."
            )

        val extension = extensionForDocumentMime(resolvedMime)
        val generatedName = "doc_${UUID.randomUUID()}.$extension"
        val relativePath = "$BOOKING_DOCS_DIRECTORY_NAME/$generatedName"
        return copyStreamToRelativePath(
            uri = uri,
            originalName = originalName,
            resolvedMime = resolvedMime,
            extension = extension,
            relativePath = relativePath,
            maxBytes = MAX_BOOKING_DOC_SIZE_BYTES,
            limitLabel = "10 MB document limit"
        )
    }

    fun copyPickedRecruitmentDocumentToManagedStorage(uri: Uri): StoredAttachmentResult {
        val resolver = appContext.contentResolver
        val rawMimeType = resolver.getType(uri)?.lowercase(Locale.US)
        val originalName = queryDisplayName(uri) ?: "recruitment_${System.currentTimeMillis()}.pdf"
        val resolvedMime = resolveSupportedDocumentMimeType(rawMimeType, originalName)
            ?: return StoredAttachmentResult.ValidationError(
                "Unsupported document format for \"$originalName\". Please choose PDF, JPG, PNG, WEBP, or TXT."
            )

        val extension = extensionForDocumentMime(resolvedMime)
        val generatedName = "rec_${UUID.randomUUID()}.$extension"
        val relativePath = "$RECRUITMENT_DOCS_DIRECTORY_NAME/$generatedName"
        return copyStreamToRelativePath(
            uri = uri,
            originalName = originalName,
            resolvedMime = resolvedMime,
            extension = extension,
            relativePath = relativePath,
            maxBytes = MAX_RECRUITMENT_DOC_SIZE_BYTES,
            limitLabel = "10 MB document limit"
        )
    }

    fun copyPickedFinanceProofToManagedStorage(uri: Uri): StoredAttachmentResult {
        val resolver = appContext.contentResolver
        val rawMimeType = resolver.getType(uri)?.lowercase(Locale.US)
        val originalName = queryDisplayName(uri) ?: "payment_proof_${System.currentTimeMillis()}.pdf"
        val resolvedMime = resolveSupportedDocumentMimeType(rawMimeType, originalName)
            ?: return StoredAttachmentResult.ValidationError(
                "Unsupported proof format for \"$originalName\". Please choose PDF, JPG, PNG, WEBP, or TXT."
            )

        val extension = extensionForDocumentMime(resolvedMime)
        val generatedName = "pay_${UUID.randomUUID()}.$extension"
        val relativePath = "$FINANCE_PROOFS_DIRECTORY_NAME/$generatedName"
        return copyStreamToRelativePath(
            uri = uri,
            originalName = originalName,
            resolvedMime = resolvedMime,
            extension = extension,
            relativePath = relativePath,
            maxBytes = MAX_FINANCE_PROOF_SIZE_BYTES,
            limitLabel = "10 MB proof document limit"
        )
    }

    fun copyPickedDocumentToManagedStorage(uri: Uri): StoredAttachmentResult {
        val resolver = appContext.contentResolver
        val rawMimeType = resolver.getType(uri)?.lowercase(Locale.US)
        val originalName = queryDisplayName(uri) ?: "managed_doc_${System.currentTimeMillis()}.pdf"
        val resolvedMime = resolveSupportedDocumentMimeType(rawMimeType, originalName)
            ?: return StoredAttachmentResult.ValidationError(
                "Unsupported document format for \"$originalName\". Please choose PDF, JPG, PNG, WEBP, or TXT."
            )

        val extension = extensionForDocumentMime(resolvedMime)
        val generatedName = "msmp_${UUID.randomUUID()}.$extension"
        val relativePath = "$DOCUMENT_CENTRE_DIRECTORY_NAME/$generatedName"
        return copyStreamToRelativePath(
            uri = uri,
            originalName = originalName,
            resolvedMime = resolvedMime,
            extension = extension,
            relativePath = relativePath,
            maxBytes = MAX_DOCUMENT_CENTRE_SIZE_BYTES,
            limitLabel = "10 MB Document Centre limit"
        )
    }

    fun copyPickedComplaintEvidenceToManagedStorage(uri: Uri): StoredAttachmentResult {
        val resolver = appContext.contentResolver
        val rawMimeType = resolver.getType(uri)?.lowercase(Locale.US)
        val originalName = queryDisplayName(uri) ?: "complaint_evidence_${System.currentTimeMillis()}.pdf"
        val resolvedMime = resolveSupportedDocumentMimeType(rawMimeType, originalName)
            ?: return StoredAttachmentResult.ValidationError(
                "Unsupported evidence format for \"$originalName\". Please choose PDF, JPG, PNG, WEBP, or TXT."
            )

        val extension = extensionForDocumentMime(resolvedMime)
        val generatedName = "cmp_${UUID.randomUUID()}.$extension"
        val relativePath = "$COMPLAINT_EVIDENCE_DIRECTORY_NAME/$generatedName"
        return copyStreamToRelativePath(
            uri = uri,
            originalName = originalName,
            resolvedMime = resolvedMime,
            extension = extension,
            relativePath = relativePath,
            maxBytes = MAX_COMPLAINT_EVIDENCE_SIZE_BYTES,
            limitLabel = "10 MB complaint evidence limit"
        )
    }

    fun copyPickedAppealEvidenceToManagedStorage(uri: Uri): StoredAttachmentResult {
        val resolver = appContext.contentResolver
        val rawMimeType = resolver.getType(uri)?.lowercase(Locale.US)
        val originalName = queryDisplayName(uri) ?: "appeal_evidence_${System.currentTimeMillis()}.pdf"
        val resolvedMime = resolveSupportedDocumentMimeType(rawMimeType, originalName)
            ?: return StoredAttachmentResult.ValidationError(
                "Unsupported appeal evidence format for \"$originalName\". Please choose PDF, JPG, PNG, WEBP, or TXT."
            )

        val extension = extensionForDocumentMime(resolvedMime)
        val generatedName = "apl_${UUID.randomUUID()}.$extension"
        val relativePath = "$APPEAL_EVIDENCE_DIRECTORY_NAME/$generatedName"
        return copyStreamToRelativePath(
            uri = uri,
            originalName = originalName,
            resolvedMime = resolvedMime,
            extension = extension,
            relativePath = relativePath,
            maxBytes = MAX_APPEAL_EVIDENCE_SIZE_BYTES,
            limitLabel = "10 MB appeal evidence limit"
        )
    }

    fun copyPickedFleetDocumentToManagedStorage(uri: Uri): StoredAttachmentResult {
        val resolver = appContext.contentResolver
        val rawMimeType = resolver.getType(uri)?.lowercase(Locale.US)
        val originalName = queryDisplayName(uri) ?: "fleet_doc_${System.currentTimeMillis()}.pdf"
        val resolvedMime = resolveSupportedDocumentMimeType(rawMimeType, originalName)
            ?: return StoredAttachmentResult.ValidationError(
                "Unsupported document format for \"$originalName\". Please choose PDF, JPG, PNG, WEBP, or TXT."
            )

        val extension = extensionForDocumentMime(resolvedMime)
        val generatedName = "flt_${UUID.randomUUID()}.$extension"
        val relativePath = "$FLEET_DOCS_DIRECTORY_NAME/$generatedName"
        return copyStreamToRelativePath(
            uri = uri,
            originalName = originalName,
            resolvedMime = resolvedMime,
            extension = extension,
            relativePath = relativePath,
            maxBytes = MAX_FLEET_DOC_SIZE_BYTES,
            limitLabel = "10 MB fleet document limit"
        )
    }

    fun copyPickedProjectAttachmentToManagedStorage(uri: Uri): StoredAttachmentResult {
        val resolver = appContext.contentResolver
        val rawMimeType = resolver.getType(uri)?.lowercase(Locale.US)
        val originalName = queryDisplayName(uri) ?: "project_evidence_${System.currentTimeMillis()}.pdf"
        val resolvedMime = resolveSupportedDocumentMimeType(rawMimeType, originalName)
            ?: return StoredAttachmentResult.ValidationError(
                "Unsupported project attachment format for \"$originalName\". Please choose PDF, JPG, PNG, WEBP, or TXT."
            )

        val extension = extensionForDocumentMime(resolvedMime)
        val generatedName = "prj_${UUID.randomUUID()}.$extension"
        val relativePath = "$PROJECT_ATTACHMENTS_DIRECTORY_NAME/$generatedName"
        return copyStreamToRelativePath(
            uri = uri,
            originalName = originalName,
            resolvedMime = resolvedMime,
            extension = extension,
            relativePath = relativePath,
            maxBytes = MAX_PROJECT_ATTACHMENT_SIZE_BYTES,
            limitLabel = "10 MB project attachment limit"
        )
    }

    fun copyPickedProcurementDocumentToManagedStorage(uri: Uri): StoredAttachmentResult {
        val resolver = appContext.contentResolver
        val rawMimeType = resolver.getType(uri)?.lowercase(Locale.US)
        val originalName = queryDisplayName(uri) ?: "procurement_doc_${System.currentTimeMillis()}.pdf"
        val resolvedMime = resolveSupportedDocumentMimeType(rawMimeType, originalName)
            ?: return StoredAttachmentResult.ValidationError(
                "Unsupported procurement document format for \"$originalName\". Please choose PDF, JPG, PNG, WEBP, or TXT."
            )

        val extension = extensionForDocumentMime(resolvedMime)
        val generatedName = "prc_${UUID.randomUUID()}.$extension"
        val relativePath = "$PROCUREMENT_DOCS_DIRECTORY_NAME/$generatedName"
        return copyStreamToRelativePath(
            uri = uri,
            originalName = originalName,
            resolvedMime = resolvedMime,
            extension = extension,
            relativePath = relativePath,
            maxBytes = MAX_PROCUREMENT_DOC_SIZE_BYTES,
            limitLabel = "10 MB procurement document limit"
        )
    }

    fun copyPickedComplianceEvidenceToManagedStorage(uri: Uri): StoredAttachmentResult {
        val resolver = appContext.contentResolver
        val rawMimeType = resolver.getType(uri)?.lowercase(Locale.US)
        val originalName = queryDisplayName(uri) ?: "compliance_evidence_${System.currentTimeMillis()}.pdf"
        val resolvedMime = resolveSupportedDocumentMimeType(rawMimeType, originalName)
            ?: return StoredAttachmentResult.ValidationError(
                "Unsupported compliance evidence format for \"$originalName\". Please choose PDF, JPG, PNG, WEBP, or TXT."
            )

        val extension = extensionForDocumentMime(resolvedMime)
        val generatedName = "cevd_${UUID.randomUUID()}.$extension"
        val relativePath = "$COMPLIANCE_EVIDENCE_DIRECTORY_NAME/$generatedName"
        return copyStreamToRelativePath(
            uri = uri,
            originalName = originalName,
            resolvedMime = resolvedMime,
            extension = extension,
            relativePath = relativePath,
            maxBytes = MAX_COMPLIANCE_EVIDENCE_SIZE_BYTES,
            limitLabel = "10 MB compliance evidence limit"
        )
    }

    fun copyPickedPerformanceEvidenceToManagedStorage(uri: Uri): StoredAttachmentResult {
        val resolver = appContext.contentResolver
        val rawMimeType = resolver.getType(uri)?.lowercase(Locale.US)
        val originalName = queryDisplayName(uri) ?: "performance_evidence_${System.currentTimeMillis()}.pdf"
        val resolvedMime = resolveSupportedDocumentMimeType(rawMimeType, originalName)
            ?: return StoredAttachmentResult.ValidationError(
                "Unsupported performance evidence format for \"$originalName\". Please choose PDF, JPG, PNG, WEBP, or TXT."
            )

        val extension = extensionForDocumentMime(resolvedMime)
        val generatedName = "pevd_${UUID.randomUUID()}.$extension"
        val relativePath = "$PERFORMANCE_EVIDENCE_DIRECTORY_NAME/$generatedName"
        return copyStreamToRelativePath(
            uri = uri,
            originalName = originalName,
            resolvedMime = resolvedMime,
            extension = extension,
            relativePath = relativePath,
            maxBytes = MAX_PERFORMANCE_EVIDENCE_SIZE_BYTES,
            limitLabel = "10 MB performance evidence limit"
        )
    }

    fun copyPickedFieldTaskEvidenceToManagedStorage(uri: Uri): StoredAttachmentResult {
        val resolver = appContext.contentResolver
        val rawMimeType = resolver.getType(uri)?.lowercase(Locale.US)
        val originalName = queryDisplayName(uri) ?: "field_evidence_${System.currentTimeMillis()}.jpg"
        val resolvedMime = resolveSupportedDocumentMimeType(rawMimeType, originalName)
            ?: return StoredAttachmentResult.ValidationError(
                "Unsupported field evidence format for \"$originalName\". Please choose JPG, PNG, WEBP, PDF, or TXT."
            )

        val extension = extensionForDocumentMime(resolvedMime)
        val generatedName = "ftev_${UUID.randomUUID()}.$extension"
        val relativePath = "$FIELD_TASK_EVIDENCE_DIRECTORY_NAME/$generatedName"
        return copyStreamToRelativePath(
            uri = uri,
            originalName = originalName,
            resolvedMime = resolvedMime,
            extension = extension,
            relativePath = relativePath,
            maxBytes = MAX_FIELD_TASK_EVIDENCE_SIZE_BYTES,
            limitLabel = "10 MB field task evidence limit"
        )
    }

    private fun copyStreamToRelativePath(
        uri: Uri,
        originalName: String,
        resolvedMime: String,
        extension: String,
        relativePath: String,
        maxBytes: Long,
        limitLabel: String
    ): StoredAttachmentResult {
        val resolver = appContext.contentResolver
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
                        if (totalBytes > maxBytes) {
                            output.flush()
                            destinationFile.delete()
                            return StoredAttachmentResult.ValidationError(
                                "\"$originalName\" exceeds the $limitLabel."
                            )
                        }
                        output.write(buffer, 0, read)
                    }
                    output.flush()
                }
            } ?: return StoredAttachmentResult.ValidationError(
                "Unable to read selected file \"$originalName\"."
            )

            if (totalBytes <= 0L) {
                destinationFile.delete()
                return StoredAttachmentResult.ValidationError("Selected file \"$originalName\" is empty.")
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
                exception.message ?: "Unable to copy file into local storage."
            )
        }
    }

    fun resolveManagedFile(relativeStoragePath: String): File? {
        val cleanRelative = relativeStoragePath.trimStart('/')
        val baseDir = when {
            cleanRelative.startsWith("$BASE_DIRECTORY_NAME/") -> baseAttachmentsDir
            cleanRelative.startsWith("$BOOKING_DOCS_DIRECTORY_NAME/") -> baseBookingDocsDir
            cleanRelative.startsWith("$RECRUITMENT_DOCS_DIRECTORY_NAME/") -> baseRecruitmentDocsDir
            cleanRelative.startsWith("$FINANCE_PROOFS_DIRECTORY_NAME/") -> baseFinanceProofsDir
            cleanRelative.startsWith("$DOCUMENT_CENTRE_DIRECTORY_NAME/") -> baseDocumentCentreDir
            cleanRelative.startsWith("$COMPLAINT_EVIDENCE_DIRECTORY_NAME/") -> baseComplaintEvidenceDir
            cleanRelative.startsWith("$APPEAL_EVIDENCE_DIRECTORY_NAME/") -> baseAppealEvidenceDir
            cleanRelative.startsWith("$FLEET_DOCS_DIRECTORY_NAME/") -> baseFleetDocsDir
            cleanRelative.startsWith("$PROJECT_ATTACHMENTS_DIRECTORY_NAME/") -> baseProjectAttachmentsDir
            cleanRelative.startsWith("$PROCUREMENT_DOCS_DIRECTORY_NAME/") -> baseProcurementDocsDir
            cleanRelative.startsWith("$COMPLIANCE_EVIDENCE_DIRECTORY_NAME/") -> baseComplianceEvidenceDir
            cleanRelative.startsWith("$PERFORMANCE_EVIDENCE_DIRECTORY_NAME/") -> basePerformanceEvidenceDir
            cleanRelative.startsWith("$FIELD_TASK_EVIDENCE_DIRECTORY_NAME/") -> baseFieldTaskEvidenceDir
            else -> return null
        }
        val candidate = File(appContext.filesDir, cleanRelative)
        val baseCanonical = baseDir.canonicalPath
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
        const val BOOKING_DOCS_DIRECTORY_NAME = "booking_documents"
        const val RECRUITMENT_DOCS_DIRECTORY_NAME = "recruitment_documents"
        const val FINANCE_PROOFS_DIRECTORY_NAME = "finance_proofs"
        const val DOCUMENT_CENTRE_DIRECTORY_NAME = "managed_documents"
        const val COMPLAINT_EVIDENCE_DIRECTORY_NAME = "complaint_evidence"
        const val APPEAL_EVIDENCE_DIRECTORY_NAME = "appeal_evidence"
        const val FLEET_DOCS_DIRECTORY_NAME = "fleet_documents"
        const val PROJECT_ATTACHMENTS_DIRECTORY_NAME = "project_attachments"
        const val PROCUREMENT_DOCS_DIRECTORY_NAME = "procurement_documents"
        const val COMPLIANCE_EVIDENCE_DIRECTORY_NAME = "compliance_evidence"
        const val PERFORMANCE_EVIDENCE_DIRECTORY_NAME = "performance_evidence"
        const val FIELD_TASK_EVIDENCE_DIRECTORY_NAME = "field_task_evidence"
        const val MAX_ATTACHMENT_SIZE_BYTES = 5L * 1024L * 1024L
        const val MAX_BOOKING_DOC_SIZE_BYTES = 10L * 1024L * 1024L
        const val MAX_RECRUITMENT_DOC_SIZE_BYTES = 10L * 1024L * 1024L
        const val MAX_FINANCE_PROOF_SIZE_BYTES = 10L * 1024L * 1024L
        const val MAX_DOCUMENT_CENTRE_SIZE_BYTES = 10L * 1024L * 1024L
        const val MAX_COMPLAINT_EVIDENCE_SIZE_BYTES = 10L * 1024L * 1024L
        const val MAX_APPEAL_EVIDENCE_SIZE_BYTES = 10L * 1024L * 1024L
        const val MAX_FLEET_DOC_SIZE_BYTES = 10L * 1024L * 1024L
        const val MAX_PROJECT_ATTACHMENT_SIZE_BYTES = 10L * 1024L * 1024L
        const val MAX_PROCUREMENT_DOC_SIZE_BYTES = 10L * 1024L * 1024L
        const val MAX_COMPLIANCE_EVIDENCE_SIZE_BYTES = 10L * 1024L * 1024L
        const val MAX_PERFORMANCE_EVIDENCE_SIZE_BYTES = 10L * 1024L * 1024L
        const val MAX_FIELD_TASK_EVIDENCE_SIZE_BYTES = 10L * 1024L * 1024L
        const val MAX_ATTACHMENTS_PER_REQUEST = 5

        private val SUPPORTED_MIMES = setOf("image/jpeg", "image/jpg", "image/png", "image/webp")
        private val SUPPORTED_DOC_MIMES = SUPPORTED_MIMES + setOf("application/pdf", "text/plain")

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

        fun resolveSupportedDocumentMimeType(mimeType: String?, fileName: String): String? {
            if (mimeType != null && SUPPORTED_DOC_MIMES.contains(mimeType.lowercase(Locale.US))) {
                return if (mimeType.equals("image/jpg", ignoreCase = true)) "image/jpeg" else mimeType.lowercase(Locale.US)
            }
            return when (fileName.substringAfterLast('.', "").lowercase(Locale.US)) {
                "jpg", "jpeg" -> "image/jpeg"
                "png" -> "image/png"
                "webp" -> "image/webp"
                "pdf" -> "application/pdf"
                "txt" -> "text/plain"
                else -> null
            }
        }

        fun isValidAttachmentMetadata(mimeType: String, fileSizeBytes: Long): Boolean {
            return SUPPORTED_MIMES.contains(mimeType.lowercase(Locale.US)) &&
                fileSizeBytes in 1L..MAX_ATTACHMENT_SIZE_BYTES
        }

        fun isValidBookingDocumentMetadata(mimeType: String, fileSizeBytes: Long): Boolean {
            return SUPPORTED_DOC_MIMES.contains(mimeType.lowercase(Locale.US)) &&
                fileSizeBytes in 1L..MAX_BOOKING_DOC_SIZE_BYTES
        }

        fun isValidRecruitmentDocumentMetadata(mimeType: String, fileSizeBytes: Long): Boolean {
            return SUPPORTED_DOC_MIMES.contains(mimeType.lowercase(Locale.US)) &&
                fileSizeBytes in 1L..MAX_RECRUITMENT_DOC_SIZE_BYTES
        }

        fun isValidFinanceProofMetadata(mimeType: String, fileSizeBytes: Long): Boolean {
            return SUPPORTED_DOC_MIMES.contains(mimeType.lowercase(Locale.US)) &&
                fileSizeBytes in 1L..MAX_FINANCE_PROOF_SIZE_BYTES
        }

        fun isValidManagedDocumentMetadata(mimeType: String, fileSizeBytes: Long): Boolean {
            return SUPPORTED_DOC_MIMES.contains(mimeType.lowercase(Locale.US)) &&
                fileSizeBytes in 1L..MAX_DOCUMENT_CENTRE_SIZE_BYTES
        }

        fun isValidComplaintEvidenceMetadata(mimeType: String, fileSizeBytes: Long): Boolean {
            return SUPPORTED_DOC_MIMES.contains(mimeType.lowercase(Locale.US)) &&
                fileSizeBytes in 1L..MAX_COMPLAINT_EVIDENCE_SIZE_BYTES
        }

        fun isValidAppealEvidenceMetadata(mimeType: String, fileSizeBytes: Long): Boolean {
            return SUPPORTED_DOC_MIMES.contains(mimeType.lowercase(Locale.US)) &&
                fileSizeBytes in 1L..MAX_APPEAL_EVIDENCE_SIZE_BYTES
        }

        fun isValidFleetDocumentMetadata(mimeType: String, fileSizeBytes: Long): Boolean {
            return SUPPORTED_DOC_MIMES.contains(mimeType.lowercase(Locale.US)) &&
                fileSizeBytes in 1L..MAX_FLEET_DOC_SIZE_BYTES
        }

        fun isValidProjectAttachmentMetadata(mimeType: String, fileSizeBytes: Long): Boolean {
            return SUPPORTED_DOC_MIMES.contains(mimeType.lowercase(Locale.US)) &&
                fileSizeBytes in 1L..MAX_PROJECT_ATTACHMENT_SIZE_BYTES
        }

        fun isValidProcurementDocumentMetadata(mimeType: String, fileSizeBytes: Long): Boolean {
            return SUPPORTED_DOC_MIMES.contains(mimeType.lowercase(Locale.US)) &&
                fileSizeBytes in 1L..MAX_PROCUREMENT_DOC_SIZE_BYTES
        }

        fun isValidComplianceEvidenceMetadata(mimeType: String, fileSizeBytes: Long): Boolean {
            return SUPPORTED_DOC_MIMES.contains(mimeType.lowercase(Locale.US)) &&
                fileSizeBytes in 1L..MAX_COMPLIANCE_EVIDENCE_SIZE_BYTES
        }

        fun isValidPerformanceEvidenceMetadata(mimeType: String, fileSizeBytes: Long): Boolean {
            return SUPPORTED_DOC_MIMES.contains(mimeType.lowercase(Locale.US)) &&
                fileSizeBytes in 1L..MAX_PERFORMANCE_EVIDENCE_SIZE_BYTES
        }

        fun isValidFieldTaskEvidenceMetadata(mimeType: String, fileSizeBytes: Long): Boolean {
            return SUPPORTED_DOC_MIMES.contains(mimeType.lowercase(Locale.US)) &&
                fileSizeBytes in 1L..MAX_FIELD_TASK_EVIDENCE_SIZE_BYTES
        }

        private fun extensionForMime(mimeType: String): String = when (mimeType) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }

        private fun extensionForDocumentMime(mimeType: String): String = when (mimeType) {
            "application/pdf" -> "pdf"
            "text/plain" -> "txt"
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }

        private fun sanitizeDisplayFileName(rawName: String, fallbackExt: String): String {
            val base = rawName.substringAfterLast('/').substringAfterLast('\\').trim()
            return if (base.isBlank()) "document.$fallbackExt" else base.take(80)
        }
    }
}
