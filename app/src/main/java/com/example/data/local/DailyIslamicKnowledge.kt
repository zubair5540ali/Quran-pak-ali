package com.example.data.local

import java.util.Calendar

data class DailyKnowledgeItem(
    val id: String,
    val category: String,
    val title: String,
    val arabicText: String,
    val urduTranslation: String,
    val englishTranslation: String,
    val reference: String,
    val grading: String = "",
    val repeatLabel: String = "",
    val askAiPrompt: String
)

/**
 * Verified, offline-ready Daily Islamic Knowledge catalog with authentic Quran, Hadith,
 * Dua, Lesson, Morning Azkar, and Evening Azkar entries. Zero fabricated citations.
 */
object DailyIslamicKnowledgeCatalog {

    val dailyAyahs: List<DailyKnowledgeItem> = listOf(
        DailyKnowledgeItem(
            id = "ayah_baqarah_286",
            category = "Daily Quran Ayah",
            title = "Mercy Beyond Capacity",
            arabicText = "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            urduTranslation = "اللہ کسی جان پر اس کی طاقت سے زیادہ بوجھ نہیں ڈالتا۔",
            englishTranslation = "Allah does not burden a soul beyond that it can bear.",
            reference = "Surah Al-Baqarah 2:286",
            askAiPrompt = "Explain the Tafsir and comforting lessons of Surah Al-Baqarah 2:286."
        ),
        DailyKnowledgeItem(
            id = "ayah_sharh_5",
            category = "Daily Quran Ayah",
            title = "Ease With Hardship",
            arabicText = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا",
            urduTranslation = "پس بے شک مشکل کے ساتھ آسانی ہے، بے شک مشکل کے ساتھ آسانی ہے۔",
            englishTranslation = "For indeed, with hardship comes ease. Indeed, with hardship comes ease.",
            reference = "Surah Ash-Sharh 94:5–6",
            askAiPrompt = "Explain the meaning and reflection of Surah Ash-Sharh 94:5-6."
        ),
        DailyKnowledgeItem(
            id = "ayah_raad_28",
            category = "Daily Quran Ayah",
            title = "Tranquility of Hearts",
            arabicText = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            urduTranslation = "خبردار! اللہ کے ذکر ہی سے دلوں کو اطمینان نصیب ہوتا ہے۔",
            englishTranslation = "Unquestionably, by the remembrance of Allah hearts find rest.",
            reference = "Surah Ar-Ra'd 13:28",
            askAiPrompt = "Explain Surah Ar-Ra'd 13:28 and how Dhikr brings peace to the heart."
        ),
        DailyKnowledgeItem(
            id = "ayah_baqarah_152",
            category = "Daily Quran Ayah",
            title = "Remember Allah",
            arabicText = "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ",
            urduTranslation = "پس تم مجھے یاد کرو، میں تمہیں یاد کروں گا اور میرا شکر ادا کرو اور ناشکری نہ کرو۔",
            englishTranslation = "So remember Me; I will remember you. And be grateful to Me and do not deny Me.",
            reference = "Surah Al-Baqarah 2:152",
            askAiPrompt = "Explain Surah Al-Baqarah 2:152 with authentic scholarly reflections."
        ),
        DailyKnowledgeItem(
            id = "ayah_zumar_53",
            category = "Daily Quran Ayah",
            title = "Never Despair of Mercy",
            arabicText = "لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ۚ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا",
            urduTranslation = "اللہ کی رحمت سے ناامید نہ ہو، بے شک اللہ سب گناہ بخش دیتا ہے۔",
            englishTranslation = "Do not despair of the mercy of Allah. Indeed, Allah forgives all sins.",
            reference = "Surah Az-Zumar 39:53",
            askAiPrompt = "Explain Surah Az-Zumar 39:53 and the conditions of sincere Tawbah."
        )
    )

    val dailyHadiths: List<DailyKnowledgeItem> = listOf(
        DailyKnowledgeItem(
            id = "hadith_intentions",
            category = "Daily Authentic Hadith",
            title = "Actions Are by Intentions",
            arabicText = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            urduTranslation = "اعمال کا دارومدار نیتوں پر ہے اور ہر شخص کے لیے وہی ہے جس کی اس نے نیت کی۔",
            englishTranslation = "Actions are only by intentions, and every person will have only what they intended.",
            reference = "Sahih al-Bukhari 1 · Sahih Muslim 1907",
            grading = "Sahih (Agreed Upon)",
            askAiPrompt = "Explain the Hadith 'Actions are by intentions' (Sahih al-Bukhari 1) and its practical lessons."
        ),
        DailyKnowledgeItem(
            id = "hadith_quran_best",
            category = "Daily Authentic Hadith",
            title = "The Best Among You",
            arabicText = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            urduTranslation = "تم میں سب سے بہتر وہ ہے جو قرآن سیکھے اور اسے سکھائے۔",
            englishTranslation = "The best among you are those who learn the Quran and teach it.",
            reference = "Sahih al-Bukhari 5027",
            grading = "Sahih",
            askAiPrompt = "Explain Sahih al-Bukhari 5027 about learning and teaching the Quran."
        ),
        DailyKnowledgeItem(
            id = "hadith_good_speech",
            category = "Daily Authentic Hadith",
            title = "Speak Good or Remain Silent",
            arabicText = "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ",
            urduTranslation = "جو اللہ اور آخرت کے دن پر ایمان رکھتا ہو، وہ اچھی بات کہے یا خاموش رہے۔",
            englishTranslation = "Whoever believes in Allah and the Last Day should speak good or remain silent.",
            reference = "Sahih al-Bukhari 6018 · Sahih Muslim 47",
            grading = "Sahih (Agreed Upon)",
            askAiPrompt = "Explain the etiquette of speech from Sahih al-Bukhari 6018."
        ),
        DailyKnowledgeItem(
            id = "hadith_smile_charity",
            category = "Daily Authentic Hadith",
            title = "A Kind Smile",
            arabicText = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            urduTranslation = "تمہارا اپنے بھائی کے سامنے مسکرانا تمہارے لیے صدقہ ہے۔",
            englishTranslation = "Your smiling in the face of your brother is charity for you.",
            reference = "Jami` at-Tirmidhi 1956",
            grading = "Hasan Sahih",
            askAiPrompt = "Explain Jami at-Tirmidhi 1956 on small acts of Sadaqah in Islam."
        ),
        DailyKnowledgeItem(
            id = "hadith_ease_religion",
            category = "Daily Authentic Hadith",
            title = "Make Things Easy",
            arabicText = "يَسِّرُوا وَلَا تُعَسِّرُوا، وَبَشِّرُوا وَلَا تُنَفِّرُوا",
            urduTranslation = "آسانی پیدا کرو اور مشکل نہ ڈالو، خوشخبری دو اور نفرت نہ پھیلاؤ۔",
            englishTranslation = "Make things easy and do not make them difficult; give glad tidings and do not drive people away.",
            reference = "Sahih al-Bukhari 69 · Sahih Muslim 1734",
            grading = "Sahih (Agreed Upon)",
            askAiPrompt = "Explain the Prophetic wisdom in Sahih al-Bukhari 69: make things easy and give glad tidings."
        )
    )

    val dailyDuas: List<DailyKnowledgeItem> = listOf(
        DailyKnowledgeItem(
            id = "dua_knowledge",
            category = "Daily Dua",
            title = "Increase in Knowledge",
            arabicText = "رَبِّ زِدْنِي عِلْمًا",
            urduTranslation = "اے میرے رب! میرے علم میں اضافہ فرما۔",
            englishTranslation = "My Lord, increase me in knowledge.",
            reference = "Surah Ta-Ha 20:114",
            askAiPrompt = "Explain the Dua 'Rabbi zidni ilma' (Surah Ta-Ha 20:114) and etiquettes of seeking Islamic knowledge."
        ),
        DailyKnowledgeItem(
            id = "dua_both_worlds",
            category = "Daily Dua",
            title = "Good in Both Worlds",
            arabicText = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            urduTranslation = "اے ہمارے رب! ہمیں دنیا میں بھلائی عطا فرما اور آخرت میں بھی بھلائی، اور ہمیں آگ کے عذاب سے بچا۔",
            englishTranslation = "Our Lord, grant us good in this world and good in the Hereafter, and protect us from the punishment of the Fire.",
            reference = "Surah Al-Baqarah 2:201",
            askAiPrompt = "Explain the comprehensive meaning of Rabbana atina fid-dunya hasanah (2:201)."
        ),
        DailyKnowledgeItem(
            id = "dua_beneficial_knowledge",
            category = "Daily Dua",
            title = "Beneficial Knowledge & Provision",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا",
            urduTranslation = "اے اللہ! میں تجھ سے نفع دینے والے علم، پاکیزہ رزق اور مقبول عمل کا سوال کرتا ہوں۔",
            englishTranslation = "O Allah, I ask You for beneficial knowledge, goodly provision, and deeds that are accepted.",
            reference = "Sunan Ibn Majah 925",
            grading = "Sahih",
            askAiPrompt = "Explain the morning Dua after Fajr from Sunan Ibn Majah 925."
        )
    )

    val dailyLessons: List<DailyKnowledgeItem> = listOf(
        DailyKnowledgeItem(
            id = "lesson_five_pillars",
            category = "Daily Islamic Knowledge",
            title = "The Five Pillars of Islam",
            arabicText = "بُنِيَ الإِسْلَامُ عَلَى خَمْسٍ",
            urduTranslation = "اسلام کی بنیاد پانچ چیزوں پر رکھی گئی ہے: کلمہ شہادت، نماز، زکوٰۃ، حج اور رمضان کے روزے۔",
            englishTranslation = "Islam is built upon five pillars: testifying to Tawheed and the Prophethood of Muhammad ﷺ, establishing Salah, giving Zakat, performing Hajj, and fasting Ramadan.",
            reference = "Sahih al-Bukhari 8 · Sahih Muslim 16",
            grading = "Sahih",
            askAiPrompt = "Teach me the five pillars of Islam clearly for beginners."
        ),
        DailyKnowledgeItem(
            id = "lesson_consistency",
            category = "Daily Islamic Knowledge",
            title = "Consistency Over Volume",
            arabicText = "أَحَبُّ الأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ",
            urduTranslation = "اللہ کے نزدیک سب سے محبوب عمل وہ ہے جو ہمیشہ کیا جائے خواہ تھوڑا ہی ہو۔",
            englishTranslation = "The most beloved deeds to Allah are those done consistently, even if they are small.",
            reference = "Sahih al-Bukhari 6464 · Sahih Muslim 783",
            grading = "Sahih",
            askAiPrompt = "How can I build consistent daily Islamic habits based on Sahih al-Bukhari 6464?"
        ),
        DailyKnowledgeItem(
            id = "lesson_gratitude",
            category = "Daily Islamic Knowledge",
            title = "The Promise of Gratitude",
            arabicText = "لَئِن شَكَرْتُمْ لَأَزِيدَنَّكُمْ",
            urduTranslation = "اگر تم شکر ادا کرو گے تو میں تمہیں ضرور زیادہ دوں گا۔",
            englishTranslation = "If you are grateful, I will surely increase you in favor.",
            reference = "Surah Ibrahim 14:7",
            askAiPrompt = "Explain the meaning of Shukr (gratitude) in Islam according to Surah Ibrahim 14:7."
        )
    )

    val morningAzkar: List<DailyKnowledgeItem> = listOf(
        DailyKnowledgeItem(
            id = "morning_subhanallah",
            category = "Morning Azkar",
            title = "Tasbih & Praise",
            arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            urduTranslation = "اللہ پاک ہے اپنی تمام تعریفوں کے ساتھ۔",
            englishTranslation = "Glory be to Allah and all praise is due to Him.",
            reference = "Sahih Muslim 2692",
            grading = "Sahih",
            repeatLabel = "100×",
            askAiPrompt = "What is the virtue of reciting SubhanAllahi wa bihamdihi in the morning and evening?"
        ),
        DailyKnowledgeItem(
            id = "morning_ayatul_kursi",
            category = "Morning Azkar",
            title = "Protection via Ayat-ul-Kursi",
            arabicText = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ",
            urduTranslation = "اللہ، اس کے سوا کوئی معبود نہیں، وہ زندہ اور سب کو تھامنے والا ہے۔",
            englishTranslation = "Allah — there is no deity except Him, the Ever-Living, the Sustainer of all existence. (Recite complete verse 2:255.)",
            reference = "Surah Al-Baqarah 2:255",
            repeatLabel = "1×",
            askAiPrompt = "Explain Ayat-ul-Kursi and its virtues when recited in the morning and evening."
        ),
        DailyKnowledgeItem(
            id = "morning_protection_name",
            category = "Morning Azkar",
            title = "Protection in Allah's Name",
            arabicText = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            urduTranslation = "اللہ کے نام کے ساتھ جس کے نام کے ہوتے ہوئے زمین و آسمان کی کوئی چیز نقصان نہیں پہنچا سکتی، اور وہ خوب سننے والا اور جاننے والا ہے۔",
            englishTranslation = "In the name of Allah, with whose name nothing can cause harm in the earth nor in the heavens, and He is the All-Hearing, the All-Knowing.",
            reference = "Sunan Abi Dawud 5088 · Jami` at-Tirmidhi 3388",
            grading = "Hasan Sahih",
            repeatLabel = "3×",
            askAiPrompt = "Explain the morning and evening protection dua from Sunan Abi Dawud 5088."
        )
    )

    val eveningAzkar: List<DailyKnowledgeItem> = listOf(
        DailyKnowledgeItem(
            id = "evening_amsayna",
            category = "Evening Azkar",
            title = "Evening Sovereignty",
            arabicText = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            urduTranslation = "ہم نے شام کی اور ساری بادشاہت اللہ کے لیے شام کو پہنچی، تمام تعریف اللہ کے لیے ہے، اس کے سوا کوئی معبود نہیں، وہ اکیلا ہے اور اس کا کوئی شریک نہیں۔",
            englishTranslation = "We have reached the evening and at this very time all sovereignty belongs to Allah, and all praise is for Allah. None has the right to be worshipped except Allah alone, without partner.",
            reference = "Sahih Muslim 2723",
            grading = "Sahih",
            repeatLabel = "1×",
            askAiPrompt = "Explain the evening supplication Amsayna wa amsal-mulku lillah (Sahih Muslim 2723)."
        ),
        DailyKnowledgeItem(
            id = "evening_raditu",
            category = "Evening Azkar",
            title = "Contentment With Faith",
            arabicText = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا",
            urduTranslation = "میں اللہ کے رب ہونے، اسلام کے دین ہونے، اور محمد ﷺ کے نبی ہونے پر راضی ہوں۔",
            englishTranslation = "I am pleased with Allah as my Lord, with Islam as my religion, and with Muhammad ﷺ as my Prophet.",
            reference = "Sunan Abi Dawud 5072",
            grading = "Hasan",
            repeatLabel = "3×",
            askAiPrompt = "What is the virtue of reciting Raditu billahi rabban in the morning and evening?"
        ),
        DailyKnowledgeItem(
            id = "evening_sayyid_istighfar",
            category = "Evening Azkar",
            title = "Daily Istighfar",
            arabicText = "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ",
            urduTranslation = "میں اللہ سے بخشش مانگتا ہوں اور اسی کی طرف توبہ کرتا ہوں۔",
            englishTranslation = "I seek forgiveness from Allah and repent to Him.",
            reference = "Sahih al-Bukhari 6307 · Sahih Muslim 2702",
            grading = "Sahih",
            repeatLabel = "100×",
            askAiPrompt = "Explain the importance of daily Istighfar from Sahih al-Bukhari 6307."
        )
    )

    fun dayIndex(calendar: Calendar = Calendar.getInstance()): Int =
        calendar.get(Calendar.DAY_OF_YEAR).coerceAtLeast(1)

    fun dailyAyah(calendar: Calendar = Calendar.getInstance()): DailyKnowledgeItem =
        dailyAyahs[dayIndex(calendar) % dailyAyahs.size]

    fun dailyHadith(calendar: Calendar = Calendar.getInstance()): DailyKnowledgeItem =
        dailyHadiths[dayIndex(calendar) % dailyHadiths.size]

    fun dailyDua(calendar: Calendar = Calendar.getInstance()): DailyKnowledgeItem =
        dailyDuas[dayIndex(calendar) % dailyDuas.size]

    fun dailyLesson(calendar: Calendar = Calendar.getInstance()): DailyKnowledgeItem =
        dailyLessons[dayIndex(calendar) % dailyLessons.size]

    fun formatShareCard(item: DailyKnowledgeItem): String = buildString {
        appendLine("✨ ${item.category} — ${item.title}")
        appendLine()
        appendLine(item.arabicText)
        appendLine()
        appendLine(item.urduTranslation)
        appendLine()
        appendLine(item.englishTranslation)
        appendLine()
        append("Source: ${item.reference}")
        if (item.grading.isNotBlank()) {
            append(" · ${item.grading}")
        }
        appendLine()
        append("Shared via Noor-ul-Hadayah")
    }
}
