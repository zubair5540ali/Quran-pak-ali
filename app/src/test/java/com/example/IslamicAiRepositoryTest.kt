package com.example

import com.example.data.ai.DetectedLanguage
import com.example.data.ai.IslamicAiResult
import com.example.data.ai.PlaceholderIslamicAiRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IslamicAiRepositoryTest {

    @Test
    fun `language detection supports english urdu arabic and roman urdu`() {
        assertEquals(DetectedLanguage.ENGLISH, PlaceholderIslamicAiRepository.detectLanguage("What are the pillars of Islam?"))
        assertEquals(DetectedLanguage.URDU, PlaceholderIslamicAiRepository.detectLanguage("نماز میں خشوع کیسے پیدا کریں؟"))
        assertEquals(DetectedLanguage.ARABIC, PlaceholderIslamicAiRepository.detectLanguage("ما هي أركان الصلاة؟"))
        assertEquals(DetectedLanguage.ROMAN_URDU, PlaceholderIslamicAiRepository.detectLanguage("Wudu ke kitne farz hain?"))
    }

    @Test
    fun `islamic question returns clearly labeled sample with references and followups`() = runBlocking {
        val repo = PlaceholderIslamicAiRepository(maxRequestsPerWindow = 10)
        val res = repo.askQuestion("What are the obligatory acts of Wudu?", emptyList())
        assertTrue(res is IslamicAiResult.Success)
        val reply = (res as IslamicAiResult.Success).reply
        assertTrue(reply.isPlaceholder)
        assertFalse(reply.isOutOfScope)
        assertTrue(reply.references.isNotEmpty())
        assertTrue(reply.followUps.isNotEmpty())
        assertEquals(DetectedLanguage.ENGLISH, reply.language)
    }

    @Test
    fun `unrelated non islamic question is politely declined`() = runBlocking {
        val repo = PlaceholderIslamicAiRepository(maxRequestsPerWindow = 10)
        val res = repo.askQuestion("Who won the cricket match yesterday?", emptyList())
        assertTrue(res is IslamicAiResult.Success)
        val reply = (res as IslamicAiResult.Success).reply
        assertTrue(reply.isOutOfScope)
        assertTrue(reply.isPlaceholder)
    }

    @Test
    fun `rate limit triggers after max requests in window`() = runBlocking {
        val repo = PlaceholderIslamicAiRepository(maxRequestsPerWindow = 2, windowMillis = 60_000L)
        assertTrue(repo.askQuestion("Tell me about Salah", emptyList()) is IslamicAiResult.Success)
        assertTrue(repo.askQuestion("Tell me about Zakat", emptyList()) is IslamicAiResult.Success)
        assertTrue(repo.askQuestion("Tell me about Wudu", emptyList()) is IslamicAiResult.RateLimited)
        assertEquals(0, repo.remainingRequestsInWindow)
    }
}
