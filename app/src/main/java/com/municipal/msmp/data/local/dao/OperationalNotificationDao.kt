package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.OperationalNotificationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OperationalNotificationDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertNotification(notification: OperationalNotificationEntity): Long

    @Query("SELECT * FROM operational_notifications WHERE recipient_user_id = :userId ORDER BY created_at_epoch_millis DESC, notificationId DESC")
    fun observeNotificationsForUser(userId: Long): Flow<List<OperationalNotificationEntity>>

    @Query("UPDATE operational_notifications SET is_read = 1 WHERE notificationId = :notificationId AND recipient_user_id = :userId")
    suspend fun markAsRead(notificationId: Long, userId: Long)

    @Query("UPDATE operational_notifications SET is_read = 1 WHERE recipient_user_id = :userId")
    suspend fun markAllAsRead(userId: Long)
}
