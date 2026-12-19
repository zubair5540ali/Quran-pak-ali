package com.example.data.local

import com.example.data.model.CityLocation
import com.example.data.model.DhikrPhrase
import com.example.data.model.HadithBook
import com.example.data.model.HadithChapter
import com.example.data.model.HadithItem
import com.example.data.model.TermsSection
import com.example.ui.theme.BookAbuDawood
import com.example.ui.theme.BookBukhari
import com.example.ui.theme.BookDehlawi
import com.example.ui.theme.BookIbnMajah
import com.example.ui.theme.BookMuslim
import com.example.ui.theme.BookMuwatta
import com.example.ui.theme.BookNasai
import com.example.ui.theme.BookNawawi
import com.example.ui.theme.BookTirmidhi
import com.example.ui.theme.GoldPrimary

object IslamicLibraryCatalog {

    val cities: List<CityLocation> = listOf(
        CityLocation("raiwind", "Raiwind", "Pakistan", 31.2489, 74.2139, 5.0, 1, "Asia/Karachi"),
        CityLocation("lahore", "Lahore", "Pakistan", 31.5204, 74.3587, 5.0, 1, "Asia/Karachi"),
        CityLocation("karachi", "Karachi", "Pakistan", 24.8607, 67.0011, 5.0, 1, "Asia/Karachi"),
        CityLocation("islamabad", "Islamabad", "Pakistan", 33.6844, 73.0479, 5.0, 1, "Asia/Karachi"),
        CityLocation("rawalpindi", "Rawalpindi", "Pakistan", 33.5651, 73.0169, 5.0, 1, "Asia/Karachi"),
        CityLocation("faisalabad", "Faisalabad", "Pakistan", 31.4504, 73.1350, 5.0, 1, "Asia/Karachi"),
        CityLocation("multan", "Multan", "Pakistan", 30.1575, 71.5249, 5.0, 1, "Asia/Karachi"),
        CityLocation("peshawar", "Peshawar", "Pakistan", 34.0151, 71.5249, 5.0, 1, "Asia/Karachi"),
        CityLocation("makkah", "Makkah", "Saudi Arabia", 21.4225, 39.8262, 3.0, 4, "Asia/Riyadh"),
        CityLocation("madinah", "Madinah", "Saudi Arabia", 24.4672, 39.6112, 3.0, 4, "Asia/Riyadh"),
        CityLocation("dubai", "Dubai", "UAE", 25.2048, 55.2708, 4.0, 3, "Asia/Dubai"),
        CityLocation("cairo", "Cairo", "Egypt", 30.0444, 31.2357, 2.0, 3, "Africa/Cairo"),
        CityLocation("istanbul", "Istanbul", "Turkey", 41.0082, 28.9784, 3.0, 3, "Europe/Istanbul"),
        CityLocation("london", "London", "United Kingdom", 51.5074, -0.1278, 0.0, 3, "Europe/London"),
        CityLocation("new_york", "New York", "USA", 40.7128, -74.0060, -5.0, 2, "America/New_York"),
        CityLocation("kuala_lumpur", "Kuala Lumpur", "Malaysia", 3.1390, 101.6869, 8.0, 3, "Asia/Kuala_Lumpur")
    )

    val dhikrPhrases: List<DhikrPhrase> = listOf(
        DhikrPhrase("subhanallah", "SubhanAllah", "سُبْحَانَ اللَّهِ", "Glory be to Allah", 33),
        DhikrPhrase("alhamdulillah", "Alhamdulillah", "الْحَمْدُ لِلَّهِ", "All praise is due to Allah", 33),
        DhikrPhrase("allahuakbar", "Allahu Akbar", "اللَّهُ أَكْبَرُ", "Allah is the Greatest", 34),
        DhikrPhrase("astaghfirullah", "Astaghfirullah", "أَسْتَغْفِرُ اللَّهَ", "I seek forgiveness from Allah", 100),
        DhikrPhrase("durood", "Salawat", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ", "Peace and blessings upon Muhammad ﷺ", 100)
    )

    val hadithBooks: List<HadithBook> = listOf(
        HadithBook(
            id = "bukhari",
            title = "Sahih al-Bukhari",
            arabicTitle = "صحيح البخاري",
            author = "Muhammad al-Bukhari",
            badge = "SAHIH",
            chaptersCount = 97,
            hadithCount = 7563,
            coverColor = BookBukhari,
            accentGold = GoldPrimary,
            urduTitle = "صحیح البخاری",
            apiSlug = "bukhari",
            hasUrduEdition = true,
            isCompleteOfflineBundle = false,
            chapters = listOf(
                HadithChapter(
                    1, "Revelation", "بدء الوحي", "Hadith 1 – 7", 7,
                    listOf(
                        HadithItem(
                            "1", "bukhari", "Narrated 'Umar bin Al-Khattab (RA)",
                            "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
                            "I heard Allah's Messenger (ﷺ) saying: \"The reward of deeds depends upon the intentions and every person will get the reward according to what he has intended.\"",
                            "Sahih"
                        ),
                        HadithItem(
                            "2", "bukhari", "Narrated 'Aisha (RA)",
                            "يَأْتِينِي أَحْيَانًا مِثْلَ صَلْصَلَةِ الْجَرَسِ وَهُوَ أَشَدُّهُ عَلَيَّ",
                            "Al-Harith bin Hisham asked Allah's Messenger (ﷺ): \"How is the Divine Inspiration revealed to you?\" He replied: \"Sometimes it is revealed like the ringing of a bell, this form of Inspiration is the hardest of all and then this state passes off after I have grasped what is inspired.\"",
                            "Sahih"
                        )
                    )
                ),
                HadithChapter(
                    2, "Belief", "كتاب الإيمان", "Hadith 8 – 58", 51,
                    listOf(
                        HadithItem(
                            "8", "bukhari", "Narrated Ibn 'Umar (RA)",
                            "بُنِيَ الإِسْلاَمُ عَلَى خَمْسٍ شَهَادَةِ أَنْ لاَ إِلَهَ إِلاَّ اللَّهُ وَأَنَّ مُحَمَّدًا رَسُولُ اللَّهِ",
                            "Islam is based on five pillars: testifying that none has the right to be worshipped but Allah and Muhammad is His Messenger, offering the prayers dutifully, paying Zakat, performing Hajj, and observing fast during Ramadan.",
                            "Sahih"
                        ),
                        HadithItem(
                            "13", "bukhari", "Narrated Anas (RA)",
                            "لاَ يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
                            "None of you will have faith till he wishes for his brother what he likes for himself.",
                            "Sahih"
                        )
                    )
                ),
                HadithChapter(
                    3, "Knowledge", "كتاب العلم", "Hadith 59 – 134", 76,
                    listOf(
                        HadithItem(
                            "71", "bukhari", "Narrated Mu'awiya (RA)",
                            "مَنْ يُرِدِ اللَّهُ بِهِ خَيْرًا يُفَقِّهْهُ فِي الدِّينِ",
                            "If Allah wants to do good to a person, He makes him comprehend the religion.",
                            "Sahih"
                        )
                    )
                ),
                HadithChapter(4, "Ablutions (Wudu')", "كتاب الوضوء", "Hadith 135 – 247", 113, emptyList()),
                HadithChapter(5, "Bathing (Ghusl)", "كتاب الغسل", "Hadith 248 – 293", 46, emptyList()),
                HadithChapter(6, "Prayers (Salat)", "كتاب الصلاة", "Hadith 349 – 520", 172, emptyList()),
                HadithChapter(7, "Times of the Prayers", "مواقيت الصلاة", "Hadith 521 – 602", 82, emptyList()),
                HadithChapter(8, "Call to Prayers (Adhan)", "كتاب الأذان", "Hadith 603 – 875", 273, emptyList()),
                HadithChapter(9, "Friday Prayer", "كتاب الجمعة", "Hadith 876 – 941", 66, emptyList()),
                HadithChapter(10, "Fasting", "كتاب الصوم", "Hadith 1891 – 2007", 117, emptyList()),
                HadithChapter(11, "Virtues of the Quran", "فضائل القرآن", "Hadith 4979 – 5062", 84, emptyList()),
                HadithChapter(12, "Good Manners (Al-Adab)", "كتاب الأدب", "Hadith 5970 – 6226", 257, emptyList())
            )
        ),
        HadithBook(
            id = "muslim",
            title = "Sahih Muslim",
            arabicTitle = "صحيح مسلم",
            author = "Muslim ibn al-Hajjaj",
            badge = "SAHIH",
            chaptersCount = 57,
            hadithCount = 7563,
            coverColor = BookMuslim,
            accentGold = GoldPrimary,
            urduTitle = "صحیح مسلم",
            apiSlug = "muslim",
            hasUrduEdition = true,
            isCompleteOfflineBundle = false,
            chapters = listOf(
                HadithChapter(
                    1, "The Book of Faith", "كتاب الإيمان", "Hadith 1 – 93", 93,
                    listOf(
                        HadithItem(
                            "223", "muslim", "Narrated Abu Malik al-Ash'ari (RA)",
                            "الطُّهُورُ شَطْرُ الإِيمَانِ وَالْحَمْدُ لِلَّهِ تَمْلأُ الْمِيزَانَ",
                            "Cleanliness is half of faith, and Alhamdulillah fills the scale, and SubhanAllah and Alhamdulillah fill what is between the heavens and the earth.",
                            "Sahih"
                        ),
                        HadithItem(
                            "2588", "muslim", "Narrated Abu Huraira (RA)",
                            "مَا نَقَصَتْ صَدَقَةٌ مِنْ مَالٍ",
                            "Charity does not decrease wealth, no one forgives except that Allah increases his honor, and no one humbles himself for the sake of Allah except that Allah raises his status.",
                            "Sahih"
                        )
                    )
                ),
                HadithChapter(2, "The Book of Purification", "كتاب الطهارة", "Hadith 223 – 292", 70, emptyList()),
                HadithChapter(3, "The Book of Prayer", "كتاب الصلاة", "Hadith 377 – 519", 143, emptyList()),
                HadithChapter(4, "The Book of Remembrance", "كتاب الذكر والدعاء", "Hadith 2674 – 2735", 62, emptyList())
            )
        ),
        HadithBook(
            id = "abudawood",
            title = "Sunan Abu Dawood",
            arabicTitle = "سنن أبي داود",
            author = "Abu Dawood al-Sijistani",
            badge = "SUNAN",
            chaptersCount = 43,
            hadithCount = 5274,
            coverColor = BookAbuDawood,
            accentGold = GoldPrimary,
            urduTitle = "سنن ابی داؤد",
            apiSlug = "abudawud",
            hasUrduEdition = true,
            isCompleteOfflineBundle = false,
            chapters = listOf(
                HadithChapter(
                    1, "Purification (Kitab Al-Taharah)", "كتاب الطهارة", "Hadith 1 – 390", 390,
                    listOf(
                        HadithItem(
                            "4941", "abudawood", "Narrated 'Abdullah bin 'Amr (RA)",
                            "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ ارْحَمُوا مَنْ فِي الأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ",
                            "The merciful are shown mercy by Ar-Rahman. Be merciful on the earth, and you will be shown mercy from Who is above the heavens.",
                            "Sahih"
                        )
                    )
                ),
                HadithChapter(2, "Prayer (Kitab Al-Salat)", "كتاب الصلاة", "Hadith 391 – 1160", 770, emptyList()),
                HadithChapter(3, "General Behavior (Al-Adab)", "كتاب الأدب", "Hadith 4773 – 5274", 502, emptyList())
            )
        ),
        HadithBook(
            id = "tirmidhi",
            title = "Jami' at-Tirmidhi",
            arabicTitle = "جامع الترمذي",
            author = "Abu Isa at-Tirmidhi",
            badge = "JAMI'",
            chaptersCount = 49,
            hadithCount = 3956,
            coverColor = BookTirmidhi,
            accentGold = GoldPrimary,
            urduTitle = "جامع الترمذی",
            apiSlug = "tirmidhi",
            hasUrduEdition = true,
            isCompleteOfflineBundle = false,
            chapters = listOf(
                HadithChapter(
                    1, "Righteousness & Relations", "كتاب البر والصلة", "Hadith 1899 – 2035", 137,
                    listOf(
                        HadithItem(
                            "1956", "tirmidhi", "Narrated Abu Dharr (RA)",
                            "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
                            "Your smile in the face of your brother is charity for you.",
                            "Hasan Sahih"
                        ),
                        HadithItem(
                            "2517", "tirmidhi", "Narrated Anas bin Malik (RA)",
                            "اعْقِلْهَا وَتَوَكَّلْ",
                            "Tie your camel first, then put your trust in Allah.",
                            "Hasan"
                        )
                    )
                ),
                HadithChapter(2, "Supplication (Al-Da'awat)", "كتاب الدعوات", "Hadith 3370 – 3604", 235, emptyList())
            )
        ),
        HadithBook(
            id = "nasai",
            title = "Sunan an-Nasa'i",
            arabicTitle = "سنن النسائي",
            author = "Ahmad an-Nasa'i",
            badge = "SUNAN",
            chaptersCount = 51,
            hadithCount = 5758,
            coverColor = BookNasai,
            accentGold = GoldPrimary,
            urduTitle = "سنن النسائی",
            apiSlug = "nasai",
            hasUrduEdition = true,
            isCompleteOfflineBundle = false,
            chapters = listOf(
                HadithChapter(
                    1, "The Book of Kindness", "كتاب عشرة النساء", "Hadith 3939 – 3965", 27,
                    listOf(
                        HadithItem(
                            "3104", "nasai", "Narrated Jahimah (RA)",
                            "الْزَمْهَا فَإِنَّ الْجَنَّةَ تَحْتَ رِجْلَيْهَا",
                            "Stay with her (your mother), for Paradise lies beneath her feet.",
                            "Sahih"
                        )
                    )
                ),
                HadithChapter(2, "The Book of Purification", "كتاب الطهارة", "Hadith 1 – 324", 324, emptyList())
            )
        ),
        HadithBook(
            id = "ibnmajah",
            title = "Sunan Ibn Majah",
            arabicTitle = "سنن ابن ماجه",
            author = "Ibn Majah al-Qazwini",
            badge = "SUNAN",
            chaptersCount = 38,
            hadithCount = 4341,
            coverColor = BookIbnMajah,
            accentGold = GoldPrimary,
            urduTitle = "سنن ابن ماجہ",
            apiSlug = "ibnmajah",
            hasUrduEdition = true,
            isCompleteOfflineBundle = false,
            chapters = listOf(
                HadithChapter(
                    1, "Seeking Knowledge", "كتاب المقدمة", "Hadith 1 – 266", 266,
                    listOf(
                        HadithItem(
                            "224", "ibnmajah", "Narrated Anas bin Malik (RA)",
                            "طَلَبُ الْعِلْمِ فَرِيضَةٌ عَلَى كُلِّ مُسْلِمٍ",
                            "Seeking knowledge is a duty upon every Muslim.",
                            "Sahih"
                        )
                    )
                )
            )
        ),
        HadithBook(
            id = "muwatta",
            title = "Muwatta Imam Malik",
            arabicTitle = "موطأ الإمام مالك",
            author = "Malik ibn Anas",
            badge = "MUWATTA",
            chaptersCount = 61,
            hadithCount = 1829,
            coverColor = BookMuwatta,
            accentGold = GoldPrimary,
            urduTitle = "موطأ امام مالک",
            apiSlug = "malik",
            hasUrduEdition = true,
            isCompleteOfflineBundle = false,
            chapters = listOf(
                HadithChapter(
                    1, "Times of Prayer", "وقوت الصلاة", "Book 1", 30,
                    listOf(
                        HadithItem(
                            "1609", "muwatta", "Narrated Malik ibn Anas",
                            "بُعِثْتُ لِأُتَمِّمَ حُسْنَ الْأَخْلَاقِ",
                            "I have been sent only to perfect good moral character.",
                            "Sahih"
                        )
                    )
                )
            )
        ),
        HadithBook(
            id = "nawawi",
            title = "40 Hadith Nawawi",
            arabicTitle = "الأربعون النووية",
            author = "Yahya ibn Sharaf an-Nawawi",
            badge = "ARBA'IN",
            chaptersCount = 1,
            hadithCount = 42,
            coverColor = BookNawawi,
            accentGold = GoldPrimary,
            urduTitle = "اربعین نووی",
            apiSlug = "nawawi",
            hasUrduEdition = false,
            isCompleteOfflineBundle = true,
            chapters = listOf(
                HadithChapter(
                    1, "Forty Selected Hadiths", "الأحاديث النووية", "Hadith 1 – 42", 42,
                    listOf(
                        HadithItem(
                            "1", "nawawi", "Narrated 'Umar ibn al-Khattab (RA)",
                            "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ",
                            "Actions are but by intentions, and every man shall have only that which he intended.",
                            "Sahih"
                        ),
                        HadithItem(
                            "15", "nawawi", "Narrated Abu Huraira (RA)",
                            "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ",
                            "Whoever believes in Allah and the Last Day, let him speak good or remain silent.",
                            "Sahih"
                        ),
                        HadithItem(
                            "16", "nawawi", "Narrated Abu Huraira (RA)",
                            "لَا تَغْضَبْ",
                            "A man said to the Prophet (ﷺ): \"Counsel me.\" He said: \"Do not become angry.\" The man repeated his request several times, and he said: \"Do not become angry.\"",
                            "Sahih"
                        ),
                        HadithItem(
                            "34", "nawawi", "Narrated Abu Sa'id al-Khudri (RA)",
                            "مَنْ رَأَى مِنْكُمْ مُنْكَرًا فَلْيُغَيِّرْهُ بِيَدِهِ",
                            "Whosoever of you sees an evil, let him change it with his hand; and if he is not able to do so, then with his tongue; and if he is not able to do so, then with his heart — and that is the weakest of faith.",
                            "Sahih"
                        )
                    )
                )
            )
        ),
        HadithBook(
            id = "dehlawi",
            title = "40 Hadith Dehlawi",
            arabicTitle = "الأربعون للدهلوي",
            author = "Shah Waliullah Dehlawi",
            badge = "ARBA'IN",
            chaptersCount = 1,
            hadithCount = 40,
            coverColor = BookDehlawi,
            accentGold = GoldPrimary,
            urduTitle = "اربعین دہلوی",
            apiSlug = "dehlawi",
            hasUrduEdition = false,
            isCompleteOfflineBundle = true,
            chapters = listOf(
                HadithChapter(
                    1, "Forty Concise Narrations", "أربعون ولي الله", "Hadith 1 – 40", 40,
                    listOf(
                        HadithItem(
                            "1", "dehlawi", "Narrated Abu Huraira (RA)",
                            "الدِّينُ يُسْرٌ",
                            "Verily, the religion is easy, and no one overburdens himself in religion except that it overcomes him. So be moderate and seek closeness to Allah.",
                            "Sahih"
                        )
                    )
                )
            )
        )
    )

    val termsSections: List<TermsSection> = listOf(
        TermsSection(
            1,
            "Acceptance of Terms",
            "By downloading, accessing, or using Noor-ul-Hadayah (Quran & Hadith), you agree to be bound by these Terms and Conditions and our Privacy Policy. If you do not agree, please discontinue using the application."
        ),
        TermsSection(
            2,
            "Sacred Islamic Content & Reverence",
            "All Holy Quran texts, translations, audio recitations, and Hadith collections are provided solely for personal spiritual devotion, prayer, study, and learning. Users agree to treat the religious content with dignity and reverence.",
            listOf(
                "Commercial reproduction, redistribution, or alteration of the holy texts is strictly prohibited.",
                "Audio streams are provided for personal listening and reflection only."
            )
        ),
        TermsSection(
            3,
            "Prayer Times & Qibla Accuracy",
            "Prayer calculations and Qibla compass bearings are computed using recognized astronomical conventions (Karachi, MWL, ISNA, Umm al-Qura) and live AlAdhan timetable data.",
            listOf(
                "While designed for high precision, slight variations can occur due to elevation, atmospheric conditions, or local mosque schedules. Always confirm with your local masjid.",
                "Qibla compass accuracy depends on your mobile device's magnetometer and may be affected by nearby electronic or magnetic interference."
            )
        ),
        TermsSection(
            4,
            "Audio Streaming, Access & Local Data",
            "Noor-ul-Hadayah currently provides all Quran recitations, Hadith collections, and spiritual tools completely free with no mandatory subscription required.",
            listOf(
                "Standard data charges from your mobile carrier may apply while streaming audio, and quality can be adjusted between Standard and High inside Settings.",
                "Offline bundled surah excerpts, bookmarks, Hifz progress, Tasbih count, and preferences remain saved locally on your device.",
                "Optional premium plans, if introduced in future updates, will be clearly communicated before activation."
            )
        ),
        TermsSection(
            5,
            "Safe Listening & Travel Usage",
            "Audio recitation features are designed for peaceful listening while commuting or traveling. You remain fully responsible for safe vehicle operation, road awareness, and obeying local driving laws at all times."
        ),
        TermsSection(
            6,
            "Disclaimer of Warranties & Liability",
            "Noor-ul-Hadayah is provided on an \"as is\" and \"as available\" basis. While we strive for continuous service and offline reliability, we are not liable for temporary service interruptions or device incompatibilities."
        ),
        TermsSection(
            7,
            "Contact & Support",
            "If you have questions, feedback, or need assistance regarding Noor-ul-Hadayah, please reach out to us at support@noorulhadayah.app."
        )
    )

    val privacySections: List<TermsSection> = listOf(
        TermsSection(
            1,
            "On-Device Data Only",
            "Noor-ul-Hadayah respects your privacy. All bookmarks, favorite reciters, Hifz progress, daily listening logs, and Tasbih counts remain strictly on your device."
        ),
        TermsSection(
            2,
            "Location Usage",
            "If you grant location access, coordinates are used only to compute accurate Qibla direction and fetch prayer timings for your area from AlAdhan."
        ),
        TermsSection(
            3,
            "Audio & Text APIs",
            "When streaming audio or loading full surah translations, standard network requests are sent to AlQuran Cloud, AlAdhan, and public Quran audio CDNs."
        ),
        TermsSection(
            4,
            "Zero Tracking",
            "Noor-ul-Hadayah contains no third-party ad networks, no invasive tracking SDKs, and no mandatory sign-in."
        )
    )

    fun cityById(id: String): CityLocation = cities.firstOrNull { it.id == id } ?: cities.first()
}
