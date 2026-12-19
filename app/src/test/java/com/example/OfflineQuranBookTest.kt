package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.OfflineQuranBookRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OfflineQuranBookTest {

    @Test
    fun `complete offline Quran asset has all 114 surahs 30 juz 604 pages and 6236 ayahs`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val book = OfflineQuranBookRepository.loadCompleteQuran(context)

        // All 114 Surahs
        assertEquals("Expected 114 Surahs", 114, book.surahs.size)
        assertEquals((1..114).toList(), book.surahs.map { it.number })
        book.surahs.forEach { s ->
            assertTrue("Surah ${s.number} English name blank", s.englishName.isNotBlank())
            assertTrue("Surah ${s.number} Arabic name blank", s.arabicName.isNotBlank())
            assertTrue("Surah ${s.number} ayahCount must be > 0", s.ayahCount > 0)
            assertTrue("Surah ${s.number} startPage out of range", s.startPage in 1..604)
            assertTrue("Surah ${s.number} startJuz out of range", s.startJuz in 1..30)
        }

        // All 30 Juz
        assertEquals("Expected 30 Juz", 30, book.juzList.size)
        assertEquals((1..30).toList(), book.juzList.map { it.number })

        // All 604 Mushaf pages present and non-empty
        assertEquals("Expected totalPages = 604", 604, book.totalPages)
        assertEquals("Expected 604 page entries", 604, book.pages.size)
        val seenKeys = HashSet<String>(6300)
        var totalAyahs = 0
        for (pg in 1..604) {
            val pageAyahs = book.pages[pg].orEmpty()
            assertTrue("Page $pg must not be empty", pageAyahs.isNotEmpty())
            pageAyahs.forEach { ay ->
                assertEquals("Ayah page mismatch on page $pg", pg, ay.page)
                assertTrue("Arabic text blank for ${ay.key}", ay.arabicText.isNotBlank())
                assertTrue("Urdu translation blank for ${ay.key}", ay.urduText.isNotBlank())
                assertTrue("Duplicate Ayah ${ay.key}", seenKeys.add(ay.key))
                totalAyahs += 1
            }
        }
        assertEquals("Expected exactly 6236 Ayahs", 6236, totalAyahs)

        // Authentic Mushaf page boundaries
        assertEquals(1, OfflineQuranBookRepository.findPageForSurahAyah(book, 1, 1))
        assertEquals(1, OfflineQuranBookRepository.findPageForSurahAyah(book, 1, 7))
        assertEquals(2, OfflineQuranBookRepository.findPageForSurahAyah(book, 2, 1))
        assertEquals(187, OfflineQuranBookRepository.findPageForSurahAyah(book, 9, 1))
        assertEquals(604, OfflineQuranBookRepository.findPageForSurahAyah(book, 112, 1))
        assertEquals(604, OfflineQuranBookRepository.findPageForSurahAyah(book, 114, 6))

        // Page 1 contains Al-Fatihah 1..7, Bismillah preserved as Ayah 1
        val page1 = book.pages[1].orEmpty()
        assertEquals(7, page1.size)
        assertTrue(page1.first().arabicText.contains("بِسْمِ"))

        // Surah 9 At-Tawbah begins directly without Bismillah prefix
        val surah9First = book.pages[187].orEmpty().first { it.surahNumber == 9 && it.ayahNumber == 1 }
        assertFalse(surah9First.arabicText.startsWith("بِسْمِ"))
    }

    @Test
    fun `arabic indic digits format correctly`() {
        assertEquals("١", OfflineQuranBookRepository.toArabicIndicDigits(1))
        assertEquals("١١٤", OfflineQuranBookRepository.toArabicIndicDigits(114))
        assertEquals("٦٠٤", OfflineQuranBookRepository.toArabicIndicDigits(604))
    }

    @Test
    fun `asma ul husna catalog has 99 valid names and arabic urdu fonts are full`() {
        val names = com.example.data.local.AsmaUlHusnaCatalog.allNames
        assertEquals("Expected 99 Names of Allah", 99, names.size)
        assertEquals((1..99).toList(), names.map { it.number })
        names.forEach { n ->
            assertTrue("Name ${n.number} Arabic blank", n.arabic.isNotBlank())
            assertTrue("Name ${n.number} Urdu blank", n.urduMeaning.isNotBlank())
            assertTrue("Name ${n.number} transliteration blank", n.transliteration.isNotBlank())
        }

        val context = ApplicationProvider.getApplicationContext<Context>()
        listOf(
            R.font.amiri to 300_000,
            R.font.amiri_bold to 300_000,
            R.font.noto_nastaliq_urdu to 400_000
        ).forEach { (resId, minBytes) ->
            val size = context.resources.openRawResource(resId).use { it.readBytes().size }
            assertTrue("Font res $resId too small ($size bytes) — likely missing Arabic/Urdu glyphs", size >= minBytes)
        }
    }
}
