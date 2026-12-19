package com.example.data.local

import android.content.Context
import com.example.data.model.MushafAyah
import com.example.data.model.MushafBookData
import com.example.data.model.MushafJuz
import com.example.data.model.MushafSurah
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject

object OfflineQuranBookRepository {

    private const val ASSET_FILE = "quran_complete_ur.json"
    private val loadMutex = Mutex()

    @Volatile
    private var cachedBook: MushafBookData? = null

    private val juzArabicNames = listOf(
        "الم", "سيقول", "تلك الرسل", "لن تنالوا", "والمحصنات",
        "لا يحب الله", "وإذا سمعوا", "ولو أننا", "قال الملأ", "واعلموا",
        "يعتذرون", "وما من دابة", "وما أبرئ", "ربما", "سبحان الذي",
        "قال ألم", "اقترب للناس", "قد أفلح", "وقال الذين", "أمن خلق",
        "اتل ما أوحي", "ومن يقنت", "وما لي", "فمن أظلم", "إليه يرد",
        "حم", "قال فما خطبكم", "قد سمع الله", "تبارك الذي", "عمّ"
    )

    suspend fun loadCompleteQuran(context: Context): MushafBookData = loadMutex.withLock {
        cachedBook?.let { return it }
        return withContext(Dispatchers.IO) {
            val raw = context.assets.open(ASSET_FILE).bufferedReader(Charsets.UTF_8).use { it.readText() }
            val parsed = parseJson(raw)
            cachedBook = parsed
            parsed
        }
    }

    fun parseJson(rawJson: String): MushafBookData {
        val root = JSONObject(rawJson)
        val source = root.optString("source", "Offline Verified Quran")

        val surahArr = root.getJSONArray("surahs")
        val surahs = ArrayList<MushafSurah>(surahArr.length())
        val surahNameByNumber = HashMap<Int, String>(surahArr.length())
        for (i in 0 until surahArr.length()) {
            val row = surahArr.getJSONArray(i)
            val s = MushafSurah(
                number = row.getInt(0),
                englishName = row.getString(1),
                translation = row.getString(2),
                arabicName = row.getString(3),
                revelationType = row.getString(4),
                ayahCount = row.getInt(5),
                startPage = row.getInt(6),
                startJuz = row.getInt(7)
            )
            surahs.add(s)
            surahNameByNumber[s.number] = s.englishName
        }

        val ayahArr = root.getJSONArray("ayahs")
        val pagesMap = LinkedHashMap<Int, MutableList<MushafAyah>>(604)
        val juzFirst = LinkedHashMap<Int, MushafAyah>(30)

        for (i in 0 until ayahArr.length()) {
            val row = ayahArr.getJSONArray(i)
            val ayah = MushafAyah(
                surahNumber = row.getInt(0),
                ayahNumber = row.getInt(1),
                page = row.getInt(2),
                juz = row.getInt(3),
                arabicText = row.getString(4),
                urduText = row.getString(5)
            )
            pagesMap.getOrPut(ayah.page) { ArrayList(12) }.add(ayah)
            if (!juzFirst.containsKey(ayah.juz)) {
                juzFirst[ayah.juz] = ayah
            }
        }

        val juzList = juzFirst.entries.sortedBy { it.key }.map { (juzNum, firstAyah) ->
            MushafJuz(
                number = juzNum,
                arabicLabel = juzArabicNames.getOrElse(juzNum - 1) { "جزء $juzNum" },
                startPage = firstAyah.page,
                startSurahNumber = firstAyah.surahNumber,
                startSurahName = surahNameByNumber[firstAyah.surahNumber].orEmpty(),
                startAyahNumber = firstAyah.ayahNumber
            )
        }

        val orderedPages = (1..604).associateWith { pg -> pagesMap[pg].orEmpty() }
        return MushafBookData(
            source = source,
            surahs = surahs,
            juzList = juzList,
            pages = orderedPages,
            totalPages = 604
        )
    }

    fun findPageForSurahAyah(book: MushafBookData, surahNumber: Int, ayahNumber: Int): Int {
        for (pg in 1..book.totalPages) {
            val list = book.pages[pg].orEmpty()
            if (list.any { it.surahNumber == surahNumber && it.ayahNumber == ayahNumber }) {
                return pg
            }
        }
        return book.surahs.firstOrNull { it.number == surahNumber }?.startPage ?: 1
    }

    fun toArabicIndicDigits(value: Int): String {
        val map = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return value.toString().map { ch ->
            if (ch in '0'..'9') map[ch - '0'] else ch
        }.joinToString("")
    }
}
