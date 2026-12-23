package com.example.data.repository

import com.example.data.local.CapturedNotificationEntity
import com.example.data.local.ConversationEntity
import com.example.data.local.MacroEntity
import com.example.data.local.MaxAiDatabase
import com.example.data.local.MemoryEntity
import com.example.data.local.MessageEntity
import com.example.data.local.NoteEntity
import com.example.data.local.ReminderEntity
import kotlinx.coroutines.flow.Flow

class MaxAiRepository(private val db: MaxAiDatabase) {

    fun observeConversations(): Flow<List<ConversationEntity>> = db.conversationDao().observeAll()
    fun observeRecentConversations(limit: Int = 5): Flow<List<ConversationEntity>> =
        db.conversationDao().observeRecent(limit)

    fun observeMessages(conversationId: Long): Flow<List<MessageEntity>> =
        db.messageDao().observeByConversation(conversationId)

    suspend fun getMessagesOnce(conversationId: Long): List<MessageEntity> =
        db.messageDao().getByConversationOnce(conversationId)

    suspend fun createConversation(title: String, languageCode: String, isCompanion: Boolean): Long {
        val now = System.currentTimeMillis()
        return db.conversationDao().insert(
            ConversationEntity(
                title = title.take(60),
                languageCode = languageCode,
                isCompanionSession = isCompanion,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun updateConversationTitle(id: Long, title: String) {
        db.conversationDao().updateTitle(id, title.take(60), System.currentTimeMillis())
    }

    suspend fun deleteConversation(id: Long) = db.conversationDao().deleteById(id)

    suspend fun addMessage(
        conversationId: Long,
        role: String,
        content: String,
        emotionTag: String? = null,
        toolSummary: String? = null,
        isOffline: Boolean = false
    ): Long {
        val msgId = db.messageDao().insert(
            MessageEntity(
                conversationId = conversationId,
                role = role,
                content = content,
                emotionTag = emotionTag,
                toolSummary = toolSummary,
                isOffline = isOffline,
                createdAt = System.currentTimeMillis()
            )
        )
        db.conversationDao().touch(conversationId, System.currentTimeMillis())
        return msgId
    }

    suspend fun correctMessageEmotion(messageId: Long, emotion: String) {
        db.messageDao().updateEmotionCorrection(messageId, emotion)
    }

    fun observeMemories(): Flow<List<MemoryEntity>> = db.memoryDao().observeAll()
    suspend fun getTopMemories(limit: Int = 8): List<MemoryEntity> = db.memoryDao().getTopOnce(limit)
    suspend fun addMemory(category: String, title: String, content: String): Long =
        db.memoryDao().insert(
            MemoryEntity(category = category, title = title, content = content, updatedAt = System.currentTimeMillis())
        )
    suspend fun updateMemory(memory: MemoryEntity) =
        db.memoryDao().update(memory.copy(updatedAt = System.currentTimeMillis()))
    suspend fun deleteMemory(id: Long) = db.memoryDao().deleteById(id)

    fun observeNotes(): Flow<List<NoteEntity>> = db.noteDao().observeAll()
    suspend fun addNote(title: String, body: String, category: String = "general"): Long =
        db.noteDao().insert(NoteEntity(title = title, body = body, category = category))
    suspend fun deleteNote(id: Long) = db.noteDao().deleteById(id)

    fun observeReminders(): Flow<List<ReminderEntity>> = db.reminderDao().observeAll()
    suspend fun getPendingReminders(): List<ReminderEntity> = db.reminderDao().getPendingOnce()
    suspend fun addReminder(title: String, message: String, triggerAtMillis: Long, speakAloud: Boolean): Long =
        db.reminderDao().insert(
            ReminderEntity(
                title = title,
                message = message,
                triggerAtMillis = triggerAtMillis,
                speakAloud = speakAloud
            )
        )
    suspend fun setReminderCompleted(id: Long, completed: Boolean) =
        db.reminderDao().setCompleted(id, completed)
    suspend fun deleteReminder(id: Long) = db.reminderDao().deleteById(id)

    fun observeMacros(): Flow<List<MacroEntity>> = db.macroDao().observeAll()
    suspend fun addMacro(name: String, triggerPhrase: String, stepsSummary: String, actionType: String): Long =
        db.macroDao().insert(
            MacroEntity(
                name = name,
                triggerPhrase = triggerPhrase,
                stepsSummary = stepsSummary,
                actionType = actionType
            )
        )
    suspend fun deleteMacro(id: Long) = db.macroDao().deleteById(id)

    fun observeCapturedNotifications(): Flow<List<CapturedNotificationEntity>> =
        db.notificationCaptureDao().observeRecent()

    suspend fun saveNotification(pkg: String, label: String, title: String, text: String) {
        db.notificationCaptureDao().insert(
            CapturedNotificationEntity(
                packageName = pkg,
                appLabel = label,
                title = title,
                text = text,
                postedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteAllUserData() {
        db.messageDao().deleteAll()
        db.conversationDao().deleteAll()
        db.memoryDao().deleteAll()
        db.noteDao().deleteAll()
        db.reminderDao().deleteAll()
        db.macroDao().deleteAll()
        db.notificationCaptureDao().deleteAll()
    }
}
