package com.example

import com.example.data.model.ReportReason
import com.example.data.model.TelegramValidation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TelegramValidationTest {

    @Test
    fun `validateApiHash accepts 32 hex chars and rejects invalid length`() {
        assertNull(TelegramValidation.validateApiHash("0123456789abcdef0123456789abcdef"))
        assertNotNull(TelegramValidation.validateApiHash("0123456789abcdef"))
        assertNotNull(TelegramValidation.validateApiHash("zzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzz"))
    }

    @Test
    fun `validatePhone requires leading plus and E164 digits`() {
        assertNull(TelegramValidation.validatePhone("+8801712345678"))
        assertNotNull(TelegramValidation.validatePhone("01712345678"))
        assertNotNull(TelegramValidation.validatePhone("+12"))
    }

    @Test
    fun `parsePostLink parses valid telegram post url and rejects malformed`() {
        val (parsed, err) = TelegramValidation.parsePostLink("https://t.me/BLACK_CYBER_FORCE/42")
        assertNull(err)
        assertEquals("BLACK_CYBER_FORCE", parsed?.username)
        assertEquals(42, parsed?.postId)

        val (badParsed, badErr) = TelegramValidation.parsePostLink("https://t.me/BLACK_CYBER_FORCE/abc")
        assertNull(badParsed)
        assertNotNull(badErr)
    }

    @Test
    fun `validateUsername strips at and tme prefix`() {
        val (clean, err) = TelegramValidation.validateUsername("@channel_18s")
        assertNull(err)
        assertEquals("channel_18s", clean)

        val (cleanUrl, errUrl) = TelegramValidation.validateUsername("https://t.me/BLACK_CYBER_FORCE")
        assertNull(errUrl)
        assertEquals("BLACK_CYBER_FORCE", cleanUrl)
    }

    @Test
    fun `reason presets preserve all 10 entries`() {
        assertEquals(10, ReportReason.entries.size)
        assertTrue(ReportReason.entries.any { it.number == 5 && it.tlObject == "InputReportReasonPornography" })
        assertTrue(ReportReason.entries.any { it.number == 8 && it.tlObject == "InputReportReasonSpam" })
    }

    @Test
    fun `random gmail generator outputs valid gmail addresses`() {
        val email = com.example.data.model.RandomGmailGenerator.generate()
        assertTrue(email.endsWith("@gmail.com"))
        assertTrue(TelegramValidation.isValidEmail(email))
    }

    @Test
    fun `moderation routing maps child abuse and copyright to specialized addresses`() {
        assertEquals(
            "stopca@telegram.org",
            com.example.data.model.TelegramModerationRouting.primaryEmailFor(ReportReason.CHILD_ABUSE)
        )
        assertEquals(
            "dmca@telegram.org",
            com.example.data.model.TelegramModerationRouting.primaryEmailFor(ReportReason.COPYRIGHT)
        )
        assertEquals(
            "abuse@telegram.org",
            com.example.data.model.TelegramModerationRouting.primaryEmailFor(ReportReason.SCAM_OR_SPAM)
        )
    }

    @Test
    fun `structured report body includes target url, reason, and contact email`() {
        val info = com.example.data.model.TargetInfo(
            title = "Sample Channel",
            username = "sample_chan",
            type = "Channel",
            id = 123456L,
            members = 250,
            description = "Test",
            postId = 99
        )
        val body = com.example.data.model.TelegramModerationRouting.buildStructuredReportBody(
            targetInfo = info,
            reason = ReportReason.SCAM_OR_SPAM,
            evidenceComment = "Phishing post",
            contactEmail = "alex.ops1234@gmail.com"
        )
        assertTrue(body.contains("https://t.me/sample_chan/99"))
        assertTrue(body.contains("Scam or spam"))
        assertTrue(body.contains("alex.ops1234@gmail.com"))
    }
}
