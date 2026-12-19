package com.example.data.local

enum class NamazGuideSection(val label: String, val urduLabel: String) {
    PRAYERS("Prayers", "نمازیں"),
    LEARN("Learn", "تربیت"),
    WUDU("Wudu", "وضو و غسل"),
    DUAS("Duas", "مسنون دعائیں"),
    RULES("Rules", "شرائط و مسائل")
}

enum class PrayerPosture {
    TAKBIR,
    QIYAM,
    RUKU,
    QAUMAH,
    SAJDAH,
    JALSAH,
    TASHAHHUD,
    SALAM
}

data class RakatRow(
    val category: String,      // Sunnah Muakkadah, Fard, Sunnah Ghair Muakkadah, Nafl, Wajib (Witr)
    val count: Int,
    val badge: String,         // SM, F, SGM, N, W
    val note: String
)

data class DailyPrayerGuide(
    val id: String,
    val name: String,
    val urduName: String,
    val arabicName: String,
    val timingWindow: String,
    val totalRakats: Int,
    val summaryUrdu: String,
    val rakats: List<RakatRow>,
    val schoolDifference: String,
    val askAiPrompt: String
)

data class NamazLesson(
    val stepNumber: Int,
    val title: String,
    val urduTitle: String,
    val posture: PrayerPosture,
    val arabicRecitation: String,
    val urduPronunciation: String,
    val urduTranslation: String,
    val rakatInstruction: String,
    val schoolNote: String,
    val askAiPrompt: String
)

data class WuduStep(
    val number: Int,
    val title: String,
    val urduTitle: String,
    val classification: String, // Fard / Sunnah / Mustahab
    val instruction: String,
    val urduInstruction: String,
    val repeatCount: String
)

data class NamazRuleGroup(
    val title: String,
    val urduTitle: String,
    val category: String, // Conditions / Invalidators / Makruhat
    val items: List<String>,
    val schoolNote: String
)

data class MasnoonDua(
    val id: String,
    val occasion: String,
    val urduOccasion: String,
    val category: String,
    val arabicText: String,
    val urduPronunciation: String,
    val urduTranslation: String,
    val reference: String
)

data class PrayerCategoryInfo(
    val badge: String,
    val name: String,
    val urduName: String,
    val ruling: String,
    val example: String
)

object NamazGuideCatalog {

    val dailyPrayers: List<DailyPrayerGuide> = listOf(
        DailyPrayerGuide(
            id = "fajr",
            name = "Fajr",
            urduName = "فجر",
            arabicName = "الفجر",
            timingWindow = "True dawn (Subh Sadiq) until just before sunrise",
            totalRakats = 4,
            summaryUrdu = "2 سنتِ مؤکدہ، پھر 2 فرض۔ فجر کی سنتیں بہت تاکید کے ساتھ ہیں، اور فرض کے بعد طلوعِ آفتاب تک نفل نہیں پڑھنی۔",
            rakats = listOf(
                RakatRow("Sunnah Muakkadah", 2, "SM", "Strongly emphasized before Fard"),
                RakatRow("Fard", 2, "F", "Obligatory (recited aloud in congregation / softly alone or aloud)")
            ),
            schoolDifference = "In Hanafi Fiqh, the 2 Sunnah of Fajr are the most emphasized Sunnah Muakkadah. All four schools agree on 2 Fard Rakats.",
            askAiPrompt = "Explain the complete method and Rakat details of Fajr prayer in Hanafi Fiqh."
        ),
        DailyPrayerGuide(
            id = "dhuhr",
            name = "Dhuhr",
            urduName = "ظہر",
            arabicName = "الظهر",
            timingWindow = "After solar noon (Zawal) until Asr begins",
            totalRakats = 12,
            summaryUrdu = "پہلے 4 سنتِ مؤکدہ، پھر 4 فرض، پھر 2 سنتِ مؤکدہ، اور آخر میں 2 نفل۔",
            rakats = listOf(
                RakatRow("Sunnah Muakkadah", 4, "SM", "Prayed in one set of 4 with 1 Salam (Hanafi)"),
                RakatRow("Fard", 4, "F", "Obligatory silent prayer"),
                RakatRow("Sunnah Muakkadah", 2, "SM", "Emphasized after Fard"),
                RakatRow("Nafl", 2, "N", "Optional recommended prayer")
            ),
            schoolDifference = "Hanafi Fiqh prays the 4 pre-Dhuhr Sunnah with one Salam; Shafi'i, Maliki, and Hanbali prefer two sets of 2 Rakats.",
            askAiPrompt = "How should the 4 Sunnah before Dhuhr be prayed according to Hanafi and other schools?"
        ),
        DailyPrayerGuide(
            id = "asr",
            name = "Asr",
            urduName = "عصر",
            arabicName = "العصر",
            timingWindow = "Afternoon shadow length until before sunset",
            totalRakats = 8,
            summaryUrdu = "4 سنتِ غیر مؤکدہ (اختیاری مگر فضیلت والی)، پھر 4 فرض۔ عصر کے فرض کے بعد غروب تک نفل مکروہ ہیں۔",
            rakats = listOf(
                RakatRow("Sunnah Ghair Muakkadah", 4, "SGM", "Recommended (non-emphasized) before Fard"),
                RakatRow("Fard", 4, "F", "Obligatory silent prayer")
            ),
            schoolDifference = "Hanafi (Imam Abu Hanifa) starts Asr when an object's shadow equals twice its length plus noon shadow; Shafi'i/Maliki/Hanbali (and Sahibayn) start at 1× shadow length.",
            askAiPrompt = "What is the difference between Asr prayer start time in Hanafi and Shafi'i schools?"
        ),
        DailyPrayerGuide(
            id = "maghrib",
            name = "Maghrib",
            urduName = "مغرب",
            arabicName = "المغرب",
            timingWindow = "Immediately after sunset until twilight disappears",
            totalRakats = 7,
            summaryUrdu = "پہلے 3 فرض، پھر 2 سنتِ مؤکدہ، اور آخر میں 2 نفل۔",
            rakats = listOf(
                RakatRow("Fard", 3, "F", "Obligatory (first 2 Rakats aloud in congregation)"),
                RakatRow("Sunnah Muakkadah", 2, "SM", "Emphasized after Fard"),
                RakatRow("Nafl", 2, "N", "Optional recommended prayer")
            ),
            schoolDifference = "All four schools agree on 3 Fard and 2 Sunnah after Maghrib. Hanafi discourages delaying Maghrib unnecessarily.",
            askAiPrompt = "Explain the Rakats and timing rules of Maghrib prayer."
        ),
        DailyPrayerGuide(
            id = "isha",
            name = "Isha & Witr",
            urduName = "عشاء اور وتر",
            arabicName = "العشاء والوتر",
            timingWindow = "After twilight disappears until true dawn (Subh Sadiq)",
            totalRakats = 17,
            summaryUrdu = "4 سنتِ غیر مؤکدہ، 4 فرض، 2 سنتِ مؤکدہ، 2 نفل، پھر 3 وتر واجب (مع دعائے قنوت)، اور آخر میں 2 نفل۔",
            rakats = listOf(
                RakatRow("Sunnah Ghair Muakkadah", 4, "SGM", "Recommended before Fard"),
                RakatRow("Fard", 4, "F", "Obligatory (first 2 aloud in congregation)"),
                RakatRow("Sunnah Muakkadah", 2, "SM", "Emphasized after Fard"),
                RakatRow("Nafl", 2, "N", "Optional after Sunnah"),
                RakatRow("Wajib (Witr)", 3, "W", "3 Rakats with Dua-e-Qunoot in 3rd Rakat (Hanafi)"),
                RakatRow("Nafl", 2, "N", "Optional after Witr (sitting or standing)")
            ),
            schoolDifference = "Hanafi classifies 3-Rakat Witr as Wajib (prayed with one Salam and Dua-e-Qunoot before Ruku). Shafi'i, Maliki, and Hanbali classify Witr as Sunnah Muakkadah and commonly pray 2+1 Rakats.",
            askAiPrompt = "What is the method of Witr prayer and Dua-e-Qunoot in Hanafi Fiqh?"
        )
    )

    val duaEQunoot = MasnoonDua(
        id = "dua_qunoot",
        occasion = "Dua-e-Qunoot (Witr Prayer)",
        urduOccasion = "دعائے قنوت (نمازِ وتر)",
        category = "Prayer",
        arabicText = "اللَّهُمَّ إِنَّا نَسْتَعِينُكَ وَنَسْتَغْفِرُكَ وَنُؤْمِنُ بِكَ وَنَتَوَكَّلُ عَلَيْكَ وَنُثْنِي عَلَيْكَ الْخَيْرَ وَنَشْكُرُكَ وَلَا نَكْفُرُكَ وَنَخْلَعُ وَنَتْرُكُ مَنْ يَفْجُرُكَ ۞ اللَّهُمَّ إِيَّاكَ نَعْبُدُ وَلَكَ نُصَلِّي وَنَسْجُدُ وَإِلَيْكَ نَسْعَى وَنَحْفِدُ وَنَرْجُو رَحْمَتَكَ وَنَخْشَى عَذَابَكَ إِنَّ عَذَابَكَ بِالْكُفَّارِ مُلْحَقٌ",
        urduPronunciation = "اللہُمَّ اِنَّا نَسْتَعِیْنُکَ وَ نَسْتَغْفِرُکَ وَ نُؤْمِنُ بِکَ وَ نَتَوَکَّلُ عَلَیْکَ وَ نُثْنِیْ عَلَیْکَ الْخَیْرَ وَ نَشْکُرُکَ وَ لَا نَکْفُرُکَ وَ نَخْلَعُ وَ نَتْرُکُ مَنْ یَّفْجُرُکَ۔ اللہُمَّ اِیَّاکَ نَعْبُدُ وَ لَکَ نُصَلِّیْ وَ نَسْجُدُ وَ اِلَیْکَ نَسْعٰی وَ نَحْفِدُ وَ نَرْجُوْ رَحْمَتَکَ وَ نَخْشٰی عَذَابَکَ اِنَّ عَذَابَکَ بِالْکُفَّارِ مُلْحِقٌ۔",
        urduTranslation = "اے اللہ! بیشک ہم تجھ سے مدد مانگتے ہیں، تجھ سے بخشش طلب کرتے ہیں، تجھ پر ایمان لاتے ہیں، تجھ پر بھروسہ کرتے ہیں، تیری بہترین تعریف کرتے ہیں، تیرا شکر ادا کرتے ہیں اور تیری ناشکری نہیں کرتے۔ جو تیری نافرمانی کرے اسے ہم الگ کر کے چھوڑ دیتے ہیں۔ اے اللہ! ہم تیری ہی عبادت کرتے ہیں، تیرے ہی لیے نماز پڑھتے اور سجدہ کرتے ہیں، تیری ہی طرف دوڑتے اور حاضر ہوتے ہیں، تیری رحمت کے امیدوار ہیں اور تیرے عذاب سے ڈرتے ہیں، بیشک تیرا عذاب کافروں کو پہنچنے والا ہے۔",
        reference = "Musannaf Ibn Abi Shaybah · Reported in Hanafi Witr traditions (alternatively Qunoot of Hasan ibn Ali in Sunan Abi Dawud 1425)"
    )

    val namazLessons: List<NamazLesson> = listOf(
        NamazLesson(
            stepNumber = 1,
            title = "Niyyah & Takbir-e-Tahrima",
            urduTitle = "نیت اور تکبیرِ تحریمہ",
            posture = PrayerPosture.TAKBIR,
            arabicRecitation = "اللَّهُ أَكْبَرُ",
            urduPronunciation = "اللہُ اَکْبَرُ",
            urduTranslation = "اللہ سب سے بڑا ہے۔ (دل میں نماز کی نیت کریں کہ کون سی نماز کتنی رکعت کس طرف رخ کر کے پڑھ رہے ہیں، اور مرد ہاتھ کانوں کی لو تک جبکہ خواتین کندھوں تک اٹھا کر تکبیر کہیں۔)",
            rakatInstruction = "Performed once at the start of every Salah while facing the Qibla with feet comfortably apart.",
            schoolNote = "Hanafi raises hands to earlobes for men and shoulders for women. Shafi'i and Hanbali raise hands between shoulders and ears.",
            askAiPrompt = "How should Niyyah and Takbir-e-Tahrima be performed for men and women?"
        ),
        NamazLesson(
            stepNumber = 2,
            title = "Qiyam — Sana, Al-Fatihah & Surah",
            urduTitle = "قیام — ثناء، سورۃ الفاتحہ اور سورت",
            posture = PrayerPosture.QIYAM,
            arabicRecitation = "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ وَتَبَارَكَ اسْمُكَ وَتَعَالَىٰ جَدُّكَ وَلَا إِلَٰهَ غَيْرُكَ",
            urduPronunciation = "سُبْحَانَکَ اللہُمَّ وَ بِحَمْدِکَ وَ تَبَارَکَ اسْمُکَ وَ تَعَالٰی جَدُّکَ وَ لَا اِلٰہَ غَیْرُکَ — اس کے بعد اعوذ باللہ، بسم اللہ، سورۃ الفاتحہ اور کوئی سورت یا کم از کم 3 چھوٹی آیات پڑھیں۔",
            urduTranslation = "اے اللہ! تو پاک ہے اپنی تعریف کے ساتھ، تیرا نام بابرکت ہے، تیری شان بلند ہے اور تیرے سوا کوئی معبود نہیں۔",
            rakatInstruction = "In Fard prayers, recite Surah Al-Fatihah + additional Surah in Rakats 1 & 2, and only Al-Fatihah in Rakats 3 & 4. In Sunnah/Nafl/Witr, recite both in every Rakat.",
            schoolNote = "Hanafi places hands below the navel (men) and on the chest (women), reciting Sana silently and saying 'Ameen' softly.",
            askAiPrompt = "What is recited during Qiyam in each Rakat of a 4-Rakat Fard prayer?"
        ),
        NamazLesson(
            stepNumber = 3,
            title = "Ruku (Bowing)",
            urduTitle = "رکوع",
            posture = PrayerPosture.RUKU,
            arabicRecitation = "سُبْحَانَ رَبِّيَ الْعَظِيمِ (×٣)",
            urduPronunciation = "سُبْحَانَ رَبِّیَ الْعَظِیْمِ (کم از کم 3 مرتبہ)",
            urduTranslation = "پاک ہے میرا رب جو بڑی عظمت والا ہے۔ (کمر سیدھی رکھیں، دونوں ہاتھ گھٹنوں پر مضبوط رکھیں، اور نگاہ پاؤں کی طرف رکھیں۔)",
            rakatInstruction = "Say 'Allahu Akbar' while bowing down, pause with calmness (tuma'ninah), and recite at least 3 odd times.",
            schoolNote = "All four schools require stillness (tuma'ninah) in Ruku; reciting the tasbih 3 times is Sunnah.",
            askAiPrompt = "What are the correct posture and Sunnahs of Ruku in Salah?"
        ),
        NamazLesson(
            stepNumber = 4,
            title = "Qaumah (Standing After Ruku)",
            urduTitle = "قومہ (رکوع سے کھڑے ہونا)",
            posture = PrayerPosture.QAUMAH,
            arabicRecitation = "سَمِعَ اللَّهُ لِمَنْ حَمِدَهُ ۞ رَبَّنَا وَلَكَ الْحَمْدُ",
            urduPronunciation = "سَمِعَ اللہُ لِمَنْ حَمِدَہٗ — رَبَّنَا وَ لَکَ الْحَمْدُ",
            urduTranslation = "اللہ نے اس کی سن لی جس نے اس کی تعریف کی۔ اے ہمارے رب! سب تعریفیں تیرے ہی لیے ہیں۔",
            rakatInstruction = "Stand upright calmly with arms at sides before going down for Sajdah.",
            schoolNote = "In Hanafi congregation, the Imam says 'Sami Allahu liman hamidah', followers say 'Rabbana lakal hamd', and praying alone one says both.",
            askAiPrompt = "What should Imam, follower, and solo worshipper recite in Qaumah?"
        ),
        NamazLesson(
            stepNumber = 5,
            title = "Sajdah (Prostration)",
            urduTitle = "سجدہ (دو سجدے)",
            posture = PrayerPosture.SAJDAH,
            arabicRecitation = "سُبْحَانَ رَبِّيَ الْأَعْلَىٰ (×٣)",
            urduPronunciation = "سُبْحَانَ رَبِّیَ الْاَعْلٰی (کم از کم 3 مرتبہ)",
            urduTranslation = "پاک ہے میرا رب جو سب سے بلند ہے۔ (پیشانی اور ناک دونوں زمین پر ٹیکیں، ہتھیلیاں کانوں کے قریب رکھیں، اور پاؤں کی انگلیاں قبلہ رخ رکھیں۔)",
            rakatInstruction = "Perform two Sajdahs in every Rakat. In Hanafi Fiqh, knees touch the ground first, then hands, then nose and forehead.",
            schoolNote = "All four schools emphasize the 7 points of prostration (forehead/nose, both palms, both knees, toes of both feet).",
            askAiPrompt = "What are the seven limbs of Sajdah and the proper Hanafi order of going down?"
        ),
        NamazLesson(
            stepNumber = 6,
            title = "Jalsah (Sitting Between Prostrations)",
            urduTitle = "جلسہ (دو سجدوں کے درمیان بیٹھنا)",
            posture = PrayerPosture.JALSAH,
            arabicRecitation = "رَبِّ اغْفِرْ لِي وَارْحَمْنِي",
            urduPronunciation = "رَبِّ اغْفِرْ لِیْ وَ ارْحَمْنِیْ (یا ایک مرتبہ اطمینان سے بیٹھنا)",
            urduTranslation = "اے میرے رب! مجھے بخش دے اور مجھ پر رحم فرما۔",
            rakatInstruction = "Sit upright calmly between the first and second Sajdah before saying 'Allahu Akbar' for the second Sajdah.",
            schoolNote = "Maintaining calmness in Jalsah is Wajib in Hanafi Fiqh and Fard in Shafi'i, Maliki, and Hanbali schools.",
            askAiPrompt = "What Dua can be recited during Jalsah between the two Sajdahs?"
        ),
        NamazLesson(
            stepNumber = 7,
            title = "Qa'dah — Tashahhud, Durood & Dua",
            urduTitle = "قعدہ — تشہد، درود ابراہیم اور دعا",
            posture = PrayerPosture.TASHAHHUD,
            arabicRecitation = "التَّحِيَّاتُ لِلَّهِ وَالصَّلَوَاتُ وَالطَّيِّبَاتُ السَّلَامُ عَلَيْكَ أَيُّهَا النَّبِيُّ وَرَحْمَةُ اللَّهِ وَبَرَكَاتُهُ السَّلَامُ عَلَيْنَا وَعَلَىٰ عِبَادِ اللَّهِ الصَّالِحِينَ أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
            urduPronunciation = "اَلتَّحِیَّاتُ لِلّٰہِ وَ الصَّلَوٰاتُ وَ الطَّیِّبَاتُ، اَلسَّلَامُ عَلَیْکَ اَیُّہَا النَّبِیُّ وَ رَحْمَۃُ اللہِ وَ بَرَکَاتُہٗ، اَلسَّلَامُ عَلَیْنَا وَ عَلٰی عِبَادِ اللہِ الصّٰلِحِیْنَ، اَشْہَدُ اَنْ لَّا اِلٰہَ اِلَّا اللہُ وَ اَشْہَدُ اَنَّ مُحَمَّدًا عَبْدُہٗ وَ رَسُوْلُہٗ۔ (آخری قعدہ میں اس کے بعد درودِ ابراہیم اور دعا ماثورہ پڑھیں۔)",
            urduTranslation = "تمام زبانی، بدنی اور مالی عبادتیں اللہ ہی کے لیے ہیں۔ اے نبی! آپ پر سلامتی اور اللہ کی رحمت اور برکتیں ہوں۔ سلامتی ہو ہم پر اور اللہ کے نیک بندوں پر۔ میں گواہی دیتا ہوں کہ اللہ کے سوا کوئی معبود نہیں اور محمد ﷺ اس کے بندے اور رسول ہیں۔",
            rakatInstruction = "In 3 or 4 Rakat prayers, read only Tashahhud in the middle sitting (Qa'dah Ula). In the final sitting (Qa'dah Akhirah), add Durood Ibrahim and a Quranic/Masnoon Dua.",
            schoolNote = "During Tashahhud, Hanafi raises the right index finger at 'La ilaha' and lowers it at 'illallah'; other schools keep it raised/moving slightly.",
            askAiPrompt = "What is the full Durood Ibrahim and Dua Masoora recited in the final sitting of Salah?"
        ),
        NamazLesson(
            stepNumber = 8,
            title = "Salam (Concluding Prayer)",
            urduTitle = "سلام پھیرنا (نماز کا اختتام)",
            posture = PrayerPosture.SALAM,
            arabicRecitation = "السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ",
            urduPronunciation = "اَلسَّلَامُ عَلَیْکُمْ وَ رَحْمَۃُ اللہِ (پہلے دائیں طرف، پھر بائیں طرف چہرہ پھیر کر)",
            urduTranslation = "تم پر سلامتی اور اللہ کی رحمت ہو۔ (فرشتوں اور نمازیوں کی نیت کے ساتھ سلام پھیریں۔)",
            rakatInstruction = "Turn head to the right shoulder and say Salam, then to the left shoulder and say Salam. Follow with Istighfar (3×) and Tasbih Fatimah.",
            schoolNote = "All four schools conclude Salah with Salam. Hanafi treats exiting with the word 'Salam' as Wajib; Shafi'i and Hanbali treat the first Salam as Fard.",
            askAiPrompt = "What Sunnah Azkar and Tasbih should be recited immediately after Salam?"
        )
    )

    val wuduSteps: List<WuduStep> = listOf(
        WuduStep(1, "Intention & Bismillah", "نیت اور بسم اللہ", "Sunnah", "Make intention of Wudu for Salah and say Bismillah-ir-Rahman-ir-Rahim.", "وضو کی نیت کریں اور بسم اللہ پڑھیں۔", "1×"),
        WuduStep(2, "Wash Both Hands", "دونوں ہاتھ کلائیوں تک دھونا", "Sunnah", "Wash both hands thoroughly up to the wrists including between fingers.", "دونوں ہاتھ گٹوں سمیت اچھی طرح دھوئیں اور انگلیوں کا خلال کریں۔", "3×"),
        WuduStep(3, "Rinse Mouth (Madmadah)", "کلی کرنا", "Sunnah", "Rinse the mouth properly with water (use Miswak if available).", "اچھی طرح تین بار کلی کریں، مسواک سنت ہے۔", "3×"),
        WuduStep(4, "Clean Nose (Istinshaq)", "ناک میں پانی ڈالنا", "Sunnah", "Sniff water gently into the nostrils and clean with the left hand.", "نرمی سے ناک میں پانی ڈالیں اور بائیں ہاتھ سے صاف کریں۔", "3×"),
        WuduStep(5, "Wash Complete Face", "پورا چہرہ دھونا", "Fard", "Wash from hairline to below the chin, and earlobe to earlobe.", "پیشانی کے بالوں سے ٹھوڑی کے نیچے تک اور ایک کان کی لو سے دوسرے کان تک مکمل چہرہ دھوئیں۔", "3×"),
        WuduStep(6, "Wash Both Arms & Elbows", "دونوں بازو کہنیوں سمیت دھونا", "Fard", "Wash the right arm first, then the left, including the elbows completely.", "پہلے دایاں اور پھر بایاں بازو کہنیوں سمیت اچھی طرح دھوئیں۔", "3×"),
        WuduStep(7, "Wipe Head (Masah)", "سر کا مسح کرنا", "Fard", "Wipe a quarter of the head (Hanafi Fard) or entire head (Sunnah) with wet hands.", "گیلے ہاتھوں سے سر کا مسح کریں (حنفی میں چوتھائی فرض، پورا سر سنت) اور کانوں/گردن کا مسح کریں۔", "1×"),
        WuduStep(8, "Wash Both Feet & Ankles", "دونوں پاؤں ٹخنوں سمیت دھونا", "Fard", "Wash the right foot then the left up to and above the ankles, including between toes.", "پہلے دایاں پھر بایاں پاؤں ٹخنوں سمیت دھوئیں اور انگلیوں کا خلال کریں۔", "3×")
    )

    val ghuslFardList: List<String> = listOf(
        "1. Rinse the mouth thoroughly (Madmadah) — ensuring water reaches all areas.",
        "2. Rinse the inside of the nose (Istinshaq) up to the soft bone.",
        "3. Pour water over the entire body so that not even a hair-width remains dry."
    )

    val wuduInvalidators: List<String> = listOf(
        "Anything exiting from the private parts (urine, stool, wind, etc.).",
        "Blood or pus flowing beyond the wound site (Hanafi Fiqh).",
        "Mouthful vomiting (Hanafi Fiqh).",
        "Deep sleep while lying down or leaning completely against a support.",
        "Fainting, insanity, or intoxication.",
        "Audible laughter (Qahqahah) during a Ruku/Sajdah prayer (breaks both Salah and Wudu in Hanafi Fiqh)."
    )

    val prayerCategories: List<PrayerCategoryInfo> = listOf(
        PrayerCategoryInfo("F", "Fard (Obligatory)", "فرض", "Strictly obligatory by decisive evidence; omitting without excuse is a major sin.", "Fajr 2, Dhuhr 4, Asr 4, Maghrib 3, Isha 4"),
        PrayerCategoryInfo("W", "Wajib (Required)", "واجب", "Required in Hanafi Fiqh (slightly below Fard); must be performed and repeated if missed.", "Isha Witr 3 Rakats (with Dua-e-Qunoot)"),
        PrayerCategoryInfo("SM", "Sunnah Muakkadah", "سنتِ مؤکدہ", "Regularly practiced and strongly emphasized by the Prophet ﷺ.", "2 before Fajr, 4 before & 2 after Dhuhr, 2 after Maghrib, 2 after Isha"),
        PrayerCategoryInfo("SGM", "Sunnah Ghair Muakkadah", "سنتِ غیر مؤکدہ", "Encouraged prayers occasionally left by the Prophet ﷺ for extra reward.", "4 before Asr, 4 before Isha"),
        PrayerCategoryInfo("N", "Nafl (Optional)", "نفل", "Voluntary prayers offering immense spiritual closeness and reward.", "2 after Dhuhr, 2 after Maghrib, 2+2 in Isha, Tahajjud, Ishraq")
    )

    val essentialPrayerRecitations: List<MasnoonDua> = listOf(
        MasnoonDua(
            "surah_fatihah", "Surah Al-Fatihah (In Qiyam)", "سورۃ الفاتحہ (قیام میں)", "Prayer Recitation",
            "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۞ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ ۞ الرَّحْمَٰنِ الرَّحِيمِ ۞ مَالِكِ يَوْمِ الدِّينِ ۞ إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ ۞ اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ ۞ صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
            "بِسْمِ اللہِ الرَّحْمٰنِ الرَّحِیْمِ۔ اَلْحَمْدُ لِلّٰہِ رَبِّ الْعٰلَمِیْنَ۔ اَلرَّحْمٰنِ الرَّحِیْمِ۔ مٰلِکِ یَوْمِ الدِّیْنِ۔ اِیَّاکَ نَعْبُدُ وَ اِیَّاکَ نَسْتَعِیْنُ۔ اِہْدِنَا الصِّرَاطَ الْمُسْتَقِیْمَ۔ صِرَاطَ الَّذِیْنَ اَنْعَمْتَ عَلَیْہِمْ غَیْرِ الْمَغْضُوْبِ عَلَیْہِمْ وَ لَا الضَّالِّیْنَ۔ (آمین)",
            "شروع اللہ کے نام سے جو بڑا مہربان نہایت رحم والا ہے۔ سب تعریفیں اللہ کے لیے ہیں جو تمام جہانوں کا رب ہے، بڑا مہربان نہایت رحم والا، بدلے کے دن کا مالک۔ ہم تیری ہی عبادت کرتے ہیں اور تجھ ہی سے مدد مانگتے ہیں۔ ہمیں سیدھا راستہ دکھا، ان لوگوں کا راستہ جن پر تو نے انعام کیا، نہ ان کا جن پر غضب ہوا اور نہ گمراہوں کا۔",
            "Quran 1:1–7 · Recited in every Rakat (silent/aloud per prayer)"
        ),
        MasnoonDua(
            "surah_ikhlas", "Additional Surah — Al-Ikhlas", "اضافی سورت — سورۃ الاخلاص", "Prayer Recitation",
            "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۞ قُلْ هُوَ اللَّهُ أَحَدٌ ۞ اللَّهُ الصَّمَدُ ۞ لَمْ يَلِدْ وَلَمْ يُولَدْ ۞ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ",
            "قُلْ ہُوَ اللہُ اَحَدٌ۔ اَللہُ الصَّمَدُ۔ لَمْ یَلِدْ وَ لَمْ یُوْلَدْ۔ وَ لَمْ یَکُنْ لَّہٗ کُفُوًا اَحَدٌ۔",
            "کہہ دیجیے وہ اللہ ایک ہے۔ اللہ بے نیاز ہے۔ نہ اس نے کسی کو جنا اور نہ وہ کسی سے جنا گیا، اور اس کا کوئی ہمسر نہیں ہے۔",
            "Quran 112:1–4 · Example Surah recited after Al-Fatihah"
        ),
        MasnoonDua(
            "durood_ibrahim", "Durood-e-Ibrahim (In Final Qa'dah)", "درودِ ابراہیم (آخری قعدہ میں)", "Prayer Recitation",
            "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ ۞ اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا بَارَكْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ",
            "اَللّٰہُمَّ صَلِّ عَلٰی مُحَمَّدٍ وَّ عَلٰی اٰلِ مُحَمَّدٍ کَمَا صَلَّیْتَ عَلٰی اِبْرٰہِیْمَ وَ عَلٰی اٰلِ اِبْرٰہِیْمَ اِنَّکَ حَمِیْدٌ مَّجِیْدٌ۔ اَللّٰہُمَّ بَارِکْ عَلٰی مُحَمَّدٍ وَّ عَلٰی اٰلِ مُحَمَّدٍ کَمَا بَارَکْتَ عَلٰی اِبْرٰہِیْمَ وَ عَلٰی اٰلِ اِبْرٰہِیْمَ اِنَّکَ حَمِیْدٌ مَّجِیْدٌ۔",
            "اے اللہ! رحمت نازل فرما محمد ﷺ پر اور آپ کی آل پر جیسے تو نے رحمت نازل فرمائی ابراہیم علیہ السلام اور ان کی آل پر، بیشک تو بڑی تعریف والا اور بزرگی والا ہے۔ اے اللہ! برکت نازل فرما محمد ﷺ اور آپ کی آل پر جیسے تو نے برکت نازل فرمائی ابراہیم علیہ السلام اور ان کی آل پر، بیشک تو بڑی تعریف والا اور بزرگی والا ہے۔",
            "Sahih al-Bukhari 3370"
        ),
        MasnoonDua(
            "dua_masoora", "Dua Masoora (Before Salam)", "دعا ماثورہ (سلام سے پہلے)", "Prayer Recitation",
            "اللَّهُمَّ إِنِّي ظَلَمْتُ نَفْسِي ظُلْمًا كَثِيرًا وَلَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ فَاغْفِرْ لِي مَغْفِرَةً مِنْ عِنْدِكَ وَارْحَمْنِي إِنَّكَ أَنْتَ الْغَفُورُ الرَّحِيمُ",
            "اَللّٰہُمَّ اِنِّیْ ظَلَمْتُ نَفْسِیْ ظُلْمًا کَثِیْرًا وَّ لَا یَغْفِرُ الذُّنُوْبَ اِلَّا اَنْتَ فَاغْفِرْ لِیْ مَغْفِرَۃً مِّنْ عِنْدِکَ وَ ارْحَمْنِیْ اِنَّکَ اَنْتَ الْغَفُوْرُ الرَّحِیْمُ۔",
            "اے اللہ! بیشک میں نے اپنی جان پر بہت ظلم کیا اور تیرے سوا کوئی گناہوں کو بخشنے والا نہیں، پس مجھے اپنے خاص فضل سے بخش دے اور مجھ پر رحم فرما، بیشک تو بڑا بخشنے والا اور نہایت رحم کرنے والا ہے۔",
            "Sahih al-Bukhari 834"
        )
    )

    val namazRuleGroups: List<NamazRuleGroup> = listOf(
        NamazRuleGroup(
            title = "Conditions of Salah (Shara'it)",
            urduTitle = "نماز کی شرائط",
            category = "Conditions",
            items = listOf(
                "Purification of body (Taharah) from major & minor impurities (Wudu/Ghusl).",
                "Purification of clothing and place of prayer.",
                "Proper covering of Awrah (Satr-e-Awrah).",
                "Facing the Qibla accurately.",
                "Entering of the prescribed prayer time.",
                "Sincere intention (Niyyah) in the heart."
            ),
            schoolNote = "These six conditions precede Salah in Hanafi Fiqh and must be met before saying Takbir-e-Tahrima."
        ),
        NamazRuleGroup(
            title = "Acts That Invalidate Salah (Mufsidat)",
            urduTitle = "نماز توڑنے والی چیزیں",
            category = "Invalidators",
            items = listOf(
                "Speaking worldly words intentionally or by mistake (Hanafi).",
                "Eating or drinking anything during Salah.",
                "Excessive unrelated movement (Amal-e-Kathir).",
                "Turning the chest intentionally away from the Qibla.",
                "Breaking Wudu during Salah.",
                "Audible laughter (Qahqahah — breaks both Salah and Wudu in Hanafi Fiqh)."
            ),
            schoolNote = "In Shafi'i/Maliki/Hanbali schools, audible laughter breaks Salah only (not Wudu); Hanafi Fiqh rules it breaks both."
        ),
        NamazRuleGroup(
            title = "Disliked Acts in Salah (Makruhat)",
            urduTitle = "مکروہاتِ نماز",
            category = "Makruhat",
            items = listOf(
                "Looking around unnecessarily or closing eyes without need.",
                "Playing with clothing, hair, beard, or cracking fingers.",
                "Praying with folded/rolled sleeves carelessly (Kaff-e-Thawb).",
                "Praying while urgently needing the restroom.",
                "Placing elbows flat on the ground during Sajdah (for men).",
                "Hurrying without calmness in Ruku, Qaumah, Sajdah, or Jalsah."
            ),
            schoolNote = "Avoiding Makruhat preserves the spiritual beauty and reward (Khushu) of every prayer."
        )
    )

    val masnoonDuas: List<MasnoonDua> = listOf(
        MasnoonDua(
            "wake_up", "Waking Up", "نیند سے جاگنے کی دعا", "Morning & Night",
            "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            "اَلْحَمْدُ لِلّٰہِ الَّذِیْ اَحْیَانَا بَعْدَ مَا اَمَاتَنَا وَ اِلَیْہِ النُّشُوْرُ",
            "تمام تعریفیں اللہ کے لیے ہیں جس نے ہمیں موت (نیند) کے بعد زندگی عطا کی اور اسی کی طرف لوٹ کر جانا ہے۔",
            "Sahih al-Bukhari 6312"
        ),
        MasnoonDua(
            "sleep", "Before Sleeping", "سونے سے پہلے کی دعا", "Morning & Night",
            "اللَّهُمَّ بِاسْمِكَ أَمُوتُ وَأَحْيَا",
            "اَللّٰہُمَّ بِاسْمِکَ اَمُوْتُ وَ اَحْیَا",
            "اے اللہ! میں تیرے نام کے ساتھ مرتا (سوتا) ہوں اور جیتا (جاگتا) ہوں۔",
            "Sahih al-Bukhari 6324"
        ),
        MasnoonDua(
            "drink_water", "Drinking Water", "پانی پینے کی دعا اور سنت", "Food & Drink",
            "بِسْمِ اللَّهِ ۞ (اور بعد میں) الْحَمْدُ لِلَّهِ",
            "شروع میں بِسْمِ اللہِ پڑھیں، بیٹھ کر تین سانس میں پئیں، اور بعد میں اَلْحَمْدُ لِلّٰہِ کہیں۔",
            "اللہ کے نام سے شروع، تمام تعریفیں اللہ کے لیے ہیں جس نے اپنی رحمت سے میٹھا پانی پلایا۔",
            "Sahih Muslim 2028"
        ),
        MasnoonDua(
            "drink_milk", "After Drinking Milk", "دودھ پینے کے بعد کی دعا", "Food & Drink",
            "اللَّهُمَّ بَارِكْ لَنَا فِيهِ وَزِدْنَا مِنْهُ",
            "اَللّٰہُمَّ بَارِکْ لَنَا فِیْہِ وَ زِدْنَا مِنْہُ",
            "اے اللہ! ہمارے لیے اس میں برکت عطا فرما اور ہمیں اس سے اور زیادہ عطا فرما۔",
            "Jami` at-Tirmidhi 3455"
        ),
        MasnoonDua(
            "before_eating", "Before Eating", "کھانا کھانے سے پہلے کی دعا", "Food & Drink",
            "بِسْمِ اللَّهِ وَعَلَى بَرَكَةِ اللَّهِ",
            "بِسْمِ اللہِ وَ عَلٰی بَرَکَۃِ اللہِ (بھول جائیں تو: بِسْمِ اللہِ اَوَّلَہٗ وَ اٰخِرَہٗ)",
            "اللہ کے نام سے اور اللہ کی برکت پر (کھانا شروع کرتا ہوں)۔",
            "Sahih al-Bukhari 5376 · Abu Dawud 3767"
        ),
        MasnoonDua(
            "after_eating", "After Eating", "کھانا کھانے کے بعد کی دعا", "Food & Drink",
            "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنَا وَسَقَانَا وَجَعَلَنَا مُسْلِمِينَ",
            "اَلْحَمْدُ لِلّٰہِ الَّذِیْ اَطْعَمَنَا وَ سَقَانَا وَ جَعَلَنَا مُسْلِمِیْنَ",
            "تمام تعریفیں اللہ کے لیے ہیں جس نے ہمیں کھلایا، پلایا اور ہمیں مسلمان بنایا۔",
            "Jami` at-Tirmidhi 3457"
        ),
        MasnoonDua(
            "enter_bathroom", "Entering Bathroom", "بیت الخلاء میں داخل ہونے کی دعا", "Daily Life",
            "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْخُبُثِ وَالْخَبَائِثِ",
            "اَللّٰہُمَّ اِنِّیْ اَعُوْذُ بِکَ مِنَ الْخُبُثِ وَ الْخَبَائِثِ",
            "اے اللہ! میں ناپاک جنوں اور جنیوں سے تیری پناہ مانگتا ہوں۔",
            "Sahih al-Bukhari 142"
        ),
        MasnoonDua(
            "leave_bathroom", "Leaving Bathroom", "بیت الخلاء سے نکلنے کی دعا", "Daily Life",
            "غُفْرَانَكَ",
            "غُفْرَانَکَ",
            "اے اللہ! میں تجھ سے بخشش طلب کرتا ہوں۔",
            "Sunan Abi Dawud 30"
        ),
        MasnoonDua(
            "enter_house", "Entering the House", "گھر میں داخل ہونے کی دعا", "Home & Mosque",
            "بِسْمِ اللَّهِ وَلَجْنَا وَبِسْمِ اللَّهِ خَرَجْنَا وَعَلَى رَبِّنَا تَوَكَّلْنَا",
            "بِسْمِ اللہِ وَلَجْنَا وَ بِسْمِ اللہِ خَرَجْنَا وَ عَلٰی رَبِّنَا تَوَکَّلْنَا (اور گھر والوں کو سلام کریں)",
            "اللہ کے نام سے ہم داخل ہوئے، اللہ کے نام سے ہم نکلے اور اپنے رب پر ہم نے بھروسہ کیا۔",
            "Sunan Abi Dawud 5096"
        ),
        MasnoonDua(
            "leave_house", "Leaving the House", "گھر سے نکلنے کی دعا", "Home & Mosque",
            "بِسْمِ اللَّهِ تَوَكَّلْتُ عَلَى اللَّهِ وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            "بِسْمِ اللہِ تَوَکَّلْتُ عَلَی اللہِ وَ لَا حَوْلَ وَ لَا قُوَّۃَ اِلَّا بِاللہِ",
            "اللہ کے نام سے، میں نے اللہ پر بھروسہ کیا، گناہ سے بچنے اور نیکی کرنے کی طاقت صرف اللہ ہی کی توفیق سے ہے۔",
            "Sunan Abi Dawud 5095"
        ),
        MasnoonDua(
            "enter_mosque", "Entering the Mosque", "مسجد میں داخل ہونے کی دعا", "Home & Mosque",
            "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
            "اَللّٰہُمَّ افْتَحْ لِیْ اَبْوَابَ رَحْمَتِکَ (پہلے دایاں پاؤں رکھیں)",
            "اے اللہ! میرے لیے اپنی رحمت کے دروازے کھول دے۔",
            "Sahih Muslim 713"
        ),
        MasnoonDua(
            "leave_mosque", "Leaving the Mosque", "مسجد سے نکلنے کی دعا", "Home & Mosque",
            "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ",
            "اَللّٰہُمَّ اِنِّیْ اَسْاَلُکَ مِنْ فَضْلِکَ (پہلے بایاں پاؤں رکھیں)",
            "اے اللہ! بیشک میں تجھ سے تیرے فضل کا سوال کرتا ہوں۔",
            "Sahih Muslim 713"
        ),
        MasnoonDua(
            "wearing_clothes", "Wearing Clothes", "کپڑے پہننے کی دعا", "Daily Life",
            "الْحَمْدُ لِلَّهِ الَّذِي كَسَانِي هَذَا وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ",
            "اَلْحَمْدُ لِلّٰہِ الَّذِیْ کَسَانِیْ ہٰذَا وَ رَزَقَنِیْہِ مِنْ غَیْرِ حَوْلٍ مِّنِّیْ وَ لَا قُوَّۃٍ",
            "تمام تعریفیں اللہ کے لیے ہیں جس نے مجھے یہ لباس پہنایا اور میری کسی طاقت و قوت کے بغیر عطا فرمایا۔",
            "Sunan Abi Dawud 4023"
        ),
        MasnoonDua(
            "travelling", "Travelling Dua", "سفر کی دعا", "Daily Life",
            "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَىٰ رَبِّنَا لَمُنقَلِبُونَ",
            "سُبْحَانَ الَّذِیْ سَخَّرَ لَنَا ہٰذَا وَ مَا کُنَّا لَہٗ مُقْرِنِیْنَ وَ اِنَّا اِلٰی رَبِّنَا لَمُنْقَلِبُوْنَ",
            "پاک ہے وہ ذات جس نے ہمارے لیے یہ سواری مسخر کی، ہم اس کے قابل نہ تھے، اور بیشک ہم اپنے رب کی طرف لوٹنے والے ہیں۔",
            "Surah Az-Zukhruf 43:13–14 · Sahih Muslim 1342"
        ),
        MasnoonDua(
            "morning_evening_azkar", "Morning & Evening Protection", "صبح و شام کے اذکار", "Azkar & Protection",
            "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ (×٣)",
            "بِسْمِ اللہِ الَّذِیْ لَا یَضُرُّ مَعَ اسْمِہٖ شَیْءٌ فِی الْاَرْضِ وَ لَا فِی السَّمَاءِ وَ ہُوَ السَّمِیْعُ الْعَلِیْمُ (3 مرتبہ)",
            "اللہ کے نام سے جس کے نام کے ساتھ زمین و آسمان کی کوئی چیز نقصان نہیں پہنچا سکتی اور وہ خوب سننے والا، جاننے والا ہے۔",
            "Jami` at-Tirmidhi 3388"
        ),
        MasnoonDua(
            "parents_dua", "Dua for Parents", "والدین کے لیے دعا", "Family & Mercy",
            "رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            "رَبِّ ارْحَمْہُمَا کَمَا رَبَّیَانِیْ صَغِیْرًا",
            "اے میرے رب! ان دونوں (ماں باپ) پر رحم فرما جیسا کہ انہوں نے مجھے بچپن میں محبت سے پالا۔",
            "Surah Al-Isra 17:24"
        ),
        MasnoonDua(
            "forgiveness_dua", "Forgiveness (Istighfar)", "مغفرت اور توبہ کی دعا", "Mercy & Protection",
            "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ الَّذِي لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ وَأَتُوبُ إِلَيْهِ",
            "اَسْتَغْفِرُ اللہَ الْعَظِیْمَ الَّذِیْ لَا اِلٰہَ اِلَّا ہُوَ الْحَیُّ الْقَیُّوْمُ وَ اَتُوْبُ اِلَیْہِ",
            "میں اللہ عظیم سے بخشش مانگتا ہوں جس کے سوا کوئی معبود نہیں، جو زندہ اور سب کا تھامنے والا ہے، اور میں اسی کی طرف توبہ کرتا ہوں۔",
            "Jami` at-Tirmidhi 3577"
        ),
        MasnoonDua(
            "after_salah", "Dua After Salah", "نماز کے بعد کی مسنون دعا", "Prayer",
            "اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
            "اَللّٰہُمَّ اَنْتَ السَّلَامُ وَ مِنْکَ السَّلَامُ تَبَارَکْتَ یَا ذَا الْجَلَالِ وَ الْاِکْرَامِ (پھر آیۃ الکرسی اور تسبیح فاطمہ)",
            "اے اللہ! تو سلامتی والا ہے اور سلامتی تجھی سے ہے، تو بڑی برکت والا ہے اے عزت اور بزرگی والے۔",
            "Sahih Muslim 591"
        )
    )
}
