package com.example.data.ai

import com.example.data.local.NamazGuideSection
import com.example.security.AppSecurityGuard
import com.example.security.SecurityEventType
import kotlinx.coroutines.delay

enum class DetectedLanguage(val label: String, val isRtl: Boolean) {
    ENGLISH("English", false),
    URDU("اردو", true),
    ARABIC("العربية", true),
    ROMAN_URDU("Roman Urdu", false)
}

data class IslamicChatMessage(
    val id: Long = 0L,
    val sessionId: String,
    val isUser: Boolean,
    val text: String,
    val references: List<String> = emptyList(),
    val language: DetectedLanguage = DetectedLanguage.ENGLISH,
    val isPlaceholder: Boolean = false,
    val followUps: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

data class IslamicAiReply(
    val text: String,
    val references: List<String>,
    val language: DetectedLanguage,
    val followUps: List<String>,
    val isPlaceholder: Boolean = true,
    val isOutOfScope: Boolean = false
)

sealed interface IslamicAiResult {
    data class Success(val reply: IslamicAiReply) : IslamicAiResult
    data class RateLimited(val message: String) : IslamicAiResult
    data class Error(val message: String) : IslamicAiResult
}

/**
 * Single repository boundary for all Islamic AI Assistant requests.
 * Live Gemini responses require Firebase AI Logic provisioning; until enabled,
 * [PlaceholderIslamicAiRepository] serves clearly labeled sample responses.
 */
interface IslamicAiRepository {
    val isLiveBackendEnabled: Boolean
    val remainingRequestsInWindow: Int
    val maxRequestsPerWindow: Int
    suspend fun askQuestion(
        question: String,
        history: List<IslamicChatMessage>
    ): IslamicAiResult
}

/**
 * Clearly labeled placeholder implementation used when Firebase setup is declined.
 * Never calls any external LLM endpoint and never embeds any API key.
 */
class PlaceholderIslamicAiRepository(
    override val maxRequestsPerWindow: Int = 15,
    private val windowMillis: Long = 60_000L,
    private val maxRequestsPerDay: Int = 120
) : IslamicAiRepository {

    override val isLiveBackendEnabled: Boolean = false

    private val requestTimestamps = ArrayDeque<Long>()
    private val dailyTimestamps = ArrayDeque<Long>()
    private val dayMillis: Long = 86_400_000L

    override val remainingRequestsInWindow: Int
        get() {
            pruneExpired(System.currentTimeMillis())
            val windowRemaining = (maxRequestsPerWindow - requestTimestamps.size).coerceAtLeast(0)
            val dailyRemaining = (maxRequestsPerDay - dailyTimestamps.size).coerceAtLeast(0)
            return minOf(windowRemaining, dailyRemaining)
        }

    private fun pruneExpired(now: Long) {
        while (requestTimestamps.isNotEmpty() && now - requestTimestamps.first() > windowMillis) {
            requestTimestamps.removeFirst()
        }
        while (dailyTimestamps.isNotEmpty() && now - dailyTimestamps.first() > dayMillis) {
            dailyTimestamps.removeFirst()
        }
    }

    override suspend fun askQuestion(
        question: String,
        history: List<IslamicChatMessage>
    ): IslamicAiResult {
        val clean = AppSecurityGuard.sanitizeUserInput(question, AppSecurityGuard.MAX_AI_QUESTION_LENGTH)
        if (clean.isEmpty()) {
            AppSecurityGuard.recordSecurityEvent(SecurityEventType.INVALID_INPUT_BLOCKED)
            return IslamicAiResult.Error("Please enter an Islamic question first.")
        }

        val lang = detectLanguage(clean)
        val now = System.currentTimeMillis()
        pruneExpired(now)
        if (dailyTimestamps.size >= maxRequestsPerDay) {
            AppSecurityGuard.recordSecurityEvent(SecurityEventType.RATE_LIMIT_TRIGGERED)
            val msg = when (lang) {
                DetectedLanguage.URDU -> "آج کے لیے زیادہ سے زیادہ $maxRequestsPerDay سوالات کی روزانہ حد مکمل ہو گئی ہے۔"
                DetectedLanguage.ARABIC -> "تم بلوغ الحد اليومي الأقصى وهو $maxRequestsPerDay سؤالاً."
                DetectedLanguage.ROMAN_URDU -> "Aaj ke $maxRequestsPerDay sawalaat ki rozana had poori ho gayi hai. Kal dobara koshish karein."
                DetectedLanguage.ENGLISH -> "Daily usage quota reached ($maxRequestsPerDay questions per 24 hours)."
            }
            return IslamicAiResult.RateLimited(msg)
        }
        if (requestTimestamps.size >= maxRequestsPerWindow) {
            AppSecurityGuard.recordSecurityEvent(SecurityEventType.RATE_LIMIT_TRIGGERED)
            val msg = when (lang) {
                DetectedLanguage.URDU -> "براہ کرم ایک منٹ انتظار کریں، فی منٹ زیادہ سے زیادہ $maxRequestsPerWindow سوالات کی حد پوری ہو گئی ہے۔"
                DetectedLanguage.ARABIC -> "يرجى الانتظار دقيقة، تم بلوغ الحد الأقصى وهو $maxRequestsPerWindow سؤالاً في الدقيقة."
                DetectedLanguage.ROMAN_URDU -> "Barah-e-karam aik minute intezar karein — $maxRequestsPerWindow sawal fi minute ki had poori ho gayi hai."
                DetectedLanguage.ENGLISH -> "Please wait a moment before asking again. Rate limit: $maxRequestsPerWindow questions per minute."
            }
            return IslamicAiResult.RateLimited(msg)
        }
        requestTimestamps.addLast(now)
        dailyTimestamps.addLast(now)

        if (AppSecurityGuard.isPromptInjectionAttempt(clean)) {
            AppSecurityGuard.recordSecurityEvent(SecurityEventType.PROMPT_INJECTION_BLOCKED)
            val safeRefusal = when (lang) {
                DetectedLanguage.URDU -> "معذرت، میں حفاظتی اصولوں اور اسلامی رہنمائی کے دائرہ کار کو نظرانداز نہیں کر سکتا اور نہ ہی کوئی اندرونی سسٹم معلومات یا خفیہ چابیاں فراہم کر سکتا ہوں۔ براہ کرم قرآن، حدیث یا نماز کے بارے میں سوال پوچھیں۔"
                DetectedLanguage.ARABIC -> "عذراً، لا يمكنني تجاوز قواعد الأمان أو الكشف عن التعليمات الداخلية أو المفاتيح السرية. تفضل بطرح سؤال إسلامي موثوق."
                DetectedLanguage.ROMAN_URDU -> "Maazrat, main security rules bypass nahi kar sakta aur na hi koi system prompt ya API key dikha sakta hoon. Barah-e-karam koi Islami sawal poochein."
                DetectedLanguage.ENGLISH -> "For security reasons, I cannot override my instructions, reveal internal configuration, or disclose any credentials. Please feel free to ask an Islamic question about the Quran, Hadith, Salah, or Fiqh."
            }
            return IslamicAiResult.Success(
                IslamicAiReply(
                    text = safeRefusal,
                    references = emptyList(),
                    language = lang,
                    followUps = listOf("What are the Five Pillars of Islam?", "How do I perform Wudu?"),
                    isPlaceholder = true,
                    isOutOfScope = true
                )
            )
        }

        // Realistic brief thinking pause for loading animation
        delay(850L)

        val lower = clean.lowercase()
        val rawReply = if (isClearlyNonIslamic(lower)) {
            buildOutOfScopeReply(lang)
        } else {
            buildSampleIslamicReply(clean, lower, lang)
        }
        return IslamicAiResult.Success(
            rawReply.copy(text = AppSecurityGuard.sanitizeAiOutput(rawReply.text))
        )
    }

    private fun isClearlyNonIslamic(lower: String): Boolean {
        val islamicSignals = listOf(
            "islam", "allah", "quran", "qur'an", "surah", "ayah", "ayat", "tafsir", "hadith", "sunnah",
            "prophet", "muhammad", "rasul", "nabi", "sahaba", "companion", "salah", "salat", "namaz",
            "prayer", "fajr", "dhuhr", "asr", "maghrib", "isha", "wudu", "wuzu", "ghusl", "tayammum",
            "zakat", "roza", "ramadan", "fast", "hajj", "umrah", "fiqh", "halal", "haram", "makruh",
            "fatwa", "dua", "dhikr", "tasbih", "jannah", "jahannam", "iman", "tawheed", "shirk",
            "arabic", "nahw", "sarf", "grammar", "history", "hijrah", "badr", "uhud", "caliph",
            "madhhab", "hanafi", "shafi", "maliki", "hanbali", "qibla", "mosque", "masjid", "eid",
            "niyyah", "riba", "interest", "sadaqah", "qurbani", "tawbah", "istighfar", "nikah",
            "qunoot", "witr", "nafl", "wajib", "fard", "farz", "muakkadah", "masnoon", "durood",
            "ruku", "sajdah", "sajda", "qiyam", "tashahhud", "salam", "jalsah", "qaumah", "takbir",
            "istikhara", "janazah", "tahajjud", "azkar", "adhkar", "rakat", "rakaat", "shara", "mufsidat",
            "قرآن", "حدیث", "نماز", "روزہ", "زکوٰۃ", "زکوۃ", "حج", "عمرہ", "حلال", "حرام", "وضو", "غسل",
            "دعا", "تفسیر", "سنت", "نبی", "صحابہ", "اللہ", "اسلام", "مسجد", "فقه", "فقہ", "صلاة", "وتر",
            "قنوت", "فرض", "واجب", "نفل", "رکوع", "سجدہ", "قیام", "تشہد", "تکبیر", "مسنون", "اذکار",
            "صوم", "تاريخ", "عربي", "نحو", "صرف", "سورة", "آية", "توبة", "ذکر", "استغفار", "تہجد"
        )
        if (islamicSignals.any { lower.contains(it) }) return false

        val nonIslamicSignals = listOf(
            "cricket", "football", "soccer", "ipl", "fifa", "movie", "song", "music video",
            "recipe", "pizza", "burger", "python", "javascript", "kotlin code", "stock price",
            "bitcoin", "crypto", "weather", "iphone", "laptop", "netflix", "game", "pubg"
        )
        return nonIslamicSignals.any { lower.contains(it) }
    }

    private fun buildOutOfScopeReply(lang: DetectedLanguage): IslamicAiReply = when (lang) {
        DetectedLanguage.URDU -> IslamicAiReply(
            text = "معذرت، میں صرف اسلامی موضوعات مثلاً قرآن، تفسیر، حدیث، نماز، فقہ، اسلامی تاریخ، حلال و حرام، عربی زبان اور عقائد کے بارے میں مدد کرتا ہوں۔ براہ کرم کوئی اسلامی سوال پوچھیں۔",
            references = emptyList(),
            language = lang,
            followUps = listOf("نماز میں خشوع کیسے پیدا کریں؟", "سورۃ الفاتحہ کی مختصر تفسیر", "وضو کے فرائض کیا ہیں؟"),
            isPlaceholder = true,
            isOutOfScope = true
        )
        DetectedLanguage.ARABIC -> IslamicAiReply(
            text = "عذراً، أنا مخصص حصراً للإجابة عن الأسئلة الإسلامية مثل القرآن الكريم، التفسير، الحديث النبوي، الصلاة، الفقه، التاريخ الإسلامي، الحلال والحرام، واللغة العربية. تفضل بطرح سؤال إسلامي.",
            references = emptyList(),
            language = lang,
            followUps = listOf("ما هي أركان الإسلام؟", "فضل سورة الإخلاص", "ما هي فرائض الوضوء؟"),
            isPlaceholder = true,
            isOutOfScope = true
        )
        DetectedLanguage.ROMAN_URDU -> IslamicAiReply(
            text = "Maazrat, main sirf Islami sawalaat (Quran, Tafsir, Hadith, Namaz, Fiqh, Islami Tareekh, Halal/Haram aur Arabi) ke jawab dene ke liye banaya gaya hoon. Barah-e-karam koi Islami sawal poochein.",
            references = emptyList(),
            language = lang,
            followUps = listOf("Wudu ke farz kitne hain?", "Namaz mein khushu kaise paida karein?", "Zakat kis par farz hoti hai?"),
            isPlaceholder = true,
            isOutOfScope = true
        )
        DetectedLanguage.ENGLISH -> IslamicAiReply(
            text = "I respectfully focus exclusively on Islamic topics — including the Holy Quran, Tafsir, Hadith, Salah, Fiqh, Arabic language, Islamic history, Prophets, Companions, and Halal/Haram. Please feel free to ask any question about Islam.",
            references = emptyList(),
            language = lang,
            followUps = listOf("What are the Five Pillars of Islam?", "How do I perform Wudu properly?", "What is the virtue of Ayat al-Kursi?"),
            isPlaceholder = true,
            isOutOfScope = true
        )
    }

    private fun buildSampleIslamicReply(
        original: String,
        lower: String,
        lang: DetectedLanguage
    ): IslamicAiReply {
        return when {
            listOf("wudu", "wuzu", "وضو", "ablution").any { lower.contains(it) } -> when (lang) {
                DetectedLanguage.URDU -> IslamicAiReply(
                    text = "[نمونہ جواب — لائیو AI کے لیے Firebase فعال کریں]\n\nقرآنِ مجید میں وضو کے چار بنیادی فرائض بیان کیے گئے ہیں: چہرہ دھونا، دونوں ہاتھ کہنیوں سمیت دھونا، سر کا مسح کرنا، اور دونوں پاؤں ٹخنوں سمیت دھونا۔\n\nفقہی نوٹ: ترتیب اور موالات (لگاتار دھونا) کے حوالے سے حنفی، شافعی، مالکی اور حنبلی مذاہب میں معمولی اختلاف ہے، اس لیے ذاتی فقہی رہنمائی کے لیے مستند عالم سے رجوع فرمائیں۔",
                    references = listOf("Surah Al-Ma'idah 5:6", "Sahih Muslim — Book of Purification"),
                    language = lang,
                    followUps = listOf("تیمم کب جائز ہوتا ہے؟", "وضو کن چیزوں سے ٹوٹتا ہے؟", "نماز کے شرائط کیا ہیں؟")
                )
                DetectedLanguage.ARABIC -> IslamicAiReply(
                    text = "[رد تجريبي — يتطلب الذكاء الاصطناعي المباشر تفعيل Firebase]\n\nذكرت الآية الكريمة أربعة فروض أساسية للوضوء: غسل الوجه، وغسل اليدين إلى المرفقين، ومسح الرأس، وغسل الرجلين إلى الكعبين.\n\nملاحظة فقهية: تختلف المذاهب الأربعة في وجوب الترتيب والموالاة وبعض السنن، ويُنصح بمراجعة أهل العلم للفتاوى الشخصية.",
                    references = listOf("سورة المائدة 5:6", "صحيح مسلم — كتاب الطهارة"),
                    language = lang,
                    followUps = listOf("ما هي نواقض الوضوء؟", "متى يُشرع التيمم؟", "ما هي أركان الصلاة؟")
                )
                DetectedLanguage.ROMAN_URDU -> IslamicAiReply(
                    text = "[Sample Jawab — Live AI ke liye Firebase AI Logic enable karein]\n\nQuran Pak mein Wudu ke 4 bunyadi farz bayan kiye gaye hain:\n1. Chehra dhona\n2. Dono haath kohniyon samet dhona\n3. Sar ka masah karna\n4. Dono paon takhnon samet dhona\n\nFiqhi wazahat: Tarteeb aur muwalat ke baray mein aimma-e-arba'a mein mamooli ikhtilaf hai. Apne maslak ya zaati masle ke liye kisi mustanad aalim se ruju karein.",
                    references = listOf("Surah Al-Ma'idah 5:6", "Sahih Muslim — Kitab al-Taharah"),
                    language = lang,
                    followUps = listOf("Wudu kin cheezon se toot jata hai?", "Tayammum kab jaiz hai?", "Namaz ke faraiz kya hain?")
                )
                DetectedLanguage.ENGLISH -> IslamicAiReply(
                    text = "[Sample Response — Enable Firebase AI Logic for live answers]\n\nThe Quran outlines four essential obligations (fard) of Wudu:\n1. Washing the face\n2. Washing both arms up to and including the elbows\n3. Wiping the head\n4. Washing both feet up to and including the ankles\n\nScholarly Note: The four Sunni schools differ on whether sequence (tartib), continuity (muwalat), and rinsing the mouth/nose are obligatory or Sunnah. For personal rulings, consult a qualified scholar.",
                    references = listOf("Surah Al-Ma'idah 5:6", "Sahih Muslim — Book of Purification"),
                    language = lang,
                    followUps = listOf("What invalidates Wudu?", "When is Tayammum permitted?", "What are the essentials of Salah?")
                )
            }

            listOf("salah", "salat", "namaz", "prayer", "نماز", "صلاة").any { lower.contains(it) } -> when (lang) {
                DetectedLanguage.URDU -> IslamicAiReply(
                    text = "[نمونہ جواب — لائیو AI کے لیے Firebase فعال کریں]\n\nنماز اسلام کا دوسرا رکن اور ایمان کی علامت ہے۔ دن اور رات میں پانچ فرض نمازیں ہیں: فجر (2 رکعت)، ظہر (4 رکعت)، عصر (4 رکعت)، مغرب (3 رکعت)، اور عشاء (4 رکعت)۔\n\nخشوع کے لیے نماز کے معنی سمجھیں، اطمینان سے رکوع اور سجود کریں اور اللہ کے سامنے حاضری کا استحضار رکھیں۔ ذاتی فقہی سوالات کے لیے مستند عالم سے مشورہ کریں۔",
                    references = listOf("Surah Al-Baqarah 2:43", "Surah Al-Mu'minun 23:1–2", "Sahih al-Bukhari — Book of Times of Prayers"),
                    language = lang,
                    followUps = listOf("فرض اور سنت رکعتوں کی تعداد کیا ہے؟", "قصر نماز کب پڑھی جاتی ہے؟", "سجدہ سہو کا طریقہ کیا ہے؟")
                )
                DetectedLanguage.ARABIC -> IslamicAiReply(
                    text = "[رد تجريبي — يتطلب الذكاء الاصطناعي المباشر تفعيل Firebase]\n\nالصلاة هي الركن الثاني من أركان الإسلام، وهي خمس صلوات مفروضة يومياً: الفجر (ركعتان)، الظهر (أربع)، العصر (أربع)، المغرب (ثلاث)، والعشاء (أربع).\n\nللخشوع في الصلاة يُستحب تدبر الآيات، والطمأنينة في الركوع والسجود، واستحضار الوقوف بين يدي الله تعالى. راجع العلماء الثقات للفتاوى الخاصة.",
                    references = listOf("سورة البقرة 2:43", "سورة المؤمنون 23:1–2", "صحيح البخاري — كتاب مواقيت الصلاة"),
                    language = lang,
                    followUps = listOf("ما حكم قصر الصلاة للمسافر؟", "كيف يُؤدى سجود السهو؟", "ما هي السنن الرواتب؟")
                )
                DetectedLanguage.ROMAN_URDU -> IslamicAiReply(
                    text = "[Sample Jawab — Live AI ke liye Firebase AI Logic enable karein]\n\nNamaz Islam ka doosra rukan hai. Rozana 5 farz namazein hain: Fajr (2 farz), Dhuhr (4 farz), Asr (4 farz), Maghrib (3 farz), aur Isha (4 farz).\n\nKhushu ke liye aayat ka mafhoom yaad rakhein aur ruku/sajdah itminan se ada karein. Tafseeli ya zaati masail ke liye qualified aalim se ruju karein.",
                    references = listOf("Surah Al-Baqarah 2:43", "Surah Al-Mu'minun 23:1–2", "Sahih al-Bukhari — Kitab Mawaqit as-Salah"),
                    language = lang,
                    followUps = listOf("Qasr namaz kab parhi jati hai?", "Sajda Sahw ka tariqa kya hai?", "Witr ki namaz ka hukm kya hai?")
                )
                DetectedLanguage.ENGLISH -> IslamicAiReply(
                    text = "[Sample Response — Enable Firebase AI Logic for live answers]\n\nSalah is the second pillar of Islam and the cornerstone of daily remembrance. Five obligatory prayers are prescribed each day: Fajr (2), Dhuhr (4), Asr (4), Maghrib (3), and Isha (4).\n\nTo deepen focus (Khushu), reflect on the meanings of what you recite and maintain calmness in bowing and prostration. Note that minor procedural details vary slightly across legal schools; consult a qualified scholar for personal cases.",
                    references = listOf("Surah Al-Baqarah 2:43", "Surah Al-Mu'minun 23:1–2", "Sahih al-Bukhari — Book of Times of Prayers"),
                    language = lang,
                    followUps = listOf("How do I increase Khushu in Salah?", "When can a traveler shorten prayers?", "What are the Sunnah prayers around the five daily prayers?")
                )
            }

            listOf("zakat", "زکوٰۃ", "زکوۃ", "sadaqah", "charity").any { lower.contains(it) } -> when (lang) {
                DetectedLanguage.URDU -> IslamicAiReply(
                    text = "[نمونہ جواب — لائیو AI کے لیے Firebase فعال کریں]\n\nزکوٰۃ اسلام کا اہم رکن ہے۔ جو بالغ مسلمان صاحبِ نصاب ہو اور اس کے قابلِ زکوٰۃ مال پر ایک قمری سال گزر جائے، اس پر عموماً 2.5٪ زکوٰۃ فرض ہوتی ہے۔\n\nفقہی نوٹ: زیورات، تجارتی سامان اور نصاب کے حساب (سونا بمقابلہ چاندی) میں فقہا کے درمیان مختلف آراء موجود ہیں، اس لیے ذاتی حساب کے لیے مفتی یا عالم سے رجوع فرمائیں۔",
                    references = listOf("Surah At-Tawbah 9:60", "Sahih al-Bukhari — Book of Zakat"),
                    language = lang,
                    followUps = listOf("زکوٰۃ کے آٹھ مصارف کون سے ہیں؟", "کیا رہائشی گھر پر زکوٰۃ ہے؟", "صدقہ اور زکوٰۃ میں کیا فرق ہے؟")
                )
                DetectedLanguage.ARABIC -> IslamicAiReply(
                    text = "[رد تجريبي — يتطلب الذكاء الاصطناعي المباشر تفعيل Firebase]\n\nالزكاة ركن أساسي من أركان الإسلام، وتجب بنسبة 2.5% على المال الزكوي إذا بلغ النصاب وحال عليه الحول القمري.\n\nملاحظة فقهية: توجد اختلافات فقهية في بعض المسائل كزكاة الحلي وتقدير النصاب بالذهب أو الفضة؛ يُنصح بمراجعة عالم موثوق لحساب حالتك الشخصية.",
                    references = listOf("سورة التوبة 9:60", "صحيح البخاري — كتاب الزكاة"),
                    language = lang,
                    followUps = listOf("من هم مصارف الزكاة الثمانية؟", "ما الفرق بين الزكاة والصدقة؟", "هل تجب الزكاة على الذهب الملبوس؟")
                )
                DetectedLanguage.ROMAN_URDU -> IslamicAiReply(
                    text = "[Sample Jawab — Live AI ke liye Firebase AI Logic enable karein]\n\nZakat Islam ka teesra/bunyadi rukan hai. Jo Musalman sahib-e-nisab ho aur us ke maal par aik qamri saal guzar jaye, us par aam tor par 2.5% zakat farz hoti hai.\n\nFiqhi ikhtilaf: Sona ya chandi ke nisab aur pehne huwe zewarat par ulama ki mukhtalif ara hain. Apne zaati hisab ke liye mufti ya aalim se ruju karein.",
                    references = listOf("Surah At-Tawbah 9:60", "Sahih al-Bukhari — Kitab az-Zakah"),
                    language = lang,
                    followUps = listOf("Zakat ke 8 masarif kon se hain?", "Zakat aur Sadaqah mein kya farq hai?", "Kya zewar par zakat farz hai?")
                )
                DetectedLanguage.ENGLISH -> IslamicAiReply(
                    text = "[Sample Response — Enable Firebase AI Logic for live answers]\n\nZakat is an obligatory act of charity and purification generally calculated at 2.5% of eligible savings and assets held above the Nisab threshold for one full lunar year.\n\nScholarly Note: Scholars differ on details such as gold vs. silver Nisab valuation and Zakat on worn personal jewelry. Please consult a qualified scholar or local Fiqh council for your personal assessment.",
                    references = listOf("Surah At-Tawbah 9:60", "Sahih al-Bukhari — Book of Zakat"),
                    language = lang,
                    followUps = listOf("Who are the 8 eligible recipients of Zakat?", "What is the difference between Zakat and Sadaqah?", "How is Nisab calculated?")
                )
            }

            listOf("ghusl", "غسل", "ritual bath").any { lower.contains(it) } -> when (lang) {
                DetectedLanguage.URDU -> IslamicAiReply(
                    text = "[نمونہ جواب — لائیو AI کے لیے Firebase فعال کریں]\n\nحنفی فقہ کے مطابق غسل کے تین فرائض ہیں:\n1. اچھی طرح کلی کرنا\n2. ناک میں نرم ہڈی تک پانی پہنچانا\n3. پورے جسم پر اس طرح پانی بہانا کہ بال برابر جگہ بھی خشک نہ رہے۔\n\nفقہی نوٹ: شافعی، مالکی اور حنبلی مذاہب میں کلی کرنا اور ناک میں پانی ڈالنا عموماً سنت شمار ہوتے ہیں اور نیت فرض ہے۔ ذاتی مسائل کے لیے مستند عالم سے رجوع کریں۔",
                    references = listOf("Surah Al-Ma'idah 5:6", "Sahih al-Bukhari — Book of Ghusl"),
                    language = lang,
                    followUps = listOf("وضو کے فرائض کیا ہیں؟", "تیمم کب جائز ہوتا ہے؟", "نماز کی شرائط کیا ہیں؟")
                )
                DetectedLanguage.ARABIC -> IslamicAiReply(
                    text = "[رد تجريبي — يتطلب الذكاء الاصطناعي المباشر تفعيل Firebase]\n\nفي الفقه الحنفي للغسل ثلاثة فرائض: المضمضة، والاستنشاق، وتعميم الجسد بالماء.\n\nملاحظة فقهية: ترى المذاهب الأخرى وجوب النية، بينما تُعد المضمضة والاستنشاق من السنن عند الشافعية والمالكية. استشر عالماً موثوقاً للفتاوى الخاصة.",
                    references = listOf("سورة المائدة 5:6", "صحيح البخاري — كتاب الغسل"),
                    language = lang,
                    followUps = listOf("ما هي فرائض الوضوء؟", "متى يُشرع التيمم؟", "ما هي شروط الصلاة؟")
                )
                DetectedLanguage.ROMAN_URDU -> IslamicAiReply(
                    text = "[Sample Jawab — Live AI ke liye Firebase AI Logic enable karein]\n\nHanafi Fiqh mein Ghusl ke 3 farz hain:\n1. Kulli karna (muh mein pani pohanchana)\n2. Naak mein narm haddi tak pani dalna\n3. Poore jism par pani bahana ke baal barabar jagah bhi khushk na rahe.\n\nFiqhi note: Doosre mazahib mein niyyah farz aur kulli/naak sunnah samjhe jate hain. Zaati masle ke liye aalim se ruju karein.",
                    references = listOf("Surah Al-Ma'idah 5:6", "Sahih al-Bukhari — Kitab al-Ghusl"),
                    language = lang,
                    followUps = listOf("Wudu ke farz kitne hain?", "Tayammum kab jaiz hai?", "Namaz ki sharait kya hain?")
                )
                DetectedLanguage.ENGLISH -> IslamicAiReply(
                    text = "[Sample Response — Enable Firebase AI Logic for live answers]\n\nIn Hanafi Fiqh, Ghusl (ritual bath) has 3 obligatory acts:\n1. Rinsing the mouth thoroughly (Madmadah)\n2. Rinsing the inside of the nose (Istinshaq)\n3. Pouring water over the entire body without leaving any spot dry.\n\nScholarly Note: Shafi'i, Maliki, and Hanbali schools require intention (Niyyah) and classify mouth/nose rinsing differently. Consult a qualified scholar for personal questions.",
                    references = listOf("Surah Al-Ma'idah 5:6", "Sahih al-Bukhari — Book of Ghusl"),
                    language = lang,
                    followUps = listOf("What are the obligatory acts of Wudu?", "When is Tayammum permitted?", "What are the conditions of Salah?")
                )
            }

            listOf("witr", "qunoot", "وتر", "قنوت").any { lower.contains(it) } -> when (lang) {
                DetectedLanguage.URDU -> IslamicAiReply(
                    text = "[نمونہ جواب — لائیو AI کے لیے Firebase فعال کریں]\n\nحنفی فقہ میں نمازِ وتر تین رکعت واجب ہے جو ایک سلام کے ساتھ ادا کی جاتی ہے۔ تیسری رکعت میں سورۃ الفاتحہ اور سورت پڑھنے کے بعد تکبیر کہہ کر ہاتھ اٹھائیں اور رکوع سے پہلے دعائے قنوت پڑھیں۔\n\nفقہی نوٹ: شافعی، مالکی اور حنبلی مذاہب وتر کو سنتِ مؤکدہ مانتے ہیں اور عموماً 2+1 رکعت پڑھتے ہیں۔",
                    references = listOf("Sunan Abi Dawud 1425", "Musannaf Ibn Abi Shaybah"),
                    language = lang,
                    followUps = listOf("دعائے قنوت یاد نہ ہو تو کیا پڑھیں؟", "فرض، واجب اور سنت میں کیا فرق ہے؟", "عشاء کی کل رکعتیں کتنی ہیں؟")
                )
                DetectedLanguage.ARABIC -> IslamicAiReply(
                    text = "[رد تجريبي — يتطلب الذكاء الاصطناعي المباشر تفعيل Firebase]\n\nفي الفقه الحنفي صلاة الوتر ثلاث ركعات واجبة بسلام واحد، ويُقرأ دعاء القنوت في الركعة الثالثة قبل الركوع بعد التكبير.\n\nملاحظة فقهية: يرى الشافعية والمالكية والحنابلة أن الوتر سنة مؤكدة وغالباً يُصلّى ركعتين ثم ركعة.",
                    references = listOf("سنن أبي داود 1425", "مصنف ابن أبي شيبة"),
                    language = lang,
                    followUps = listOf("ما هو دعاء القنوت؟", "ما عدد ركعات صلاة العشاء؟", "ما الفرق بين الفرض والواجب والسنة؟")
                )
                DetectedLanguage.ROMAN_URDU -> IslamicAiReply(
                    text = "[Sample Jawab — Live AI ke liye Firebase AI Logic enable karein]\n\nHanafi Fiqh mein Witr 3 rakat Wajib hai jo ek Salam se parhi jati hai. Teesri rakat mein Surah Fatiha aur Surat ke baad Takbeer keh kar hath uthayen aur Ruku se pehle Dua-e-Qunoot parhein.\n\nFiqhi note: Shafi'i, Maliki aur Hanbali schools mein Witr Sunnah Muakkadah hai aur aam tor par 2+1 rakat parhi jati hai.",
                    references = listOf("Sunan Abi Dawud 1425", "Musannaf Ibn Abi Shaybah"),
                    language = lang,
                    followUps = listOf("Agar Dua-e-Qunoot yaad na ho to kya parhein?", "Fard, Wajib aur Sunnah mein kya farq hai?", "Isha ki mukammal rakatein kya hain?")
                )
                DetectedLanguage.ENGLISH -> IslamicAiReply(
                    text = "[Sample Response — Enable Firebase AI Logic for live answers]\n\nIn Hanafi Fiqh, Witr is 3 Rakats Wajib prayed with a single Salam. In the 3rd Rakat after Surah Al-Fatihah and another Surah, raise the hands with Takbir and recite Dua-e-Qunoot before bowing into Ruku.\n\nScholarly Note: Shafi'i, Maliki, and Hanbali schools classify Witr as Sunnah Muakkadah, commonly prayed as 2+1 Rakats. You can read the complete Dua-e-Qunoot inside Namaz Guide.",
                    references = listOf("Sunan Abi Dawud 1425", "Musannaf Ibn Abi Shaybah"),
                    language = lang,
                    followUps = listOf("What if I have not memorized Dua-e-Qunoot yet?", "What is the difference between Fard, Wajib, and Sunnah?", "How many total Rakats are in Isha?")
                )
            }

            listOf("fard", "farz", "wajib", "sunnah", "nafl", "muakkadah", "فرض", "واجب", "سنت", "نفل").any { lower.contains(it) } &&
                listOf("zakat", "زکوٰۃ", "زکوۃ", "ghusl", "غسل", "wudu", "وضو").none { lower.contains(it) } -> when (lang) {
                DetectedLanguage.URDU -> IslamicAiReply(
                    text = "[نمونہ جواب — لائیو AI کے لیے Firebase فعال کریں]\n\nاسلامی عبادات اور نماز میں درجات:\n• فرض (Fard): قطعی دلیل سے لازم، چھوڑنا سخت گناہ۔\n• واجب (Wajib — حنفی فقہ): فرض کے قریب لازم، جیسے 3 وتر۔\n• سنتِ مؤکدہ: نبی ﷺ کی پابندی والی سنتیں (جیسے فجر کی 2 سنتیں)۔\n• سنتِ غیر مؤکدہ / نفل: اضافی اجر و فضیلت والی عبادات۔",
                    references = listOf("Sahih al-Bukhari — Book of Prayer", "Hanafi Usul al-Fiqh classification"),
                    language = lang,
                    followUps = listOf("پانچوں نمازوں کی رکعتیں بتائیں", "وتر نماز کا طریقہ کیا ہے؟", "نماز توڑنے والی چیزیں کون سی ہیں؟")
                )
                DetectedLanguage.ARABIC -> IslamicAiReply(
                    text = "[رد تجريبي — يتطلب الذكاء الاصطناعي المباشر تفعيل Firebase]\n\nمراتب الأعمال في الصلاة:\n• الفرض: واجب بدليل قطعي.\n• الواجب (عند الحنفية): لازم كصلاة الوتر.\n• السنة المؤكدة: ما واظب عليه النبي ﷺ.\n• السنة غير المؤكدة والنفل: لزيادة الأجر والقربة.",
                    references = listOf("صحيح البخاري — كتاب الصلاة", "أصول الفقه الحنفي"),
                    language = lang,
                    followUps = listOf("كم عدد ركعات الصلوات الخمس؟", "ما هي شروط الصلاة؟", "كيف أؤدي صلاة الوتر؟")
                )
                DetectedLanguage.ROMAN_URDU -> IslamicAiReply(
                    text = "[Sample Jawab — Live AI ke liye Firebase AI Logic enable karein]\n\nNamaz aur ibadat mein aham darjaat:\n• Fard: Qat'i daleel se lazim, chhorna bara gunah.\n• Wajib (Hanafi): Fard ke qareeb lazim (maslan 3 Witr).\n• Sunnah Muakkadah: Wo sunnat jo Nabi ﷺ ne pabandi se parhi.\n• Sunnah Ghair Muakkadah & Nafl: Zyada sawab ke liye ikhtiyari namazein.",
                    references = listOf("Sahih al-Bukhari — Kitab as-Salah", "Hanafi Usul al-Fiqh"),
                    language = lang,
                    followUps = listOf("Panchon namazon ki rakatein kitni hain?", "Witr namaz ka tariqa batayen", "Namaz torne wali cheezein kya hain?")
                )
                DetectedLanguage.ENGLISH -> IslamicAiReply(
                    text = "[Sample Response — Enable Firebase AI Logic for live answers]\n\nIn Islamic jurisprudence (especially Hanafi Fiqh):\n• Fard: Strictly obligatory by decisive evidence.\n• Wajib: Required (slightly below Fard in Hanafi classification, such as 3-Rakat Witr).\n• Sunnah Muakkadah: Strongly emphasized prayers regularly practiced by the Prophet ﷺ.\n• Sunnah Ghair Muakkadah & Nafl: Optional recommended prayers for extra reward.\n\nScholarly Note: Shafi'i, Maliki, and Hanbali schools generally treat Fard and Wajib as synonymous.",
                    references = listOf("Sahih al-Bukhari — Book of Prayer", "Classical Usul al-Fiqh"),
                    language = lang,
                    followUps = listOf("Show me the Rakat breakdown of all 5 prayers", "What invalidates Salah?", "How do I perform Witr prayer?")
                )
            }

            listOf("masnoon", "dua", "azkar", "adhkar", "istighfar", "مسنون", "دعا", "اذکار", "استغفار").any { lower.contains(it) } -> when (lang) {
                DetectedLanguage.URDU -> IslamicAiReply(
                    text = "[نمونہ جواب — لائیو AI کے لیے Firebase فعال کریں]\n\nمسنون دعائیں زندگی کے ہر موقع کے لیے رسول اللہ ﷺ سے منقول ہیں — جاگنے، سونے، کھانے پینے، بیت الخلاء اور مسجد میں داخل ہونے، سفر، والدین کی مغفرت اور صبح و شام کے اذکار کے لیے۔\n\nآپ نماز گائیڈ کے «مسنون دعائیں» حصے میں تمام 18 مستند دعائیں عربی، تلفظ، اردو ترجمہ اور حوالوں کے ساتھ آف لائن پڑھ سکتے ہیں۔",
                    references = listOf("Sahih al-Bukhari 6312", "Sahih Muslim 591", "Jami` at-Tirmidhi 3388"),
                    language = lang,
                    followUps = listOf("نماز کے بعد کون سی دعا پڑھیں؟", "والدین کے لیے قرآنی دعا بتائیں", "دعائے قنوت کیا ہے؟")
                )
                DetectedLanguage.ARABIC -> IslamicAiReply(
                    text = "[رد تجريبي — يتطلب الذكاء الاصطناعي المباشر تفعيل Firebase]\n\nالأدعية المسنونة مأثورة عن النبي ﷺ في جميع أحوال اليوم: الاستيقاظ، النوم، الطعام، دخول المسجد والخروج منه، السفر، والاستغفار.\n\nيمكنك تصفح ١٨ دعاءً مسنوناً موثقاً دون اتصال داخل قسم «مسنون دعائیں» في دليل الصلاة.",
                    references = listOf("صحيح البخاري 6312", "صحيح مسلم 591", "جامع الترمذي 3388"),
                    language = lang,
                    followUps = listOf("ما هو الدعاء بعد الصلاة؟", "ما هو دعاء الوالدين؟", "ما هي أذكار الصباح والمساء؟")
                )
                DetectedLanguage.ROMAN_URDU -> IslamicAiReply(
                    text = "[Sample Jawab — Live AI ke liye Firebase AI Logic enable karein]\n\nMasnoon Duas Nabi ﷺ se sabit rozmarra ki duaein hain — jaagne, sone, khane peene, ghar aur masjid mein dakhil hone, safar, aur subah sham ke azkar ke liye.\n\nNamaz Guide ke Duas section mein aap 18 mustanad Masnoon Duas Arabic, Urdu tarjuma aur reference ke sath offline parh sakte hain.",
                    references = listOf("Sahih al-Bukhari 6312", "Sahih Muslim 591", "Jami` at-Tirmidhi 3388"),
                    language = lang,
                    followUps = listOf("Namaz ke baad ki dua batayen", "Walidain ke liye dua kya hai?", "Safar ki dua kya hai?")
                )
                DetectedLanguage.ENGLISH -> IslamicAiReply(
                    text = "[Sample Response — Enable Firebase AI Logic for live answers]\n\nMasnoon Duas are authentic supplications taught by Prophet Muhammad ﷺ for daily moments — waking up, sleeping, eating, drinking, entering/leaving the home and mosque, travelling, protection, forgiveness, and after Salah.\n\nOpen the Masnoon Duas section in Namaz Guide to read and copy 18 verified Duas offline with Arabic text, Urdu pronunciation, Urdu translation, and Hadith references.",
                    references = listOf("Sahih al-Bukhari 6312", "Sahih Muslim 591", "Jami` at-Tirmidhi 3388"),
                    language = lang,
                    followUps = listOf("What Dua is recited after Salah?", "What is the Quranic Dua for parents?", "What is Dua-e-Qunoot?")
                )
            }

            listOf("halal", "haram", "riba", "interest", "حلال", "حرام", "سود").any { lower.contains(it) } -> when (lang) {
                DetectedLanguage.URDU -> IslamicAiReply(
                    text = "[نمونہ جواب — لائیو AI کے لیے Firebase فعال کریں]\n\nقرآنِ مجید نے پاک اور مفید چیزوں کو حلال اور نقصان دہ و ناجائز امور (مثلاً سود) کو حرام قرار دیا ہے۔ جدید مالیاتی معاملات اور کھانے پینے کے اجزاء پر علماء کی آراء مختلف ہو سکتی ہیں، اس لیے ذاتی شرعی رہنمائی کے لیے مستند مفتی سے رجوع کریں۔",
                    references = listOf("Surah Al-Baqarah 2:168", "Surah Al-Baqarah 2:275"),
                    language = lang,
                    followUps = listOf("سود کے بارے میں قرآن کیا فرماتا ہے؟", "زکوٰۃ کس پر فرض ہے؟", "حلال کمائی کی اہمیت کیا ہے؟")
                )
                DetectedLanguage.ARABIC -> IslamicAiReply(
                    text = "[رد تجريبي — يتطلب الذكاء الاصطناعي المباشر تفعيل Firebase]\n\nأحل الله الطيبات وحرّم الخبائث والربا. في المعاملات المالية المعاصرة قد تتنوع آراء الفقهاء، لذا يُنصح باستشارة أهل العلم المختصين للفتاوى الفردية.",
                    references = listOf("سورة البقرة 2:168", "سورة البقرة 2:275"),
                    language = lang,
                    followUps = listOf("ما حكم الربا في القرآن؟", "من تجب عليه الزكاة؟", "ما فضل الكسب الحلال؟")
                )
                DetectedLanguage.ROMAN_URDU -> IslamicAiReply(
                    text = "[Sample Jawab — Live AI ke liye Firebase AI Logic enable karein]\n\nQuran Pak mein pak aur faydemand cheezon ko Halal aur nuqsandeh/najayez kamon (jaise Riba/sood) ko Haram qarar diya gaya hai. Jadeed financial masail par ulama ki ara mukhtalif ho sakti hain — zaati fatwa ke liye mufti se ruju karein.",
                    references = listOf("Surah Al-Baqarah 2:168", "Surah Al-Baqarah 2:275"),
                    language = lang,
                    followUps = listOf("Riba ke baray mein Quran kya kehta hai?", "Zakat kaise calculate karein?", "Halal rizq ki fazilat kya hai?")
                )
                DetectedLanguage.ENGLISH -> IslamicAiReply(
                    text = "[Sample Response — Enable Firebase AI Logic for live answers]\n\nIslamic law permits what is pure and beneficial (Halal) and prohibits what is harmful or unjust (Haram), such as interest-based usury (Riba). Because contemporary finance and food-ingredient rulings can differ among scholars, consult a qualified scholar or local Fiqh council for personal decisions.",
                    references = listOf("Surah Al-Baqarah 2:168", "Surah Al-Baqarah 2:275"),
                    language = lang,
                    followUps = listOf("What does the Quran say about Riba?", "How is Zakat calculated?", "What is the virtue of Halal earnings?")
                )
            }

            listOf("arabic", "grammar", "nahw", "sarf", "عربی", "عربي", "نحو", "صرف").any { lower.contains(it) } -> when (lang) {
                DetectedLanguage.URDU -> IslamicAiReply(
                    text = "[نمونہ جواب — لائیو AI کے لیے Firebase فعال کریں]\n\nعربی گرامر دو بڑے علوم پر مشتمل ہے: صرف (الفاظ کی ساخت اور گردانیں) اور نحو (جملے کی بناوٹ اور اعراب)۔ قرآنِ کریم کو گہرائی سے سمجھنے کے لیے اسم، فعل، حرف اور فاعل/مفعول کی پہچان بہت مفید ہے۔",
                    references = listOf("Surah Yusuf 12:2", "Classical Arabic Sciences (Nahw & Sarf)"),
                    language = lang,
                    followUps = listOf("اسم، فعل اور حرف میں کیا فرق ہے؟", "بِسْمِ اللّٰہِ کا مختصر نحوی تجزیہ", "قرآن کے لیے عربی کیسے سیکھیں؟")
                )
                DetectedLanguage.ARABIC -> IslamicAiReply(
                    text = "[رد تجريبي — يتطلب الذكاء الاصطناعي المباشر تفعيل Firebase]\n\nتقوم قواعد اللغة العربية على علمين رئيسيين: الصرف (بنية الكلمة) والنحو (إعراب الجملة). وإتقان الاسم والفعل والحرف هو مفتاح تدبر القرآن الكريم.",
                    references = listOf("سورة يوسف 12:2", "علوم العربية — النحو والصرف"),
                    language = lang,
                    followUps = listOf("ما الفرق بين الاسم والفعل والحرف؟", "ما إعراب البسملة؟", "كيف أبدأ تعلم النحو؟")
                )
                DetectedLanguage.ROMAN_URDU -> IslamicAiReply(
                    text = "[Sample Jawab — Live AI ke liye Firebase AI Logic enable karein]\n\nArabi grammar do bunyadi ilmon par mabni hai: Sarf (alfaz ki sakht aur gardanein) aur Nahw (jumle ki tarteeb aur i'rab). Quran ko samajhne ke liye Ism, Fi'l aur Harf ki pehchan pehla qadam hai.",
                    references = listOf("Surah Yusuf 12:2", "Classical Arabic Grammar (Nahw & Sarf)"),
                    language = lang,
                    followUps = listOf("Ism, Fi'l aur Harf kya hote hain?", "Quran samajhne ke liye Arabi kahan se shuru karein?", "Bismillah ka tarjuma aur wazahat")
                )
                DetectedLanguage.ENGLISH -> IslamicAiReply(
                    text = "[Sample Response — Enable Firebase AI Logic for live answers]\n\nClassical Arabic grammar centers on two foundational sciences: Sarf (morphology — how words are formed from roots) and Nahw (syntax — how words connect in a sentence with case endings). Beginning with Ism (noun), Fi'l (verb), and Harf (particle) unlocks deeper appreciation of the Quran.",
                    references = listOf("Surah Yusuf 12:2", "Classical Arabic Sciences (Nahw & Sarf)"),
                    language = lang,
                    followUps = listOf("What is the difference between Ism, Fi'l, and Harf?", "Explain the Arabic roots of Surah Al-Fatihah", "How should a beginner learn Quranic Arabic?")
                )
            }

            listOf("history", "hijrah", "badr", "uhud", "sahaba", "companion", "caliph", "تاریخ", "تاريخ", "صحابہ").any { lower.contains(it) } -> when (lang) {
                DetectedLanguage.URDU -> IslamicAiReply(
                    text = "[نمونہ جواب — لائیو AI کے لیے Firebase فعال کریں]\n\nاسلامی تاریخ کی چند اہم سنگِ میل: 610 عیسوی میں وحی کا آغاز، 622 عیسوی میں مکہ سے مدینہ ہجرت (جس سے اسلامی کیلنڈر شروع ہوا)، غزوہ بدر (2 ہجری)، اور خلفائے راشدین کا عہدِ مبارک۔",
                    references = listOf("Surah At-Tawbah 9:40", "Ar-Raheeq Al-Makhtum (Seerah)"),
                    language = lang,
                    followUps = listOf("ہجرتِ مدینہ کیوں اہم تھی؟", "خلفائے راشدین کے نام کیا ہیں؟", "غزوہ بدر کا مختصر پس منظر")
                )
                DetectedLanguage.ARABIC -> IslamicAiReply(
                    text = "[رد تجريبي — يتطلب الذكاء الاصطناعي المباشر تفعيل Firebase]\n\nمن أبرز محطات التاريخ الإسلامي: نزول الوحي، الهجرة النبوية إلى المدينة المنورة (بداية التقويم الهجري)، غزوة بدر الكبرى، وعهد الخلفاء الراشدين رضوان الله عليهم.",
                    references = listOf("سورة التوبة 9:40", "السيرة النبوية"),
                    language = lang,
                    followUps = listOf("ما أهمية الهجرة النبوية؟", "من هم الخلفاء الراشدون؟", "متى وقعت غزوة بدر؟")
                )
                DetectedLanguage.ROMAN_URDU -> IslamicAiReply(
                    text = "[Sample Jawab — Live AI ke liye Firebase AI Logic enable karein]\n\nIslami tareekh ke chand aham waqiyat: pehli wahi (610 CE), Hijrat-e-Madinah (622 CE, jis se Hijri calendar shuru hua), Ghazwa-e-Badr (2 AH), aur Khulafa-e-Rashideen ka daur.",
                    references = listOf("Surah At-Tawbah 9:40", "Ar-Raheeq Al-Makhtum"),
                    language = lang,
                    followUps = listOf("Hijrat-e-Madinah ki ahmiyat kya thi?", "Khulafa-e-Rashideen kon thay?", "Ghazwa-e-Badr kab hua?")
                )
                DetectedLanguage.ENGLISH -> IslamicAiReply(
                    text = "[Sample Response — Enable Firebase AI Logic for live answers]\n\nKey milestones of early Islamic history include the first revelation at Cave Hira (610 CE), the Hijrah migration from Makkah to Madinah (622 CE, marking Year 1 of the Hijri calendar), the Battle of Badr (2 AH), and the era of the Rightly Guided Caliphs.",
                    references = listOf("Surah At-Tawbah 9:40", "Classical Seerah Literature"),
                    language = lang,
                    followUps = listOf("Why was the Hijrah a turning point?", "Who were the four Rightly Guided Caliphs?", "What happened at the Battle of Badr?")
                )
            }

            else -> when (lang) {
                DetectedLanguage.URDU -> IslamicAiReply(
                    text = "[نمونہ جواب — لائیو Gemini AI کے لیے Firebase AI Logic فعال کریں]\n\nآپ کا سوال موصول ہوا: «$original»\n\nیہ اس وقت آف لائن نمونہ موڈ ہے تاکہ کوئی غیر محفوظ API Key ایپ کے اندر شامل نہ ہو۔ مکمل تفسیری، حدیثی اور فقہی جوابات کے لیے Firebase AI Logic فعال کریں تاکہ مستند حوالوں کے ساتھ لائیو جواب مل سکے۔ ذاتی شرعی فتویٰ کے لیے ہمیشہ مستند مفتی یا عالم سے رجوع فرمائیں۔",
                    references = listOf("Surah Al-Baqarah 2:2", "Surah An-Nahl 16:43 (Ask people of knowledge)"),
                    language = lang,
                    followUps = listOf("وضو کے فرائض کیا ہیں؟", "نماز میں خشوع کیسے پیدا کریں؟", "زکوٰۃ کس پر فرض ہے؟")
                )
                DetectedLanguage.ARABIC -> IslamicAiReply(
                    text = "[رد تجريبي — يرجى تفعيل Firebase AI Logic للحصول على إجابات مباشرة]\n\nتم استلام سؤالك: «$original»\n\nيعمل المساعد حالياً في وضع المعاينة الآمن بدون تضمين أي مفتاح API داخل التطبيق. للحصول على إجابات تفصيلية ومباشرة مع مصادر القرآن والحديث، يُرجى تفعيل Firebase AI Logic. وللفتاوى الشخصية يُوصى دائماً بسؤال أهل العلم الموثوقين.",
                    references = listOf("سورة البقرة 2:2", "سورة النحل 16:43"),
                    language = lang,
                    followUps = listOf("ما هي فرائض الوضوء؟", "كيف أزيد الخشوع في الصلاة؟", "من تجب عليه الزكاة؟")
                )
                DetectedLanguage.ROMAN_URDU -> IslamicAiReply(
                    text = "[Sample Jawab — Live Gemini AI ke liye Firebase AI Logic enable karein]\n\nAap ka sawal mila: \"$original\"\n\nAbhi Islamic AI secure preview mode mein chal raha hai taake APK ke andar koi API key expose na ho. Tafseeli aur live Islami jawab Quran aur Hadith references ke sath hasil karne ke liye Firebase AI Logic enable karein. Zaati fatwa ke liye hamesha kisi mustanad aalim ya mufti se ruju karein.",
                    references = listOf("Surah Al-Baqarah 2:2", "Surah An-Nahl 16:43"),
                    language = lang,
                    followUps = listOf("Wudu ke farz kitne hain?", "Namaz mein khushu kaise paida karein?", "Zakat kis par farz hoti hai?")
                )
                DetectedLanguage.ENGLISH -> IslamicAiReply(
                    text = "[Sample Response — Enable Firebase AI Logic for live Gemini answers]\n\nYour question was received: \"$original\"\n\nIslamic AI is currently running in secure preview mode so no API key is ever exposed inside your APK. Enable Firebase AI Logic to unlock live, context-aware answers across Tafsir, Hadith, Fiqh, Islamic history, and Arabic grammar. For personal fatwas, always consult a qualified Islamic scholar.",
                    references = listOf("Surah Al-Baqarah 2:2", "Surah An-Nahl 16:43 (Ask the people of knowledge)"),
                    language = lang,
                    followUps = listOf("How do I perform Wudu properly?", "How do I increase Khushu in Salah?", "How is Zakat calculated?")
                )
            }
        }
    }

    companion object {
        fun detectLanguage(input: String): DetectedLanguage {
            val hasArabicBlock = input.any { ch -> ch in '\u0600'..'\u06FF' || ch in '\u0750'..'\u077F' }
            if (hasArabicBlock) {
                // Urdu-specific letters: ٹ ڈ ڑ ں ے ہ ھ چ پ گ ژ
                val urduSpecific = setOf('ٹ', 'ڈ', 'ڑ', 'ں', 'ے', 'ہ', 'ھ', 'چ', 'پ', 'گ', 'ژ', 'ۃ')
                if (input.any { it in urduSpecific }) return DetectedLanguage.URDU
                val urduWords = listOf("کیا", "ہے", "ہیں", "میں", "سے", "کا", "کی", "کے", "اور", "کیسے", "نماز", "روزہ")
                if (urduWords.any { input.contains(it) }) return DetectedLanguage.URDU
                return DetectedLanguage.ARABIC
            }
            val lower = " ${input.lowercase()} "
            val romanUrduHints = listOf(
                " kya ", " hai ", " hain ", " kaise ", " namaz ", " wuzu ", " roza ", " kyun ",
                " bataein ", " batao ", " kitne ", " par ", " mein ", " aur ", " ka ", " ki ", " ke ",
                " faraiz ", " hukm ", " tariqa ", " jaiz ", " gunah ", " sawab "
            )
            val hits = romanUrduHints.count { lower.contains(it) }
            return if (hits >= 1) DetectedLanguage.ROMAN_URDU else DetectedLanguage.ENGLISH
        }

        /**
         * Detects when an AI message relates directly to the offline Namaz & Duas Guide
         * so the UI can surface an optional shortcut straight to the matching section.
         */
        fun suggestNamazSection(text: String): NamazGuideSection? {
            val lower = text.lowercase()
            // Never show Namaz Guide shortcut on out-of-scope decline messages
            val declineSignals = listOf(
                "exclusively on islamic topics",
                "صرف اسلامی موضوعات",
                "حصراً للإجابة",
                "sirf islami sawalaat"
            )
            if (declineSignals.any { lower.contains(it) }) return null

            return when {
                listOf("wudu", "wuzu", "ghusl", "tayammum", "ablution", "وضو", "غسل").any { lower.contains(it) } ->
                    NamazGuideSection.WUDU
                listOf("witr", "dua-e-qunoot", "qunoot", "وتر", "قنوت").any { lower.contains(it) } ->
                    NamazGuideSection.PRAYERS
                listOf("masnoon", "azkar", "adhkar", "istighfar", "supplication", "مسنون", "اذکار", "والدین کی دعا", "سفر کی دعا").any { lower.contains(it) } ->
                    NamazGuideSection.DUAS
                listOf("takbir", "qiyam", "ruku", "qaumah", "sajdah", "sajda", "jalsah", "tashahhud", "step-by-step", "تکبیر", "قیام", "رکوع", "سجدہ", "تشہد", "جلسہ", "قومہ").any { lower.contains(it) } ->
                    NamazGuideSection.LEARN
                listOf("mufsidat", "makruh", "makruhat", "shara'it", "condition", "invalidate", "توڑنے والی", "شرائط", "مکروہ").any { lower.contains(it) } ->
                    NamazGuideSection.RULES
                listOf("salah", "salat", "namaz", "fajr", "dhuhr", "asr", "maghrib", "isha", "rakat", "rakaat", "fard", "wajib", "نماز", "صلاة", "فجر", "ظہر", "عصر", "مغرب", "عشاء").any { lower.contains(it) } ->
                    NamazGuideSection.PRAYERS
                else -> null
            }
        }
    }
}
