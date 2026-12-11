package com.example

import com.example.data.local.ReminderSettings
import com.example.data.local.UserPrefsStore
import com.example.notifications.NoriNotificationCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WerbeDeutschRequirementsTest {

    @Test
    fun `gemini 2_5 flash and pro are valid and 2_5 flash is default`() {
        assertEquals("gemini-2.5-flash", UserPrefsStore.DEFAULT_GEMINI_MODEL_ID)
        assertFalse(UserPrefsStore.isLegacyGeminiModel("gemini-2.5-flash"))
        assertFalse(UserPrefsStore.isLegacyGeminiModel("gemini-2.5-pro"))
        assertFalse(UserPrefsStore.isLegacyGeminiModel("models/gemini-2.5-flash"))
        assertFalse(UserPrefsStore.isLegacyGeminiModel("models/gemini-2.5-pro"))

        assertEquals("gemini-2.5-flash", UserPrefsStore.sanitizeModelId("gemini-2.5-flash"))
        assertEquals("gemini-2.5-pro", UserPrefsStore.sanitizeModelId("gemini-2.5-pro"))
        assertEquals("gemini-2.5-flash", UserPrefsStore.sanitizeModelId(""))
        assertEquals("gemini-2.5-flash", UserPrefsStore.sanitizeModelId(null))

        // Retired 1.5 / 2.0 models fall back cleanly to default gemini-2.5-flash
        assertTrue(UserPrefsStore.isLegacyGeminiModel("gemini-1.5-flash"))
        assertTrue(UserPrefsStore.isLegacyGeminiModel("gemini-2.0-flash"))
        assertEquals("gemini-2.5-flash", UserPrefsStore.sanitizeModelId("gemini-1.5-flash"))
    }

    @Test
    fun `default daily reminder time is 19_00`() {
        val settings = ReminderSettings()
        assertEquals(19, settings.hour)
        assertEquals(0, settings.minute)
        assertEquals("19:00", settings.formattedTime)
    }

    @Test
    fun `nori notification catalog has at least 10 unique bilingual messages`() {
        val daily = NoriNotificationCatalog.dailyMessages
        assertTrue("Expected at least 10 daily texts, got ${daily.size}", daily.size >= 10)
        assertEquals(daily.size, daily.map { "${it.title}|${it.body}" }.distinct().size)

        daily.forEach { msg ->
            assertTrue(msg.title.isNotBlank())
            assertTrue(msg.body.isNotBlank())
            val combined = "${msg.title} ${msg.body}"
            // Each message mentions Nori (Latin or Cyrillic) and contains both Cyrillic and Latin letters
            assertTrue(
                "Message should mention Nori/Нори: $combined",
                combined.contains("Nori", ignoreCase = true) || combined.contains("Нори", ignoreCase = true)
            )
            assertTrue("Message should contain Russian Cyrillic: $combined", combined.any { it in 'А'..'я' || it == 'ё' || it == 'Ё' })
            assertTrue("Message should contain German Latin text: $combined", combined.any { it in 'A'..'Z' || it in 'a'..'z' })
        }

        // Consecutive rotation indices never repeat back-to-back
        for (i in 0 until daily.size) {
            val current = daily[i]
            val next = daily[(i + 1) % daily.size]
            assertNotEquals(current, next)
        }

        val riskMsg = NoriNotificationCatalog.streakAtRiskTemplates.first()(7)
        assertTrue(riskMsg.title.contains("7"))
        assertTrue(NoriNotificationCatalog.gentleComebackTemplates.isNotEmpty())
    }
}
