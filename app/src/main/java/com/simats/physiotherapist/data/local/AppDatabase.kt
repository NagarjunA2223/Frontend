package com.simats.physiotherapist.data.local

import androidx.room.*
import com.simats.physiotherapist.data.models.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM users LIMIT 1")
    fun getUser(): Flow<UserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT * FROM therapists")
    fun getAllTherapists(): Flow<List<TherapistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTherapists(therapists: List<TherapistEntity>)

    @Query("SELECT * FROM bookings ORDER BY date DESC, time DESC")
    fun getBookings(): Flow<List<BookingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookings(bookings: List<BookingEntity>)
    
    @Query("UPDATE bookings SET status = 'CANCELLED' WHERE id = :bookingId")
    suspend fun cancelBooking(bookingId: String)

    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationAsRead(id: String)

    @Query("SELECT * FROM health_metrics ORDER BY timestamp DESC")
    fun getHealthMetrics(): Flow<List<HealthMetricEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHealthMetrics(metrics: List<HealthMetricEntity>)

    @Query("SELECT * FROM health_records")
    fun getHealthRecords(): Flow<List<HealthRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHealthRecords(records: List<HealthRecordEntity>)

    @Query("SELECT * FROM support_tickets")
    fun getSupportTickets(): Flow<List<SupportTicketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupportTickets(tickets: List<SupportTicketEntity>)

    @Query("SELECT * FROM addresses")
    fun getAddresses(): Flow<List<AddressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAddress(address: AddressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAddresses(addresses: List<AddressEntity>)

    @Query("SELECT * FROM earnings ORDER BY date DESC")
    fun getEarnings(): Flow<List<EarningEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEarnings(earnings: List<EarningEntity>)

    @Query("SELECT * FROM payouts ORDER BY createdAt DESC")
    fun getPayouts(): Flow<List<PayoutEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayouts(payouts: List<PayoutEntity>)

    @Query("SELECT * FROM system_settings")
    fun getSystemSettings(): Flow<List<SystemSettingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSystemSettings(settings: List<SystemSettingEntity>)

    @Query("DELETE FROM users")
    suspend fun clearUser()

    @Query("DELETE FROM therapists")
    suspend fun clearTherapists()

    @Query("DELETE FROM bookings")
    suspend fun clearBookings()

    @Query("DELETE FROM notifications")
    suspend fun clearNotifications()

    @Query("DELETE FROM health_metrics")
    suspend fun clearHealthMetrics()

    @Query("DELETE FROM health_records")
    suspend fun clearHealthRecords()

    @Query("DELETE FROM support_tickets")
    suspend fun clearSupportTickets()

    @Query("DELETE FROM addresses")
    suspend fun clearAddresses()

    @Query("DELETE FROM earnings")
    suspend fun clearEarnings()

    @Query("DELETE FROM payouts")
    suspend fun clearPayouts()

    @Query("SELECT * FROM availability WHERE therapistId = :therapistId ORDER BY dayOfWeek ASC")
    fun getAvailability(therapistId: String): Flow<List<AvailabilityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAvailability(availability: List<AvailabilityEntity>)

    @Query("DELETE FROM availability WHERE therapistId = :therapistId")
    suspend fun clearAvailability(therapistId: String)

    @Query("SELECT * FROM messages WHERE bookingId = :bookingId ORDER BY timestamp ASC")
    fun getMessages(bookingId: String): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<MessageEntity>)

    @Query("DELETE FROM messages WHERE bookingId = :bookingId")
    suspend fun clearMessages(bookingId: String)
}

@Database(entities = [
    UserEntity::class, 
    TherapistEntity::class, 
    BookingEntity::class, 
    NotificationEntity::class,
    HealthMetricEntity::class,
    HealthRecordEntity::class,
    SupportTicketEntity::class,
    AddressEntity::class,
    EarningEntity::class,
    PayoutEntity::class,
    SystemSettingEntity::class,
    AvailabilityEntity::class,
    MessageEntity::class
], version = 19, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): AppDao
}
