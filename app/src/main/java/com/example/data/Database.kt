package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String, // "user" or "model"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_websites")
data class CustomWebsite(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val url: String,
    val category: String, // "🎨 التصميم", "🎬 المحتوى", "🎓 الأكادي ", "💻 البرمجة", "أخرى"
    val addedBy: String = "owner", // "owner" or "user"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "activity_logs")
data class ActivityLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val action: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface PlatformDao {
    // Chat Message Queries
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChat()

    // Custom Website Queries
    @Query("SELECT * FROM custom_websites ORDER BY timestamp DESC")
    fun getAllWebsites(): Flow<List<CustomWebsite>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWebsite(website: CustomWebsite)

    @Query("DELETE FROM custom_websites WHERE id = :id")
    suspend fun deleteWebsite(id: Int)

    @Query("SELECT COUNT(*) FROM custom_websites")
    suspend fun getWebsitesCount(): Int

    // Activity Log Queries
    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<ActivityLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ActivityLog)
}

@Database(entities = [ChatMessage::class, CustomWebsite::class, ActivityLog::class], version = 1, exportSchema = false)
abstract class PlatformDatabase : RoomDatabase() {
    abstract fun dao(): PlatformDao

    companion object {
        @Volatile
        private var INSTANCE: PlatformDatabase? = null

        fun getDatabase(context: Context): PlatformDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PlatformDatabase::class.java,
                    "salman_platform_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
