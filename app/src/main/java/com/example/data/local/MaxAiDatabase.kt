package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ConversationEntity::class,
        MessageEntity::class,
        MemoryEntity::class,
        NoteEntity::class,
        ReminderEntity::class,
        MacroEntity::class,
        CapturedNotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MaxAiDatabase : RoomDatabase() {
    abstract fun conversationDao(): ConversationDao
    abstract fun messageDao(): MessageDao
    abstract fun memoryDao(): MemoryDao
    abstract fun noteDao(): NoteDao
    abstract fun reminderDao(): ReminderDao
    abstract fun macroDao(): MacroDao
    abstract fun notificationCaptureDao(): NotificationCaptureDao

    companion object {
        @Volatile
        private var instance: MaxAiDatabase? = null

        fun getInstance(context: Context): MaxAiDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MaxAiDatabase::class.java,
                    "max_ai_ultimate.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
    }
}
