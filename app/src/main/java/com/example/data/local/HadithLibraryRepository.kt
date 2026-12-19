package com.example.data.local

import android.content.Context
import com.example.data.model.HadithBook
import com.example.data.model.HadithChapter
import com.example.data.model.HadithGrade
import com.example.data.model.HadithItem
import com.example.data.model.RecentHadithEntry
import com.example.security.AppSecurityGuard
import com.example.security.SecurityEventType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ConnectionSpec
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

data class HadithSearchHit(
    val book: HadithBook,
    val chapterNumber: Int,
    val chapterTitle: String,
    val hadith: HadithItem
)

/**
 * Verified Hadith library repository backed by:
 * 1. Bundled offline verified assets (`hadith_books_index.json` for all 396 chapters +
 *    `hadith_offline_starter.json` containing complete 40 Hadith Nawawi, complete 40 Hadith
 *    Dehlawi, complete Sahih al-Bukhari Ch.1, and verified Arabic/Urdu/English Ch.1 starters
 *    for the other 6 collections).
 * 2. Live open-source verified CDN (`fawazahmed0/hadith-api` via jsDelivr) cached
 *    permanently to `filesDir/hadith_cache/{bookId}/sec_{chapter}.json` for offline reading.
 *
 * Never invents Hadith text, numbers, attributions, or scholarly grades.
 */
object HadithLibraryRepository {

    private const val CDN_BASE = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions"
    private const val INDEX_ASSET = "hadith_books_index.json"
    private const val STARTER_ASSET = "hadith_offline_starter.json"
    private const val CACHE_DIR_NAME = "hadith_cache"
    private const val RECENT_FILE_NAME = "hadith_recent.json"

    private val allowedBookIds: Set<String> by lazy {
        IslamicLibraryCatalog.hadithBooks.map { it.id }.toSet()
    }

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS))
            .followRedirects(true)
            .followSslRedirects(false)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .callTimeout(35, TimeUnit.SECONDS)
            .build()
    }

    @Volatile
    private var cachedIndex: Map<String, List<HadithChapter>>? = null

    @Volatile
    private var cachedStarter: Map<String, StarterBucket>? = null

    private data class StarterBucket(
        val complete: Boolean,
        val section: Int,
        val hadiths: List<HadithItem>
    )

    data class ChapterFetchResult(
        val hadiths: List<HadithItem>,
        val isComplete: Boolean,
        val isFromOfflineCache: Boolean,
        val sourceNotice: String? = null
    )

    private fun cacheDir(context: Context): File =
        File(context.filesDir, CACHE_DIR_NAME).apply { mkdirs() }

    private fun chapterCacheFile(context: Context, bookId: String, sectionNumber: Int): File {
        if (bookId !in allowedBookIds || sectionNumber !in 1..200) {
            AppSecurityGuard.recordSecurityEvent(SecurityEventType.PATH_TRAVERSAL_BLOCKED)
            throw SecurityException("Invalid Hadith cache target.")
        }
        val baseDir = cacheDir(context).canonicalFile
        val bookDir = File(baseDir, bookId).apply { mkdirs() }.canonicalFile
        val target = File(bookDir, "sec_${sectionNumber}.json").canonicalFile
        val prefix = baseDir.path + File.separator
        if (!bookDir.path.startsWith(prefix) || !target.path.startsWith(prefix)) {
            AppSecurityGuard.recordSecurityEvent(SecurityEventType.PATH_TRAVERSAL_BLOCKED)
            throw SecurityException("Cache path escaped app storage directory.")
        }
        return target
    }

    suspend fun clearOfflineCache(context: Context): Boolean = withContext(Dispatchers.IO) {
        val deletedCache = runCatching { cacheDir(context).deleteRecursively() }.getOrDefault(false)
        val deletedRecent = runCatching {
            val f = recentFile(context)
            !f.exists() || f.delete()
        }.getOrDefault(false)
        cacheDir(context).mkdirs()
        deletedCache && deletedRecent
    }

    private fun recentFile(context: Context): File =
        File(context.filesDir, RECENT_FILE_NAME)

    fun bookById(bookId: String): HadithBook =
        IslamicLibraryCatalog.hadithBooks.firstOrNull { it.id == bookId }
            ?: IslamicLibraryCatalog.hadithBooks.first()

    /**
     * Loads the verified full chapter list across all 9 collections from bundled JSON assets.
     */
    suspend fun loadBooksIndex(context: Context): Map<String, List<HadithChapter>> =
        withContext(Dispatchers.IO) {
            cachedIndex?.let { return@withContext it }
            val result = mutableMapOf<String, List<HadithChapter>>()
            try {
                val raw = context.assets.open(INDEX_ASSET).bufferedReader(Charsets.UTF_8).use { it.readText() }
                val root = JSONObject(raw)
                IslamicLibraryCatalog.hadithBooks.forEach { book ->
                    val bookObj = root.optJSONObject(book.id) ?: return@forEach
                    val sectionsArr = bookObj.optJSONArray("sections") ?: return@forEach
                    val chapters = mutableListOf<HadithChapter>()
                    for (i in 0 until sectionsArr.length()) {
                        val s = sectionsArr.getJSONObject(i)
                        val num = s.optInt("number", i + 1)
                        val title = s.optString("title", "Chapter $num").trim()
                        val first = s.optInt("first", 0)
                        val last = s.optInt("last", 0)
                        val count = s.optInt("count", 0)
                        val range = when {
                            first > 0 && last > first -> "Hadith $first – $last"
                            first > 0 -> "Hadith $first"
                            else -> "Chapter $num"
                        }
                        val arabicFallback = book.chapters.firstOrNull { it.number == num }?.arabicTitle
                            ?: book.arabicTitle
                        chapters.add(
                            HadithChapter(
                                number = num,
                                title = title,
                                arabicTitle = arabicFallback,
                                rangeLabel = range,
                                hadithCount = count,
                                hadiths = emptyList(),
                                firstNumber = first,
                                lastNumber = last
                            )
                        )
                    }
                    result[book.id] = chapters
                }
            } catch (_: Exception) {
                IslamicLibraryCatalog.hadithBooks.forEach { book ->
                    result[book.id] = book.chapters
                }
            }
            cachedIndex = result
            result
        }

    private fun loadStarter(context: Context): Map<String, StarterBucket> {
        cachedStarter?.let { return it }
        val result = mutableMapOf<String, StarterBucket>()
        try {
            val raw = context.assets.open(STARTER_ASSET).bufferedReader(Charsets.UTF_8).use { it.readText() }
            val cols = JSONObject(raw).optJSONObject("collections") ?: return emptyMap()
            val keys = cols.keys()
            while (keys.hasNext()) {
                val bookId = keys.next()
                val bucketObj = cols.getJSONObject(bookId)
                val complete = bucketObj.optBoolean("complete", false)
                val section = bucketObj.optInt("section", 1)
                val list = parseHadithArray(bucketObj.optJSONArray("hadiths"), bookId)
                result[bookId] = StarterBucket(complete, section, list)
            }
        } catch (_: Exception) {
            return emptyMap()
        }
        cachedStarter = result
        return result
    }

    fun getDownloadedChaptersMap(context: Context): Map<String, Set<Int>> {
        val result = mutableMapOf<String, Set<Int>>()
        val starter = loadStarter(context)
        IslamicLibraryCatalog.hadithBooks.forEach { book ->
            val set = mutableSetOf<Int>()
            val bucket = starter[book.id]
            if (bucket != null && bucket.complete) {
                set.add(bucket.section)
            }
            val bookDir = File(cacheDir(context), book.id)
            if (bookDir.exists()) {
                bookDir.listFiles()?.forEach { file ->
                    val name = file.name
                    if (name.startsWith("sec_") && name.endsWith(".json") && file.length() > 16L) {
                        name.removePrefix("sec_").removeSuffix(".json").toIntOrNull()?.let { set.add(it) }
                    }
                }
            }
            if (set.isNotEmpty()) {
                result[book.id] = set
            }
        }
        return result
    }

    fun hasOfflineStarter(context: Context, bookId: String, chapterNumber: Int): Boolean {
        val bucket = loadStarter(context)[bookId] ?: return false
        return bucket.section == chapterNumber && bucket.hadiths.isNotEmpty()
    }

    /**
     * Loads a verified Hadith chapter:
     * 1. On-disk offline cache (complete chapter downloaded earlier)
     * 2. Bundled offline complete edition (40 Hadith Nawawi, 40 Hadith Dehlawi, Bukhari Ch.1)
     * 3. Live download from verified fawazahmed0/hadith-api CDN (Arabic + Urdu + English) and save locally
     * 4. Graceful offline starter fallback for Chapter 1 when no internet is available
     */
    suspend fun loadChapter(
        context: Context,
        bookId: String,
        chapterNumber: Int,
        forceDownload: Boolean = false
    ): ChapterFetchResult = withContext(Dispatchers.IO) {
        val book = bookById(bookId)
        val cacheFile = chapterCacheFile(context, book.id, chapterNumber)

        if (!forceDownload && cacheFile.exists() && cacheFile.length() > 16L) {
            val cached = runCatching {
                val arr = JSONArray(cacheFile.readText(Charsets.UTF_8))
                parseHadithArray(arr, book.id)
            }.getOrNull()
            if (!cached.isNullOrEmpty()) {
                return@withContext ChapterFetchResult(
                    hadiths = cached,
                    isComplete = true,
                    isFromOfflineCache = true,
                    sourceNotice = "Saved offline on this device"
                )
            }
        }

        val starterBucket = loadStarter(context)[book.id]
        if (!forceDownload && starterBucket != null && starterBucket.complete && starterBucket.section == chapterNumber) {
            return@withContext ChapterFetchResult(
                hadiths = starterBucket.hadiths,
                isComplete = true,
                isFromOfflineCache = true,
                sourceNotice = if (book.hasUrduEdition) "Verified offline chapter" else "Complete offline (Arabic & English edition)"
            )
        }

        // Try downloading verified complete chapter from jsDelivr CDN
        val fetched = runCatching { fetchAndMergeSection(book, chapterNumber) }.getOrNull()
        if (!fetched.isNullOrEmpty()) {
            runCatching {
                cacheFile.writeText(serializeHadiths(fetched).toString(), Charsets.UTF_8)
            }
            return@withContext ChapterFetchResult(
                hadiths = fetched,
                isComplete = true,
                isFromOfflineCache = false,
                sourceNotice = "Downloaded & saved offline"
            )
        }

        // Graceful verified offline starter fallback (never fake data!)
        if (starterBucket != null && starterBucket.section == chapterNumber && starterBucket.hadiths.isNotEmpty()) {
            return@withContext ChapterFetchResult(
                hadiths = starterBucket.hadiths,
                isComplete = starterBucket.complete,
                isFromOfflineCache = true,
                sourceNotice = "Offline starter (${starterBucket.hadiths.size} verified narrations). Connect to internet to download the complete chapter."
            )
        }

        ChapterFetchResult(
            hadiths = emptyList(),
            isComplete = false,
            isFromOfflineCache = false,
            sourceNotice = "Connect to the internet once to download Chapter $chapterNumber for offline reading."
        )
    }

    /**
     * Finds the chapter number that contains a given Hadith number in a collection.
     */
    fun findChapterForHadithNumber(
        chapters: List<HadithChapter>,
        hadithNumberQuery: String
    ): HadithChapter? {
        val target = hadithNumberQuery.trim().filter { it.isDigit() }.toIntOrNull() ?: return null
        return chapters.firstOrNull { ch ->
            ch.firstNumber > 0 && ch.lastNumber >= ch.firstNumber && target in ch.firstNumber..ch.lastNumber
        }
    }

    /**
     * Searches across all offline cached and bundled verified Hadiths by number,
     * Arabic text (diacritic-insensitive), Urdu text, or English text.
     */
    suspend fun searchOfflineHadiths(
        context: Context,
        query: String,
        bookIdFilter: String? = null
    ): List<HadithSearchHit> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.isEmpty()) return@withContext emptyList()
        val normQuery = normalizeArabic(clean.lowercase())
        val index = loadBooksIndex(context)
        val starter = loadStarter(context)
        val hits = mutableListOf<HadithSearchHit>()
        val seenKeys = mutableSetOf<String>()

        val booksToScan = if (bookIdFilter.isNullOrBlank()) {
            IslamicLibraryCatalog.hadithBooks
        } else {
            IslamicLibraryCatalog.hadithBooks.filter { it.id == bookIdFilter }
        }

        fun inspectHadith(book: HadithBook, hadith: HadithItem) {
            val key = "${book.id}_${hadith.number}"
            if (key in seenKeys) return
            val matches = hadith.number == clean ||
                hadith.number.startsWith(clean) ||
                hadith.englishText.lowercase().contains(clean.lowercase()) ||
                hadith.urduText.contains(clean) ||
                normalizeArabic(hadith.arabicText).contains(normQuery)
            if (matches) {
                seenKeys.add(key)
                val chapterTitle = index[book.id]
                    ?.firstOrNull { it.number == hadith.chapterNumber }
                    ?.title ?: "Chapter ${hadith.chapterNumber}"
                hits.add(HadithSearchHit(book, hadith.chapterNumber, chapterTitle, hadith))
            }
        }

        booksToScan.forEach { book ->
            // Scan downloaded cache files first
            val bookDir = File(cacheDir(context), book.id)
            if (bookDir.exists()) {
                bookDir.listFiles()?.sortedBy { it.name }?.forEach { file ->
                    if (file.name.startsWith("sec_") && file.name.endsWith(".json") && file.length() > 16L) {
                        val list = runCatching { parseHadithArray(JSONArray(file.readText(Charsets.UTF_8)), book.id) }
                            .getOrNull().orEmpty()
                        list.forEach { inspectHadith(book, it) }
                    }
                }
            }
            // Scan bundled verified starter Hadiths
            starter[book.id]?.hadiths?.forEach { inspectHadith(book, it) }
        }
        hits.take(60)
    }

    suspend fun loadRecentHadiths(context: Context): List<RecentHadithEntry> = withContext(Dispatchers.IO) {
        val file = recentFile(context)
        if (!file.exists() || file.length() < 4L) return@withContext emptyList()
        runCatching {
            val arr = JSONArray(file.readText(Charsets.UTF_8))
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        RecentHadithEntry(
                            bookmarkId = o.optString("bookmarkId"),
                            bookId = o.optString("bookId"),
                            bookTitle = o.optString("bookTitle"),
                            chapterNumber = o.optInt("chapterNumber", 1),
                            chapterTitle = o.optString("chapterTitle"),
                            number = o.optString("number"),
                            arabicPreview = o.optString("arabicPreview"),
                            urduPreview = o.optString("urduPreview"),
                            englishPreview = o.optString("englishPreview"),
                            readAt = o.optLong("readAt", 0L)
                        )
                    )
                }
            }.sortedByDescending { it.readAt }
        }.getOrDefault(emptyList())
    }

    suspend fun recordRecentHadith(
        context: Context,
        entry: RecentHadithEntry
    ): List<RecentHadithEntry> = withContext(Dispatchers.IO) {
        val existing = loadRecentHadiths(context).filterNot { it.bookmarkId == entry.bookmarkId }
        val updated = (listOf(entry) + existing).take(20)
        runCatching {
            val arr = JSONArray()
            updated.forEach { e ->
                arr.put(
                    JSONObject().apply {
                        put("bookmarkId", e.bookmarkId)
                        put("bookId", e.bookId)
                        put("bookTitle", e.bookTitle)
                        put("chapterNumber", e.chapterNumber)
                        put("chapterTitle", e.chapterTitle)
                        put("number", e.number)
                        put("arabicPreview", e.arabicPreview)
                        put("urduPreview", e.urduPreview)
                        put("englishPreview", e.englishPreview)
                        put("readAt", e.readAt)
                    }
                )
            }
            recentFile(context).writeText(arr.toString(), Charsets.UTF_8)
        }
        updated
    }

    private fun fetchAndMergeSection(book: HadithBook, sectionNumber: Int): List<HadithItem> {
        val isSingleEdition = book.id == "nawawi" || book.id == "dehlawi"
        val araUrl = if (isSingleEdition) "$CDN_BASE/ara-${book.apiSlug}.min.json"
        else "$CDN_BASE/ara-${book.apiSlug}/sections/$sectionNumber.min.json"
        val engUrl = if (isSingleEdition) "$CDN_BASE/eng-${book.apiSlug}.min.json"
        else "$CDN_BASE/eng-${book.apiSlug}/sections/$sectionNumber.min.json"
        val urdUrl = if (book.hasUrduEdition && !isSingleEdition) {
            "$CDN_BASE/urd-${book.apiSlug}/sections/$sectionNumber.min.json"
        } else null

        val araArr = fetchJson(araUrl).optJSONArray("hadiths") ?: JSONArray()
        val engArr = runCatching { fetchJson(engUrl).optJSONArray("hadiths") }.getOrNull() ?: JSONArray()
        val urdArr = if (urdUrl != null) {
            runCatching { fetchJson(urdUrl).optJSONArray("hadiths") }.getOrNull() ?: JSONArray()
        } else JSONArray()

        val engByNum = mutableMapOf<String, JSONObject>()
        for (i in 0 until engArr.length()) {
            val obj = engArr.getJSONObject(i)
            engByNum[obj.opt("hadithnumber")?.toString().orEmpty()] = obj
        }
        val urdByNum = mutableMapOf<String, JSONObject>()
        for (i in 0 until urdArr.length()) {
            val obj = urdArr.getJSONObject(i)
            urdByNum[obj.opt("hadithnumber")?.toString().orEmpty()] = obj
        }

        val items = mutableListOf<HadithItem>()
        for (i in 0 until araArr.length()) {
            val a = araArr.getJSONObject(i)
            val num = a.opt("hadithnumber")?.toString().orEmpty()
            if (num.isBlank()) continue
            val e = engByNum[num]
            val u = urdByNum[num]
            val arText = a.optString("text", "").trim()
            val enText = e?.optString("text", "")?.trim().orEmpty()
            val urText = u?.optString("text", "")?.trim().orEmpty()
            if (arText.isBlank() && enText.isBlank()) continue

            val grades = parseGrades(e?.optJSONArray("grades") ?: a.optJSONArray("grades"))
            val refObj = e?.optJSONObject("reference") ?: a.optJSONObject("reference")
            val refLabel = if (refObj != null) {
                "Book ${refObj.optInt("book", sectionNumber)}, Hadith ${refObj.opt("hadith") ?: num}"
            } else {
                "${book.title} #$num"
            }

            items.add(
                HadithItem(
                    number = num,
                    bookId = book.id,
                    narrator = "",
                    arabicText = arText,
                    englishText = enText,
                    grade = primaryGradeLabel(book.id, grades),
                    chapterNumber = sectionNumber,
                    urduText = urText,
                    reference = refLabel,
                    grades = grades
                )
            )
        }
        return items
    }

    private fun fetchJson(url: String): JSONObject {
        if (!AppSecurityGuard.isTrustedHttpsUrl(url, AppSecurityGuard.TRUSTED_HADITH_HOSTS)) {
            AppSecurityGuard.recordSecurityEvent(SecurityEventType.UNTRUSTED_URL_BLOCKED)
            throw SecurityException("Blocked untrusted Hadith archive URL.")
        }
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "NoorUlHadayah-Android/1.0")
            .build()
        httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw IOException("HTTP ${resp.code}")
            val bodyObj = resp.body ?: throw IOException("Empty response body")
            val contentLength = bodyObj.contentLength()
            if (contentLength > AppSecurityGuard.MAX_CACHE_RESPONSE_BYTES) {
                AppSecurityGuard.recordSecurityEvent(SecurityEventType.INVALID_INPUT_BLOCKED)
                throw IOException("Hadith chapter response exceeded maximum allowed size.")
            }
            val bytes = bodyObj.byteStream().use { stream ->
                val buffer = ByteArray(8192)
                val out = java.io.ByteArrayOutputStream()
                var total = 0L
                while (true) {
                    val read = stream.read(buffer)
                    if (read == -1) break
                    total += read
                    if (total > AppSecurityGuard.MAX_CACHE_RESPONSE_BYTES) {
                        AppSecurityGuard.recordSecurityEvent(SecurityEventType.INVALID_INPUT_BLOCKED)
                        throw IOException("Hadith chapter response exceeded maximum allowed size.")
                    }
                    out.write(buffer, 0, read)
                }
                out.toByteArray()
            }
            return JSONObject(String(bytes, Charsets.UTF_8))
        }
    }

    private fun parseGrades(arr: JSONArray?): List<HadithGrade> {
        if (arr == null) return emptyList()
        val list = mutableListOf<HadithGrade>()
        for (i in 0 until arr.length()) {
            val g = arr.optJSONObject(i) ?: continue
            val scholar = g.optString("scholar", g.optString("name", "")).trim()
            val grade = g.optString("grade", "").trim()
            if (grade.isNotBlank()) {
                list.add(HadithGrade(scholar = scholar, grade = grade))
            }
        }
        return list
    }

    private fun primaryGradeLabel(bookId: String, grades: List<HadithGrade>): String {
        if (grades.isNotEmpty()) return grades.first().grade
        return when (bookId) {
            "bukhari", "muslim" -> "Sahih"
            else -> "Not graded"
        }
    }

    private fun parseHadithArray(arr: JSONArray?, bookId: String): List<HadithItem> {
        if (arr == null) return emptyList()
        val list = mutableListOf<HadithItem>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val num = o.optString("number", "")
            val grades = parseGrades(o.optJSONArray("grades"))
            list.add(
                HadithItem(
                    number = num,
                    bookId = o.optString("bookId", bookId),
                    narrator = o.optString("narrator", ""),
                    arabicText = o.optString("arabicText", ""),
                    englishText = o.optString("englishText", ""),
                    grade = primaryGradeLabel(bookId, grades),
                    chapterNumber = o.optInt("chapterNumber", 1),
                    urduText = o.optString("urduText", ""),
                    reference = o.optString("reference", ""),
                    grades = grades
                )
            )
        }
        return list
    }

    private fun serializeHadiths(list: List<HadithItem>): JSONArray {
        val arr = JSONArray()
        list.forEach { h ->
            val gradesArr = JSONArray()
            h.grades.forEach { g ->
                gradesArr.put(
                    JSONObject().apply {
                        put("scholar", g.scholar)
                        put("grade", g.grade)
                    }
                )
            }
            arr.put(
                JSONObject().apply {
                    put("number", h.number)
                    put("bookId", h.bookId)
                    put("chapterNumber", h.chapterNumber)
                    put("arabicText", h.arabicText)
                    put("urduText", h.urduText)
                    put("englishText", h.englishText)
                    put("reference", h.reference)
                    put("grades", gradesArr)
                }
            )
        }
        return arr
    }

    /**
     * Strips Arabic harakat/tashkeel marks so Arabic keyword search works effortlessly
     * whether the user types with or without vowel diacritics.
     */
    fun normalizeArabic(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when {
                ch in '\u064B'..'\u065F' || ch == '\u0670' || ch == '\u0640' -> continue
                ch == 'أ' || ch == 'إ' || ch == 'آ' || ch == 'ٱ' -> sb.append('ا')
                ch == 'ى' -> sb.append('ي')
                ch == 'ة' -> sb.append('ه')
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }
}
