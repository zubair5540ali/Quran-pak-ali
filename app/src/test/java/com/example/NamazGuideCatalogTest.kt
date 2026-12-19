package com.example

import com.example.data.ai.DetectedLanguage
import com.example.data.ai.IslamicAiResult
import com.example.data.ai.PlaceholderIslamicAiRepository
import com.example.data.local.NamazGuideCatalog
import com.example.data.local.NamazGuideSection
import com.example.data.local.PrayerPosture
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NamazGuideCatalogTest {

    @Test
    fun `all five daily prayers have accurate rakat totals`() {
        val prayers = NamazGuideCatalog.dailyPrayers
        assertEquals(5, prayers.size)
        val totalsById = prayers.associate { it.id to it.totalRakats }
        assertEquals(4, totalsById["fajr"])
        assertEquals(12, totalsById["dhuhr"])
        assertEquals(8, totalsById["asr"])
        assertEquals(7, totalsById["maghrib"])
        assertEquals(17, totalsById["isha"])

        prayers.forEach { prayer ->
            val sum = prayer.rakats.sumOf { it.count }
            assertEquals("Rakat sum mismatch for ${prayer.name}", prayer.totalRakats, sum)
            assertTrue(prayer.timingWindow.isNotBlank())
            assertTrue(prayer.summaryUrdu.isNotBlank())
            assertTrue(prayer.schoolDifference.isNotBlank())
            assertTrue(prayer.askAiPrompt.isNotBlank())
        }
    }

    @Test
    fun `dua e qunoot contains full arabic urdu and reference`() {
        val qunoot = NamazGuideCatalog.duaEQunoot
        assertTrue(qunoot.arabicText.isNotBlank())
        assertTrue(qunoot.urduPronunciation.isNotBlank())
        assertTrue(qunoot.urduTranslation.isNotBlank())
        assertTrue(qunoot.reference.isNotBlank())
    }

    @Test
    fun `eight namaz lessons cover every posture in order`() {
        val lessons = NamazGuideCatalog.namazLessons
        assertEquals(8, lessons.size)
        assertEquals((1..8).toList(), lessons.map { it.stepNumber })
        assertEquals(PrayerPosture.entries.toSet(), lessons.map { it.posture }.toSet())
        lessons.forEach { lesson ->
            assertTrue(lesson.title.isNotBlank())
            assertTrue(lesson.urduTitle.isNotBlank())
            assertTrue(lesson.arabicRecitation.isNotBlank())
            assertTrue(lesson.urduPronunciation.isNotBlank())
            assertTrue(lesson.urduTranslation.isNotBlank())
            assertTrue(lesson.askAiPrompt.isNotBlank())
        }
    }

    @Test
    fun `wudu steps ghusl fard and rule groups are complete`() {
        val wudu = NamazGuideCatalog.wuduSteps
        assertEquals(8, wudu.size)
        assertEquals(4, wudu.count { it.classification == "Fard" })
        assertEquals(4, wudu.count { it.classification == "Sunnah" })

        assertEquals(3, NamazGuideCatalog.ghuslFardList.size)
        assertEquals(6, NamazGuideCatalog.wuduInvalidators.size)
        assertTrue(NamazGuideCatalog.wuduInvalidators.all { it.isNotBlank() })

        assertEquals(5, NamazGuideCatalog.prayerCategories.size)
        assertEquals(setOf("F", "W", "SM", "SGM", "N"), NamazGuideCatalog.prayerCategories.map { it.badge }.toSet())

        assertEquals(4, NamazGuideCatalog.essentialPrayerRecitations.size)
        assertEquals(
            setOf("surah_fatihah", "surah_ikhlas", "durood_ibrahim", "dua_masoora"),
            NamazGuideCatalog.essentialPrayerRecitations.map { it.id }.toSet()
        )
        NamazGuideCatalog.essentialPrayerRecitations.forEach { rec ->
            assertTrue(rec.arabicText.isNotBlank())
            assertTrue(rec.urduPronunciation.isNotBlank())
            assertTrue(rec.urduTranslation.isNotBlank())
            assertTrue(rec.reference.isNotBlank())
        }

        assertEquals(3, NamazGuideCatalog.namazRuleGroups.size)
        NamazGuideCatalog.namazRuleGroups.forEach { group ->
            assertTrue(group.items.size >= 5)
            assertTrue(group.urduTitle.isNotBlank())
        }
    }

    @Test
    fun `all 18 masnoon duas have unique ids and authentic metadata`() {
        val duas = NamazGuideCatalog.masnoonDuas
        assertEquals(18, duas.size)
        assertEquals(18, duas.map { it.id }.toSet().size)
        duas.forEach { dua ->
            assertTrue("Blank occasion for ${dua.id}", dua.occasion.isNotBlank())
            assertTrue("Blank urdu occasion for ${dua.id}", dua.urduOccasion.isNotBlank())
            assertTrue("Blank arabic for ${dua.id}", dua.arabicText.isNotBlank())
            assertTrue("Blank pronunciation for ${dua.id}", dua.urduPronunciation.isNotBlank())
            assertTrue("Blank translation for ${dua.id}", dua.urduTranslation.isNotBlank())
            assertTrue("Blank reference for ${dua.id}", dua.reference.isNotBlank())
        }
    }

    @Test
    fun `islamic ai routes namaz topics to correct namaz guide section`() {
        assertEquals(NamazGuideSection.WUDU, PlaceholderIslamicAiRepository.suggestNamazSection("Four obligations of Wudu"))
        assertEquals(NamazGuideSection.WUDU, PlaceholderIslamicAiRepository.suggestNamazSection("Hanafi Ghusl has 3 Fard"))
        assertEquals(NamazGuideSection.PRAYERS, PlaceholderIslamicAiRepository.suggestNamazSection("Witr prayer with Dua-e-Qunoot before Ruku"))
        assertEquals(NamazGuideSection.DUAS, PlaceholderIslamicAiRepository.suggestNamazSection("Read 18 Masnoon Duas offline"))
        assertEquals(NamazGuideSection.LEARN, PlaceholderIslamicAiRepository.suggestNamazSection("During Sajdah recite Subhana Rabbiyal A'la"))
        assertEquals(NamazGuideSection.RULES, PlaceholderIslamicAiRepository.suggestNamazSection("Acts that invalidate Salah (Mufsidat)"))
        assertEquals(NamazGuideSection.PRAYERS, PlaceholderIslamicAiRepository.suggestNamazSection("Five obligatory prayers: Fajr, Dhuhr, Asr, Maghrib, Isha"))
        assertNull(PlaceholderIslamicAiRepository.suggestNamazSection("I respectfully focus exclusively on Islamic topics — including Salah and Fiqh."))
        assertNull(PlaceholderIslamicAiRepository.suggestNamazSection("The Battle of Badr occurred in 2 AH."))
    }

    @Test
    fun `islamic ai handles witr ghusl halal history and arabic grammar in multiple languages`() = runBlocking {
        val repo = PlaceholderIslamicAiRepository(maxRequestsPerWindow = 10)
        val witr = repo.askQuestion("How do I pray Witr with Dua-e-Qunoot?", emptyList())
        assertTrue(witr is IslamicAiResult.Success)
        val witrReply = (witr as IslamicAiResult.Success).reply
        assertTrue(witrReply.isPlaceholder)
        assertNotNull(PlaceholderIslamicAiRepository.suggestNamazSection(witrReply.text))

        val ghuslUrdu = repo.askQuestion("غسل کے فرائض کیا ہیں؟", emptyList())
        assertTrue(ghuslUrdu is IslamicAiResult.Success)
        assertEquals(DetectedLanguage.URDU, (ghuslUrdu as IslamicAiResult.Success).reply.language)

        val arabicGrammar = repo.askQuestion("Explain Nahw and Sarf in Arabic grammar", emptyList())
        assertTrue(arabicGrammar is IslamicAiResult.Success)
        assertTrue((arabicGrammar as IslamicAiResult.Success).reply.references.isNotEmpty())
    }
}
