package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.HadithLibraryRepository
import com.example.data.local.IslamicLibraryCatalog
import com.example.data.model.RecentHadithEntry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HadithLibraryTest {

    @Test
    fun `catalog contains all 9 collections with arabic urdu and api slugs`() {
        val books = IslamicLibraryCatalog.hadithBooks
        assertEquals(9, books.size)
        val expectedIds = listOf(
            "bukhari", "muslim", "abudawood", "tirmidhi", "nasai",
            "ibnmajah", "muwatta", "nawawi", "dehlawi"
        )
        assertEquals(expectedIds, books.map { it.id })
        books.forEach { b ->
            assertTrue("${b.id} title blank", b.title.isNotBlank())
            assertTrue("${b.id} arabicTitle blank", b.arabicTitle.isNotBlank())
            assertTrue("${b.id} urduTitle blank", b.urduTitle.isNotBlank())
            assertTrue("${b.id} apiSlug blank", b.apiSlug.isNotBlank())
        }
    }

    @Test
    fun `verified books index loads all 9 collections and 396 chapters`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val index = HadithLibraryRepository.loadBooksIndex(context)
        assertEquals(9, index.size)

        var totalChapters = 0
        IslamicLibraryCatalog.hadithBooks.forEach { book ->
            val chapters = index[book.id].orEmpty()
            assertTrue("${book.id} should have chapters", chapters.isNotEmpty())
            chapters.forEach { ch ->
                assertTrue("${book.id} ch ${ch.number} title blank", ch.title.isNotBlank())
                if (ch.firstNumber > 0) {
                    assertTrue(
                        "${book.id} ch ${ch.number} invalid range ${ch.firstNumber}..${ch.lastNumber}",
                        ch.lastNumber >= ch.firstNumber
                    )
                }
            }
            totalChapters += chapters.size
        }
        assertEquals("Expected 396 real chapters across 9 collections", 396, totalChapters)
    }

    @Test
    fun `offline starter bundles include complete nawawi dehlawi bukhari ch1 and verified starters`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()

        val nawawi = HadithLibraryRepository.loadChapter(context, "nawawi", 1, forceDownload = false)
        assertTrue(nawawi.isComplete)
        assertTrue(nawawi.isFromOfflineCache)
        assertEquals(42, nawawi.hadiths.size)
        assertTrue(nawawi.hadiths.all { it.arabicText.isNotBlank() && it.englishText.isNotBlank() })

        val dehlawi = HadithLibraryRepository.loadChapter(context, "dehlawi", 1, forceDownload = false)
        assertTrue(dehlawi.isComplete)
        assertEquals(40, dehlawi.hadiths.size)
        assertTrue(dehlawi.hadiths.all { it.arabicText.isNotBlank() && it.englishText.isNotBlank() })

        val bukhariCh1 = HadithLibraryRepository.loadChapter(context, "bukhari", 1, forceDownload = false)
        assertTrue(bukhariCh1.isComplete)
        assertEquals(7, bukhariCh1.hadiths.size)
        assertTrue(bukhariCh1.hadiths.all { it.arabicText.isNotBlank() && it.englishText.isNotBlank() && it.urduText.isNotBlank() })

        val downloaded = HadithLibraryRepository.getDownloadedChaptersMap(context)
        assertTrue(downloaded["nawawi"]?.contains(1) == true)
        assertTrue(downloaded["dehlawi"]?.contains(1) == true)
        assertTrue(downloaded["bukhari"]?.contains(1) == true)

        listOf("muslim", "abudawood", "tirmidhi", "nasai", "ibnmajah", "muwatta").forEach { bookId ->
            assertTrue("$bookId should have offline starter", HadithLibraryRepository.hasOfflineStarter(context, bookId, 1))
        }
    }

    @Test
    fun `normalizeArabic strips harakat and unifies alef ya ta marbuta`() {
        val withTashkeel = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ"
        val normalized = HadithLibraryRepository.normalizeArabic(withTashkeel)
        assertEquals("انما الاعمال بالنيات", normalized)
        assertEquals("صلاه", HadithLibraryRepository.normalizeArabic("صَلَاة"))
        assertEquals("علي", HadithLibraryRepository.normalizeArabic("عَلَى"))
    }

    @Test
    fun `findChapterForHadithNumber resolves ranges accurately`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bukhariChapters = HadithLibraryRepository.loadBooksIndex(context)["bukhari"].orEmpty()
        val ch1 = HadithLibraryRepository.findChapterForHadithNumber(bukhariChapters, "1")
        assertNotNull(ch1)
        assertEquals(1, ch1?.number)

        val ch7 = HadithLibraryRepository.findChapterForHadithNumber(bukhariChapters, "7")
        assertNotNull(ch7)
        assertEquals(1, ch7?.number)

        val ch8 = HadithLibraryRepository.findChapterForHadithNumber(bukhariChapters, "8")
        assertNotNull(ch8)
        assertEquals(2, ch8?.number)

        assertNull(HadithLibraryRepository.findChapterForHadithNumber(bukhariChapters, "999999"))
        assertNull(HadithLibraryRepository.findChapterForHadithNumber(bukhariChapters, "abc"))
    }

    @Test
    fun `searchOfflineHadiths matches number arabic without harakat urdu and english`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()

        val byNum = HadithLibraryRepository.searchOfflineHadiths(context, "1", "bukhari")
        assertTrue(byNum.any { it.hadith.number == "1" })

        val byArabic = HadithLibraryRepository.searchOfflineHadiths(context, "انما الاعمال", null)
        assertTrue(byArabic.isNotEmpty())

        val byEnglish = HadithLibraryRepository.searchOfflineHadiths(context, "intentions", null)
        assertTrue(byEnglish.isNotEmpty())

        val byUrdu = HadithLibraryRepository.searchOfflineHadiths(context, "نیت", "bukhari")
        assertTrue(byUrdu.isNotEmpty())
    }

    @Test
    fun `recordRecentHadith persists and deduplicates entries`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        HadithLibraryRepository.recordRecentHadith(
            context,
            RecentHadithEntry(
                bookmarkId = "bukhari_1",
                bookId = "bukhari",
                bookTitle = "Sahih al-Bukhari",
                chapterNumber = 1,
                chapterTitle = "Revelation",
                number = "1",
                arabicPreview = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ",
                urduPreview = "اعمال کا دارومدار نیتوں پر ہے",
                englishPreview = "Actions are judged by intentions",
                readAt = 100L
            )
        )
        val after = HadithLibraryRepository.recordRecentHadith(
            context,
            RecentHadithEntry(
                bookmarkId = "bukhari_1",
                bookId = "bukhari",
                bookTitle = "Sahih al-Bukhari",
                chapterNumber = 1,
                chapterTitle = "Revelation",
                number = "1",
                arabicPreview = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ",
                urduPreview = "اعمال کا دارومدار نیتوں پر ہے",
                englishPreview = "Actions are judged by intentions",
                readAt = 200L
            )
        )
        assertEquals(1, after.count { it.bookmarkId == "bukhari_1" })
        assertEquals("bukhari_1", HadithLibraryRepository.loadRecentHadiths(context).first().bookmarkId)
    }
}
