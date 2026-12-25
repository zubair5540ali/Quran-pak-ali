package com.example

import android.graphics.Bitmap
import com.example.data.ai.DetectedLanguage
import com.example.data.ai.FirebaseIslamicAiRepository
import com.example.data.ai.IslamicAiLanguageDetector
import com.example.data.ai.IslamicAiModelGateway
import com.example.data.ai.IslamicAiResponseParser
import com.example.data.ai.IslamicAiResult
import com.example.data.ai.IslamicChatMessage
import com.example.data.local.DailyIslamicKnowledgeCatalog
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class IslamicAiRepositoryTest {

    private class FakeGateway(
        private val responder: suspend (String, List<IslamicChatMessage>, Bitmap?, (String) -> Unit) -> String
    ) : IslamicAiModelGateway {
        val capturedPrompts = mutableListOf<String>()
        val capturedHistories = mutableListOf<List<IslamicChatMessage>>()
        val capturedImages = mutableListOf<Bitmap?>()

        override suspend fun streamStructuredReply(
            prompt: String,
            history: List<IslamicChatMessage>,
            imageBitmap: Bitmap?,
            onRawChunkAccumulated: (String) -> Unit
        ): String {
            capturedPrompts.add(prompt)
            capturedHistories.add(history)
            capturedImages.add(imageBitmap)
            return responder(prompt, history, imageBitmap, onRawChunkAccumulated)
        }
    }

    private fun jsonReply(
        answer: String,
        detectedLanguage: String,
        references: List<String> = emptyList(),
        followUps: List<String> = emptyList()
    ): String = JSONObject()
        .put("answer", answer)
        .put("detectedLanguage", detectedLanguage)
        .put("references", JSONArray(references))
        .put("followUps", JSONArray(followUps))
        .toString()

    @Test
    fun `language detection covers all requested languages accurately`() {
        assertEquals(DetectedLanguage.ENGLISH, IslamicAiLanguageDetector.detectLanguage("What are the pillars of Islam?"))
        assertEquals(DetectedLanguage.URDU, IslamicAiLanguageDetector.detectLanguage("نماز میں خشوع کیسے پیدا کریں؟"))
        assertEquals(DetectedLanguage.ARABIC, IslamicAiLanguageDetector.detectLanguage("ما هي أركان الصلاة؟"))
        assertEquals(DetectedLanguage.ROMAN_URDU, IslamicAiLanguageDetector.detectLanguage("Wudu ke kitne farz hain?"))
        assertEquals(DetectedLanguage.HINDI, IslamicAiLanguageDetector.detectLanguage("इस्लाम के पाँच स्तंभ क्या हैं?"))
        assertEquals(DetectedLanguage.BENGALI, IslamicAiLanguageDetector.detectLanguage("ইসলামের পাঁচটি স্তম্ভ কী কী?"))
        assertEquals(DetectedLanguage.TURKISH, IslamicAiLanguageDetector.detectLanguage("Namaz nasıl kılınır?"))
        assertEquals(DetectedLanguage.INDONESIAN, IslamicAiLanguageDetector.detectLanguage("Bagaimana cara sholat yang benar dalam Islam?"))
        assertEquals(DetectedLanguage.MALAY, IslamicAiLanguageDetector.detectLanguage("Apakah rukun solat dalam Islam?"))
        assertEquals(DetectedLanguage.PERSIAN, IslamicAiLanguageDetector.detectLanguage("حکم نماز چند است؟"))
        assertEquals(DetectedLanguage.FRENCH, IslamicAiLanguageDetector.detectLanguage("Quelle est la signification de la prière en Islam?"))
        assertEquals(DetectedLanguage.SPANISH, IslamicAiLanguageDetector.detectLanguage("¿Cuántos pilares tiene el Islam?"))
        assertEquals(DetectedLanguage.ENGLISH, IslamicAiLanguageDetector.detectLanguage("What is the difference between Sunnah and Wajib rakat in Fajr?"))
    }

    @Test
    fun `all eleven test questions receive distinct language-matched replies with verified references`() = runBlocking {
        data class TestPrompt(val question: String, val expectedLang: DetectedLanguage, val sampleReply: String, val reference: String)

        val elevenQuestions = listOf(
            // 5 English
            TestPrompt("What is the meaning of Surah Al-Fatiha?", DetectedLanguage.ENGLISH, "Surah Al-Fatiha is the opening Surah praising Allah and asking for guidance to the straight path.", "Surah Al-Fatihah 1:1–7"),
            TestPrompt("Explain Ayat-ul-Kursi.", DetectedLanguage.ENGLISH, "Ayat-ul-Kursi (2:255) affirms Allah's absolute oneness, life, knowledge, and sovereignty.", "Surah Al-Baqarah 2:255"),
            TestPrompt("How many Rakats are in Fajr?", DetectedLanguage.ENGLISH, "Fajr consists of 2 Sunnah Mu'akkadah rakats followed by 2 Fard rakats (4 total).", "Sahih al-Bukhari"),
            TestPrompt("What is the difference between Zakat and Sadaqah?", DetectedLanguage.ENGLISH, "Zakat is obligatory annual charity on qualifying wealth above Nisab, while Sadaqah is voluntary charity anytime.", "Surah At-Tawbah 9:60"),
            TestPrompt("Explain the meaning of Bismillah.", DetectedLanguage.ENGLISH, "Bismillah-ir-Rahman-ir-Rahim means In the name of Allah, the Most Gracious, the Most Merciful.", "Surah Al-Fatihah 1:1"),
            // 3 Urdu
            TestPrompt("سورۃ الفاتحہ کی تفسیر بتائیں۔", DetectedLanguage.URDU, "سورۃ الفاتحہ قرآن مجید کی پہلی سورت ہے جو اللہ کی حمد اور صراطِ مستقیم کی دعا سکھاتی ہے۔", "سورۃ الفاتحہ 1:1–7"),
            TestPrompt("فجر کی نماز کا طریقہ سمجھائیں۔", DetectedLanguage.URDU, "فجر کی نماز میں پہلے دو رکعت سنتِ مؤکدہ اور پھر دو رکعت فرض ادا کی جاتی ہیں۔", "صحیح بخاری"),
            TestPrompt("نماز کی اہمیت کیا ہے؟", DetectedLanguage.URDU, "نماز اسلام کا دوسرا بڑا رکن ہے اور اللہ سے بندے کا براہِ راست تعلق قائم کرتی ہے۔", "سورۃ العنکبوت 29:45"),
            // 2 Roman Urdu
            TestPrompt("Mujhe namaz ka tareeqa samjhao.", DetectedLanguage.ROMAN_URDU, "Namaz niyyat aur Takbeer-e-Tahrima se shuru hoti hai, phir Qiyam, Ruku, Qaumah, do Sajde aur Tashahhud.", "Sahih Muslim"),
            TestPrompt("Allah ke 99 naam mein se 5 naam batao.", DetectedLanguage.ROMAN_URDU, "Ar-Rahman, Ar-Rahim, Al-Malik, Al-Quddus aur As-Salam Allah ke khoobsurat naam hain.", "Surah Al-Hashr 59:22–24"),
            // 1 Arabic
            TestPrompt("ما معنى بسم الله الرحمن الرحيم؟", DetectedLanguage.ARABIC, "معناها: أبدأ باسم الله المتصف بالرحمة الواسعة للجميع وبالرحمة الخاصة بالمؤمنين.", "سورة الفاتحة 1:1")
        )

        val gateway = FakeGateway { prompt, _, _, onChunk ->
            val matched = elevenQuestions.first { prompt.contains(it.question) }
            val json = jsonReply(
                answer = matched.sampleReply,
                detectedLanguage = matched.expectedLang.name,
                references = listOf(matched.reference),
                followUps = listOf("Follow up for ${matched.expectedLang.name}")
            )
            onChunk(json.take(36))
            onChunk(json)
            json
        }

        val repo = FirebaseIslamicAiRepository(maxRequestsPerWindow = 20, gatewayOverride = gateway)
        val answers = mutableSetOf<String>()

        elevenQuestions.forEachIndexed { index, item ->
            val previews = mutableListOf<String>()
            val result = repo.askQuestion(
                question = item.question,
                history = emptyList(),
                preferredLanguage = DetectedLanguage.AUTO,
                onPartialAnswer = { previews.add(it) }
            )
            assertTrue("Expected Success for Q${index + 1}", result is IslamicAiResult.Success)
            val reply = (result as IslamicAiResult.Success).reply
            assertFalse(reply.isPlaceholder)
            assertEquals("Wrong language for Q${index + 1}", item.expectedLang, reply.language)
            assertEquals(item.sampleReply, reply.text)
            assertTrue(reply.references.contains(item.reference))
            assertTrue(gateway.capturedPrompts[index].contains(item.question))
            assertTrue(answers.add(reply.text))
            assertTrue(previews.isNotEmpty())
        }
        assertEquals(11, answers.size)
    }

    @Test
    fun `image question attaches bitmap and beginner mode sets directive`() = runBlocking {
        val gateway = FakeGateway { prompt, _, image, _ ->
            assertTrue(prompt.contains("IMAGE_ATTACHED: YES"))
            assertTrue(prompt.contains("BEGINNER_MODE: ON"))
            assertNotNull(image)
            jsonReply("This page shows Surah Al-Ikhlas (112:1–4).", "ENGLISH", listOf("Surah Al-Ikhlas 112:1–4"))
        }
        val repo = FirebaseIslamicAiRepository(maxRequestsPerWindow = 10, gatewayOverride = gateway)
        val fakeBitmap = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)

        val result = repo.askQuestion(
            question = "",
            history = emptyList(),
            preferredLanguage = DetectedLanguage.AUTO,
            beginnerMode = true,
            imageBitmap = fakeBitmap
        )
        assertTrue(result is IslamicAiResult.Success)
        assertEquals("Surah Al-Ikhlas 112:1–4", (result as IslamicAiResult.Success).reply.references.first())
    }

    @Test
    fun `error messages never expose developer diagnostics or technical codes`() = runBlocking {
        val appCheckRepo = FirebaseIslamicAiRepository(
            gatewayOverride = FakeGateway { _, _, _, _ -> throw RuntimeException("App Check attestation failed HTTP 403") }
        )
        val err = appCheckRepo.askQuestion("What is Salah?", emptyList())
        assertTrue(err is IslamicAiResult.Error)
        val msg = (err as IslamicAiResult.Error).message
        assertEquals("Islamic AI is temporarily unavailable. Please try again later.", msg)
        assertFalse(msg.contains("App Check", ignoreCase = true))
        assertFalse(msg.contains("403"))
        assertFalse(msg.contains("Firebase", ignoreCase = true))

        val networkRepo = FirebaseIslamicAiRepository(
            gatewayOverride = FakeGateway { _, _, _, _ -> throw RuntimeException("Unable to resolve host api.example.com") }
        )
        val netErr = networkRepo.askQuestion("What is Zakat?", emptyList()) as IslamicAiResult.Error
        assertEquals("Please check your internet connection.", netErr.message)

        val timeoutRepo = FirebaseIslamicAiRepository(
            gatewayOverride = FakeGateway { _, _, _, _ ->
                withTimeout(1L) {
                    kotlinx.coroutines.delay(500L)
                    ""
                }
            }
        )
        val timeoutErr = timeoutRepo.askQuestion("What is Hajj?", emptyList()) as IslamicAiResult.Error
        assertEquals("Unable to generate an answer right now.", timeoutErr.message)

        val emptyRepo = FirebaseIslamicAiRepository(
            gatewayOverride = FakeGateway { _, _, _, _ -> "   " }
        )
        val emptyErr = emptyRepo.askQuestion("What is Sawm?", emptyList()) as IslamicAiResult.Error
        assertEquals("Unable to generate an answer right now.", emptyErr.message)
    }

    @Test
    fun `session history excludes placeholders and stays isolated per call`() = runBlocking {
        val gateway = FakeGateway { _, _, _, _ -> jsonReply("Distinct session answer", "ENGLISH") }
        val repo = FirebaseIslamicAiRepository(maxRequestsPerWindow = 10, gatewayOverride = gateway)

        val sessionAHistory = listOf(
            IslamicChatMessage(1, "session_a", true, "First question in A", language = DetectedLanguage.ENGLISH),
            IslamicChatMessage(2, "session_a", false, "Old placeholder reply", isPlaceholder = true),
            IslamicChatMessage(3, "session_a", false, "Verified live reply in A", isPlaceholder = false)
        )

        repo.askQuestion("Follow-up in A", sessionAHistory)
        repo.askQuestion("Brand new question in B", emptyList())

        assertEquals(2, gateway.capturedHistories[0].size)
        assertFalse(gateway.capturedHistories[0].any { it.isPlaceholder })
        assertTrue(gateway.capturedHistories[1].isEmpty())
    }

    @Test
    fun `streaming answer preview decodes unicode escapes without exposing raw json`() {
        val partial1 = """{"answer":"Assalamu Alaikum\n\u0628\u0633\u0645"""
        val preview1 = IslamicAiResponseParser.extractStreamingAnswerPreview(partial1)
        assertEquals("Assalamu Alaikum\nبسم", preview1)
        assertFalse(preview1.contains("{"))

        val parsed = IslamicAiResponseParser.parseStructuredReply(
            rawJson = jsonReply("Full answer text", "ROMAN_URDU", listOf("Sahih Muslim"), listOf("Agla sawal?")),
            fallbackLanguage = DetectedLanguage.ENGLISH
        )
        assertEquals(DetectedLanguage.ROMAN_URDU, parsed.language)
        assertNotEquals(DetectedLanguage.ENGLISH, parsed.language)
    }

    @Test
    fun `daily islamic knowledge catalog has verified references and complete multilingual content`() {
        val allItems = DailyIslamicKnowledgeCatalog.dailyAyahs +
            DailyIslamicKnowledgeCatalog.dailyHadiths +
            DailyIslamicKnowledgeCatalog.dailyDuas +
            DailyIslamicKnowledgeCatalog.dailyLessons +
            DailyIslamicKnowledgeCatalog.morningAzkar +
            DailyIslamicKnowledgeCatalog.eveningAzkar

        assertTrue(allItems.size >= 18)
        assertEquals(allItems.size, allItems.map { it.id }.toSet().size)
        allItems.forEach { item ->
            assertTrue("Blank arabic for ${item.id}", item.arabicText.isNotBlank())
            assertTrue("Blank urdu for ${item.id}", item.urduTranslation.isNotBlank())
            assertTrue("Blank english for ${item.id}", item.englishTranslation.isNotBlank())
            assertTrue("Blank reference for ${item.id}", item.reference.isNotBlank())
            val card = DailyIslamicKnowledgeCatalog.formatShareCard(item)
            assertTrue(card.contains(item.reference))
            assertTrue(card.contains(item.arabicText))
        }
    }

    @Test
    fun `rate limit triggers after max requests in window`() = runBlocking {
        val repo = FirebaseIslamicAiRepository(
            maxRequestsPerWindow = 2,
            windowMillis = 60_000L,
            gatewayOverride = FakeGateway { prompt, _, _, _ -> jsonReply("Reply ${prompt.hashCode()}", "ENGLISH") }
        )
        assertTrue(repo.askQuestion("Tell me about Salah", emptyList()) is IslamicAiResult.Success)
        assertTrue(repo.askQuestion("Tell me about Zakat", emptyList()) is IslamicAiResult.Success)
        assertTrue(repo.askQuestion("Tell me about Wudu", emptyList()) is IslamicAiResult.RateLimited)
        assertEquals(0, repo.remainingRequestsInWindow)
    }
}
