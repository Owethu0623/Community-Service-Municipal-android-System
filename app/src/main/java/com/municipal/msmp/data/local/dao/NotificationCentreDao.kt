package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.municipal.msmp.data.local.entity.NotificationEntity
import com.municipal.msmp.data.local.entity.NotificationPreferenceEntity
import com.municipal.msmp.data.local.entity.NotificationReadStateEntity
import com.municipal.msmp.data.local.relation.NotificationWithReadState
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationCentreDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertNotification(notification: NotificationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadState(readState: NotificationReadStateEntity): Long

    @Query("SELECT * FROM notifications WHERE notificationId = :notificationId LIMIT 1")
    suspend fun getNotificationById(notificationId: Long): NotificationEntity?

    @Query(
        "SELECT * FROM notification_read_states " +
            "WHERE notification_id = :notificationId AND user_id = :userId LIMIT 1"
    )
    suspend fun getReadState(notificationId: Long, userId: Long): NotificationReadStateEntity?

    @Transaction
    @Query(
        "SELECT * FROM notifications " +
            "WHERE recipient_user_id = :userId " +
            "ORDER BY created_at_epoch_millis DESC, notificationId DESC"
    )
    fun observeNotificationsForUser(userId: Long): Flow<List<NotificationWithReadState>>

    @Transaction
    @Query(
        "SELECT * FROM notifications " +
            "WHERE notificationId = :notificationId AND recipient_user_id = :userId " +
            "LIMIT 1"
    )
    fun observeNotificationByIdForUser(
        notificationId: Long,
        userId: Long
    ): Flow<NotificationWithReadState?>

    @Transaction
    @Query(
        "SELECT * FROM notifications " +
            "WHERE notificationId = :notificationId AND recipient_user_id = :userId " +
            "LIMIT 1"
    )
    suspend fun getNotificationWithReadStateForUser(
        notificationId: Long,
        userId: Long
    ): NotificationWithReadState?

    @Query(
        """
        SELECT COUNT(*) FROM notifications n
        LEFT JOIN notification_read_states r
            ON r.notification_id = n.notificationId AND r.user_id = :userId
        WHERE n.recipient_user_id = :userId
            AND COALESCE(r.is_read, 0) = 0
            AND COALESCE(r.is_archived, 0) = 0
        """
    )
    fun observeUnreadCount(userId: Long): Flow<Int>

    @Query(
        """
        SELECT COUNT(*) FROM notifications n
        LEFT JOIN notification_read_states r
            ON r.notification_id = n.notificationId AND r.user_id = :userId
        WHERE n.recipient_user_id = :userId
            AND COALESCE(r.is_read, 0) = 0
            AND COALESCE(r.is_archived, 0) = 0
        """
    )
    suspend fun getUnreadCount(userId: Long): Int

    @Query("SELECT COUNT(*) FROM notifications WHERE recipient_user_id = :userId")
    suspend fun countNotificationsForUser(userId: Long): Int

    @Query(
        "SELECT notificationId FROM notifications WHERE recipient_user_id = :userId"
    )
    suspend fun getNotificationIdsForUser(userId: Long): List<Long>

    @Query(
        "UPDATE notification_read_states " +
            "SET is_read = 1, read_at_epoch_millis = COALESCE(read_at_epoch_millis, :readAtEpochMillis), " +
            "updated_at_epoch_millis = :readAtEpochMillis " +
            "WHERE notification_id = :notificationId AND user_id = :userId"
    )
    suspend fun markReadStateAsRead(
        notificationId: Long,
        userId: Long,
        readAtEpochMillis: Long
    ): Int

    @Query(
        "UPDATE notification_read_states " +
            "SET is_read = 1, read_at_epoch_millis = COALESCE(read_at_epoch_millis, :readAtEpochMillis), " +
            "updated_at_epoch_millis = :readAtEpochMillis " +
            "WHERE user_id = :userId AND is_read = 0"
    )
    suspend fun markAllReadStatesAsRead(
        userId: Long,
        readAtEpochMillis: Long
    ): Int

    @Query(
        "SELECT * FROM notification_preferences WHERE user_id = :userId ORDER BY category_code ASC"
    )
    fun observePreferencesForUser(userId: Long): Flow<List<NotificationPreferenceEntity>>

    @Query(
        "SELECT * FROM notification_preferences WHERE user_id = :userId ORDER BY category_code ASC"
    )
    suspend fun getPreferencesForUser(userId: Long): List<NotificationPreferenceEntity>

    @Query(
        "SELECT * FROM notification_preferences " +
            "WHERE user_id = :userId AND category_code = :categoryCode LIMIT 1"
    )
    suspend fun getPreference(userId: Long, categoryCode: String): NotificationPreferenceEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPreferencesIgnore(preferences: List<NotificationPreferenceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreference(preference: NotificationPreferenceEntity): Long

    @Update
    suspend fun updatePreference(preference: NotificationPreferenceEntity)
}
