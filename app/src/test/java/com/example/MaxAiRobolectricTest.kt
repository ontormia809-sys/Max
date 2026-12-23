package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.MaxAiDatabase
import com.example.data.repository.MaxAiRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MaxAiRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: MaxAiDatabase
    private lateinit var repo: MaxAiRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, MaxAiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = MaxAiRepository(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun verifiesAppBrandingAndRoomPersistence() = runTest {
        assertEquals("MAX AI Ultimate", context.getString(R.string.app_name))

        val convId = repo.createConversation("Bengali Chat", "bn", isCompanion = true)
        val msgId = repo.addMessage(convId, "user", "আজ আমার মনটা খুব খারাপ।", emotionTag = "Sad")
        repo.correctMessageEmotion(msgId, "Stressed")

        val messages = repo.observeMessages(convId).first()
        assertEquals(1, messages.size)
        assertEquals("Stressed", messages.first().userCorrectedEmotion)

        repo.addMemory("preference", "Language", "Prefers Bengali")
        repo.addNote("Resume", "Draft PDF resume")
        repo.addReminder("Drink water", "Stay hydrated", System.currentTimeMillis() + 60_000L, false)
        repo.addMacro("Morning", "start morning", "Alarm + Greeting", "morning")

        assertEquals(1, repo.observeMemories().first().size)
        assertEquals(1, repo.observeNotes().first().size)
        assertEquals(1, repo.observeReminders().first().size)
        assertEquals(1, repo.observeMacros().first().size)

        repo.deleteAllUserData()
        assertTrue(repo.observeConversations().first().isEmpty())
    }
}
