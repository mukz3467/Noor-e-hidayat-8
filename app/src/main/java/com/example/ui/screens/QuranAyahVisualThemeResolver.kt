package com.example.ui.screens

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.Ayah
import com.example.data.model.Para
import com.example.data.model.RevelationType
import com.example.data.model.Surah
import com.example.data.repository.QuranData

/**
 * Maps every Surah (1..114), Para (1..30), and Ayah (all 6,236 verses) to a respectful,
 * topic-matched 3D Islamic visual scene reflecting why Allah revealed that verse or Surah
 * (strictly scenic/architectural/symbolic Islamic art with zero depictions of prophets or beings).
 */
enum class QuranVisualTheme(
    @DrawableRes val drawableRes: Int,
    val labelEn: String,
    val labelUr: String,
    val labelAr: String,
    val labelHi: String
) {
    REVELATION_QURAN(
        drawableRes = R.drawable.img_btn_quran_3d,
        labelEn = "Divine Revelation & Guidance",
        labelUr = "وحیِ الٰہی اور ہدایت",
        labelAr = "الوحي والهدى",
        labelHi = "दिव्य अवतरण और मार्गदर्शन"
    ),
    MAKKAH_KAABA(
        drawableRes = R.drawable.img_kaaba_header,
        labelEn = "Sacred House, Makkah & Qiblah",
        labelUr = "خانہ کعبہ، مکہ اور قبلہ",
        labelAr = "البيت الحرام والقبلة",
        labelHi = "पवित्र काबा, मक्का और क़िब्ला"
    ),
    MADINAH_LEGACY(
        drawableRes = R.drawable.img_makkah_madinah_hero,
        labelEn = "Madinah, Ummah & Prophetic Guidance",
        labelUr = "مدینہ منورہ اور امت کی رہنمائی",
        labelAr = "المدينة المنورة وهداية الأمة",
        labelHi = "मदीना और नबवी मार्गदर्शन"
    ),
    DIVINE_ONENESS(
        drawableRes = R.drawable.img_btn_asma_3d,
        labelEn = "Tawheed & Majesty of Allah",
        labelUr = "توحید اور عظمتِ الٰہی",
        labelAr = "التوحيد وعظمة الله",
        labelHi = "तौहीद और अल्लाह की महानता"
    ),
    HEAVENS_COSMOS(
        drawableRes = R.drawable.img_quran_theme_cosmos_3d,
        labelEn = "Signs in the Heavens & Cosmos",
        labelUr = "آسمانوں اور کائنات کی نشانیاں",
        labelAr = "آيات السماوات والكون",
        labelHi = "आकाश और ब्रह्मांड की निशानियाँ"
    ),
    PARADISE_GARDENS(
        drawableRes = R.drawable.img_quran_theme_paradise_3d,
        labelEn = "Gardens of Paradise & Eternal Rivers",
        labelUr = "جنت کے باغات اور نہریں",
        labelAr = "جنات النعيم والأنهار",
        labelHi = "जन्नत के बाग़ और बहती नदियाँ"
    ),
    DIVINE_LIGHT(
        drawableRes = R.drawable.img_quran_theme_nur_light_3d,
        labelEn = "Divine Light (An-Nur) & Straight Path",
        labelUr = "نورِ الٰہی اور صراطِ مستقیم",
        labelAr = "نور الله والصراط المستقيم",
        labelHi = "दिव्य प्रकाश और सीधा मार्ग"
    ),
    OCEAN_RAIN_SIGNS(
        drawableRes = R.drawable.img_quran_theme_ocean_rain_3d,
        labelEn = "Oceans, Ships & Mercy of Rain",
        labelUr = "سمندر، کشتیاں اور بارش کی رحمت",
        labelAr = "البحار والفلك والغيث",
        labelHi = "समुद्र, नौकाएँ और वर्षा की रहमत"
    ),
    MOUNTAINS_STEADFAST(
        drawableRes = R.drawable.img_quran_theme_mountains_3d,
        labelEn = "Mountains, Earth & Steadfastness",
        labelUr = "پہاڑ، زمین اور استقامت",
        labelAr = "الجبال والأرض والثبات",
        labelHi = "पर्वत, पृथ्वी और दृढ़ता"
    ),
    PROPHETIC_VALLEY(
        drawableRes = R.drawable.img_quran_theme_prophetic_valley_3d,
        labelEn = "Stories of Prophets & Sacred History",
        labelUr = "انبیاءؑ کے قصے اور عبرتیں",
        labelAr = "قصص الأنبياء والتاريخ",
        labelHi = "नबियों के क़िस्से और शिक्षाएँ"
    ),
    DAWN_MERCY(
        drawableRes = R.drawable.img_quran_theme_dawn_mercy_3d,
        labelEn = "Morning Light, Hope & Divine Mercy",
        labelUr = "صبح کی روشنی، امید اور رحمت",
        labelAr = "الضحى والأمل والرحمة",
        labelHi = "प्रातःकाल, आशा और दया"
    ),
    HEREAFTER_SCALES(
        drawableRes = R.drawable.img_quran_theme_hereafter_scales_3d,
        labelEn = "Day of Judgment & Scales of Justice",
        labelUr = "قیامت اور عدل کا میزان",
        labelAr = "يوم القيامة وميزان العدل",
        labelHi = "क़यामत और न्याय का तराज़ू"
    ),
    WORSHIP_SALAH(
        drawableRes = R.drawable.img_btn_prayer_times_3d,
        labelEn = "Salah, Worship & Devotion",
        labelUr = "نماز، عبادت اور خشوع",
        labelAr = "الصلاة والعبادة والخشوع",
        labelHi = "नमाज़, इबादत और भक्ति"
    ),
    CHARITY_ZAKAT(
        drawableRes = R.drawable.img_btn_zakat_3d,
        labelEn = "Charity, Zakat & Blessed Sustenance",
        labelUr = "صدقہ، زکوٰۃ اور بابرکت رزق",
        labelAr = "الزكاة والصدقة والرزق",
        labelHi = "ज़कात, सदक़ा और बरकत"
    ),
    FASTING_RAMADAN(
        drawableRes = R.drawable.img_btn_ramadan_3d,
        labelEn = "Ramadan, Fasting & Night of Decree",
        labelUr = "رمضان، روزہ اور شبِ قدر",
        labelAr = "رمضان والصيام وليلة القدر",
        labelHi = "रमज़ान, रोज़ा और शब-ए-क़द्र"
    ),
    REFUGE_SHIFA(
        drawableRes = R.drawable.img_btn_shifa_3d,
        labelEn = "Divine Protection, Refuge & Shifa",
        labelUr = "پناہ، حفاظت اور قرآنی شفا",
        labelAr = "الاستعاذة والحفظ والشفاء",
        labelHi = "सुरक्षा, पनाह और क़ुरआनी शिफ़ा"
    ),
    DUA_SUPPLICATION(
        drawableRes = R.drawable.img_btn_duas_3d,
        labelEn = "Dua, Forgiveness & Remembrance",
        labelUr = "دعا، مغفرت اور ذکرِ الٰہی",
        labelAr = "الدعاء والمغفرة والذكر",
        labelHi = "दुआ, क्षमा और ज़िक्र"
    ),
    ETHICS_TRADE(
        drawableRes = R.drawable.img_business_academy_hero,
        labelEn = "Justice, Covenants & Lawful Conduct",
        labelUr = "عدل، عہد اور حلال معاملات",
        labelAr = "العدل والعهود والمعاملات",
        labelHi = "न्याय, वचन और हलाल आचरण"
    );

    fun localizedLabel(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> labelUr
        AppLanguage.ARABIC -> labelAr
        AppLanguage.HINDI -> labelHi
        AppLanguage.ENGLISH -> labelEn
    }
}

object QuranAyahVisualThemeResolver {

    /**
     * Resolves a Surah's authentic primary visual scene across all 114 Surahs.
     */
    fun resolveForSurah(surah: Surah): QuranVisualTheme = resolveForSurahNumber(surah.number, surah.revelationType)

    fun resolveForSurahNumber(surahNumber: Int, revelationType: RevelationType? = null): QuranVisualTheme {
        return when (surahNumber) {
            1 -> QuranVisualTheme.DIVINE_LIGHT          // Al-Fatihah (The Opening & Straight Path)
            2 -> QuranVisualTheme.REVELATION_QURAN      // Al-Baqarah (Book of Guidance & Law)
            3 -> QuranVisualTheme.MADINAH_LEGACY        // Ali 'Imran
            4 -> QuranVisualTheme.ETHICS_TRADE          // An-Nisa (Social Justice & Rights)
            5 -> QuranVisualTheme.ETHICS_TRADE          // Al-Ma'idah (Covenants & Lawful Sustenance)
            6 -> QuranVisualTheme.HEAVENS_COSMOS        // Al-An'am (Tawheed & Creation)
            7 -> QuranVisualTheme.MOUNTAINS_STEADFAST   // Al-A'raf (The Heights)
            8 -> QuranVisualTheme.MADINAH_LEGACY        // Al-Anfal (Badr & Victory)
            9 -> QuranVisualTheme.MADINAH_LEGACY        // At-Tawbah
            10 -> QuranVisualTheme.OCEAN_RAIN_SIGNS     // Yunus (Ships, Sea & Mercy)
            11 -> QuranVisualTheme.OCEAN_RAIN_SIGNS     // Hud (Noah's Ark & Messengers)
            12 -> QuranVisualTheme.PROPHETIC_VALLEY     // Yusuf (Prophetic Journey)
            13 -> QuranVisualTheme.OCEAN_RAIN_SIGNS     // Ar-Ra'd (Thunder & Rain)
            14 -> QuranVisualTheme.MAKKAH_KAABA         // Ibrahim (Sacred Valley & Kaaba Prayer)
            15 -> QuranVisualTheme.MOUNTAINS_STEADFAST  // Al-Hijr (Rocky Tract)
            16 -> QuranVisualTheme.DAWN_MERCY           // An-Nahl (Blessings of Creation & Honey)
            17 -> QuranVisualTheme.MAKKAH_KAABA         // Al-Isra (Night Journey from Masjid al-Haram)
            18 -> QuranVisualTheme.MOUNTAINS_STEADFAST  // Al-Kahf (The Cave & Steadfastness)
            19 -> QuranVisualTheme.DAWN_MERCY           // Maryam (Mercy & Blessed Birth)
            20 -> QuranVisualTheme.PROPHETIC_VALLEY     // Taha (Sacred Valley of Tuwa)
            21 -> QuranVisualTheme.PROPHETIC_VALLEY     // Al-Anbya (The Prophets)
            22 -> QuranVisualTheme.MAKKAH_KAABA         // Al-Hajj (The Pilgrimage)
            23 -> QuranVisualTheme.WORSHIP_SALAH        // Al-Mu'minun (Humility in Prayer)
            24 -> QuranVisualTheme.DIVINE_LIGHT         // An-Nur (The Light)
            25 -> QuranVisualTheme.REVELATION_QURAN     // Al-Furqan (The Criterion)
            26 -> QuranVisualTheme.PROPHETIC_VALLEY     // Ash-Shu'ara
            27 -> QuranVisualTheme.PROPHETIC_VALLEY     // An-Naml
            28 -> QuranVisualTheme.PROPHETIC_VALLEY     // Al-Qasas
            29 -> QuranVisualTheme.MOUNTAINS_STEADFAST  // Al-'Ankabut (Trials & Patience)
            30 -> QuranVisualTheme.HEAVENS_COSMOS       // Ar-Rum (Signs of Allah)
            31 -> QuranVisualTheme.REVELATION_QURAN     // Luqman (Wisdom)
            32 -> QuranVisualTheme.WORSHIP_SALAH        // As-Sajdah (Prostration)
            33 -> QuranVisualTheme.MADINAH_LEGACY       // Al-Ahzab (Madinah & Prophetic Household)
            34 -> QuranVisualTheme.PARADISE_GARDENS     // Saba
            35 -> QuranVisualTheme.HEAVENS_COSMOS       // Fatir (Originator of Heavens)
            36 -> QuranVisualTheme.HEAVENS_COSMOS       // Ya-Sin (Heart of Quran & Cosmic Signs)
            37 -> QuranVisualTheme.DIVINE_ONENESS       // As-Saffat
            38 -> QuranVisualTheme.DUA_SUPPLICATION     // Sad (Repentance & Wisdom)
            39 -> QuranVisualTheme.DUA_SUPPLICATION     // Az-Zumar (Mercy & Sincerity)
            40 -> QuranVisualTheme.DUA_SUPPLICATION     // Ghafir (The Forgiver)
            41 -> QuranVisualTheme.REVELATION_QURAN     // Fussilat
            42 -> QuranVisualTheme.ETHICS_TRADE         // Ash-Shuraa (Consultation & Justice)
            43 -> QuranVisualTheme.REVELATION_QURAN     // Az-Zukhruf
            44 -> QuranVisualTheme.FASTING_RAMADAN      // Ad-Dukhan (Blessed Night)
            45 -> QuranVisualTheme.HEREAFTER_SCALES     // Al-Jathiyah
            46 -> QuranVisualTheme.PROPHETIC_VALLEY     // Al-Ahqaf (Wind-Curved Sandhills)
            47 -> QuranVisualTheme.MADINAH_LEGACY       // Muhammad
            48 -> QuranVisualTheme.MAKKAH_KAABA         // Al-Fath (Victory & Makkah)
            49 -> QuranVisualTheme.MADINAH_LEGACY       // Al-Hujurat (Noble Manners & Brotherhood)
            50 -> QuranVisualTheme.HEREAFTER_SCALES     // Qaf
            51 -> QuranVisualTheme.OCEAN_RAIN_SIGNS     // Adh-Dhariyat (Winnowing Winds)
            52 -> QuranVisualTheme.MOUNTAINS_STEADFAST  // At-Tur (The Mount)
            53 -> QuranVisualTheme.HEAVENS_COSMOS       // An-Najm (The Star)
            54 -> QuranVisualTheme.HEAVENS_COSMOS       // Al-Qamar (The Moon)
            55 -> QuranVisualTheme.PARADISE_GARDENS     // Ar-Rahman (Mercy & Twin Gardens)
            56 -> QuranVisualTheme.PARADISE_GARDENS     // Al-Waqi'ah
            57 -> QuranVisualTheme.CHARITY_ZAKAT        // Al-Hadid (Spending in Allah's Path & Light)
            58 -> QuranVisualTheme.MADINAH_LEGACY       // Al-Mujadila
            59 -> QuranVisualTheme.DIVINE_ONENESS       // Al-Hashr (Beautiful Names of Allah)
            60 -> QuranVisualTheme.ETHICS_TRADE         // Al-Mumtahanah
            61 -> QuranVisualTheme.MADINAH_LEGACY       // As-Saf
            62 -> QuranVisualTheme.WORSHIP_SALAH        // Al-Jumu'ah (Friday Congregation)
            63 -> QuranVisualTheme.MADINAH_LEGACY       // Al-Munafiqun
            64 -> QuranVisualTheme.HEREAFTER_SCALES     // At-Taghabun
            65 -> QuranVisualTheme.ETHICS_TRADE         // At-Talaq
            66 -> QuranVisualTheme.DUA_SUPPLICATION     // At-Tahrim (Sincere Repentance)
            67 -> QuranVisualTheme.HEAVENS_COSMOS       // Al-Mulk (Dominion of Seven Heavens)
            68 -> QuranVisualTheme.REVELATION_QURAN     // Al-Qalam (The Pen)
            69 -> QuranVisualTheme.HEREAFTER_SCALES     // Al-Haqqah
            70 -> QuranVisualTheme.WORSHIP_SALAH        // Al-Ma'arij
            71 -> QuranVisualTheme.OCEAN_RAIN_SIGNS     // Nuh (Rain, Forgiveness & Ark)
            72 -> QuranVisualTheme.REVELATION_QURAN     // Al-Jinn
            73 -> QuranVisualTheme.WORSHIP_SALAH        // Al-Muzzammil (Night Prayer)
            74 -> QuranVisualTheme.DIVINE_LIGHT         // Al-Muddaththir
            75 -> QuranVisualTheme.HEREAFTER_SCALES     // Al-Qiyamah
            76 -> QuranVisualTheme.PARADISE_GARDENS     // Al-Insan (Paradise Springs & Charity)
            77 -> QuranVisualTheme.HEREAFTER_SCALES     // Al-Mursalat
            78 -> QuranVisualTheme.HEREAFTER_SCALES     // An-Naba
            79 -> QuranVisualTheme.HEAVENS_COSMOS       // An-Nazi'at
            80 -> QuranVisualTheme.REVELATION_QURAN     // 'Abasa
            81 -> QuranVisualTheme.HEAVENS_COSMOS       // At-Takwir
            82 -> QuranVisualTheme.HEREAFTER_SCALES     // Al-Infitar
            83 -> QuranVisualTheme.ETHICS_TRADE         // Al-Mutaffifin (Weights & Measures)
            84 -> QuranVisualTheme.HEREAFTER_SCALES     // Al-Inshiqaq
            85 -> QuranVisualTheme.HEAVENS_COSMOS       // Al-Buruj (Constellations)
            86 -> QuranVisualTheme.HEAVENS_COSMOS       // At-Tariq (The Piercing Star)
            87 -> QuranVisualTheme.DIVINE_ONENESS       // Al-A'la (The Most High)
            88 -> QuranVisualTheme.PARADISE_GARDENS     // Al-Ghashiyah
            89 -> QuranVisualTheme.DAWN_MERCY           // Al-Fajr (The Dawn)
            90 -> QuranVisualTheme.MAKKAH_KAABA         // Al-Balad (The Sacred City of Makkah)
            91 -> QuranVisualTheme.HEAVENS_COSMOS       // Ash-Shams (The Sun)
            92 -> QuranVisualTheme.CHARITY_ZAKAT        // Al-Layl (Giving in Charity)
            93 -> QuranVisualTheme.DAWN_MERCY           // Ad-Duhaa (Morning Brightness & Hope)
            94 -> QuranVisualTheme.DAWN_MERCY           // Ash-Sharh (Relief After Hardship)
            95 -> QuranVisualTheme.DAWN_MERCY           // At-Tin (Fig, Olive & Mount Sinai)
            96 -> QuranVisualTheme.REVELATION_QURAN     // Al-'Alaq (First Revelation: Iqra!)
            97 -> QuranVisualTheme.FASTING_RAMADAN      // Al-Qadr (Night of Decree)
            98 -> QuranVisualTheme.REVELATION_QURAN     // Al-Bayyinah
            99 -> QuranVisualTheme.HEREAFTER_SCALES     // Az-Zalzalah (Atoms' Weight of Good)
            100 -> QuranVisualTheme.HEREAFTER_SCALES    // Al-'Adiyat
            101 -> QuranVisualTheme.HEREAFTER_SCALES    // Al-Qari'ah (Heavy Scales)
            102 -> QuranVisualTheme.CHARITY_ZAKAT       // At-Takathur
            103 -> QuranVisualTheme.DAWN_MERCY          // Al-'Asr (Time, Faith & Patience)
            104 -> QuranVisualTheme.ETHICS_TRADE        // Al-Humazah
            105 -> QuranVisualTheme.MAKKAH_KAABA        // Al-Fil (Protection of the Holy Kaaba)
            106 -> QuranVisualTheme.MAKKAH_KAABA        // Quraysh (Lord of this Sacred House)
            107 -> QuranVisualTheme.CHARITY_ZAKAT       // Al-Ma'un (Orphans & Kindness)
            108 -> QuranVisualTheme.PARADISE_GARDENS    // Al-Kawthar (River of Abundance in Paradise)
            109 -> QuranVisualTheme.DIVINE_ONENESS      // Al-Kafirun
            110 -> QuranVisualTheme.MAKKAH_KAABA        // An-Nasr (Opening of Makkah & Praise)
            111 -> QuranVisualTheme.MOUNTAINS_STEADFAST // Al-Masad
            112 -> QuranVisualTheme.DIVINE_ONENESS      // Al-Ikhlas (Pure Monotheism)
            113 -> QuranVisualTheme.REFUGE_SHIFA        // Al-Falaq (Refuge in Lord of Daybreak)
            114 -> QuranVisualTheme.REFUGE_SHIFA        // An-Nas (Refuge in Lord of Mankind)
            else -> if (revelationType == RevelationType.MADANI) {
                QuranVisualTheme.MADINAH_LEGACY
            } else {
                QuranVisualTheme.REVELATION_QURAN
            }
        }
    }

    fun resolveForPara(para: Para): QuranVisualTheme {
        val startSurah = QuranData.surahs.firstOrNull { it.number == para.startSurahNumber }
        return resolveForSurahNumber(para.startSurahNumber, startSurah?.revelationType)
    }

    /**
     * Resolves an authentic, respectful 3D visual theme for EVERY Ayah (all 6,236 verses)
     * based on:
     *   1. Specific iconic revelation occasions (Asbab-e-Nuzool & celebrated verses)
     *   2. Direct semantic/revelation topic matching on the Ayah's authentic translation & Arabic text
     *   3. Surah-level authentic revelation context fallback
     */
    fun resolveForAyah(ayah: Ayah, surah: Surah? = null): QuranVisualTheme {
        val s = ayah.surahNumber
        val a = ayah.ayahNumber

        // 1. Specific Celebrated Revelation Occasions & Iconic Ayahs
        when {
            s == 1 && a == 1 -> return QuranVisualTheme.DAWN_MERCY
            s == 1 && a == 2 -> return QuranVisualTheme.HEAVENS_COSMOS
            s == 1 && a == 3 -> return QuranVisualTheme.DAWN_MERCY
            s == 1 && a == 4 -> return QuranVisualTheme.HEREAFTER_SCALES
            s == 1 && a == 5 -> return QuranVisualTheme.WORSHIP_SALAH
            s == 1 && a in 6..7 -> return QuranVisualTheme.DIVINE_LIGHT
            s == 2 && a in 1..5 -> return QuranVisualTheme.REVELATION_QURAN
            s == 2 && a in 125..129 -> return QuranVisualTheme.MAKKAH_KAABA
            s == 2 && a in 142..150 -> return QuranVisualTheme.MAKKAH_KAABA
            s == 2 && a == 158 -> return QuranVisualTheme.MAKKAH_KAABA
            s == 2 && a in 183..185 -> return QuranVisualTheme.FASTING_RAMADAN
            s == 2 && a == 186 -> return QuranVisualTheme.DUA_SUPPLICATION
            s == 2 && a == 187 -> return QuranVisualTheme.FASTING_RAMADAN
            s == 2 && a in 196..203 -> return QuranVisualTheme.MAKKAH_KAABA
            s == 2 && a == 255 -> return QuranVisualTheme.HEAVENS_COSMOS
            s == 2 && a in 261..274 -> return QuranVisualTheme.CHARITY_ZAKAT
            s == 2 && a in 275..283 -> return QuranVisualTheme.ETHICS_TRADE
            s == 2 && a in 285..286 -> return QuranVisualTheme.DUA_SUPPLICATION
            s == 3 && a in 96..97 -> return QuranVisualTheme.MAKKAH_KAABA
            s == 3 && a in 190..191 -> return QuranVisualTheme.HEAVENS_COSMOS
            s == 9 && a == 40 -> return QuranVisualTheme.MOUNTAINS_STEADFAST
            s == 17 && a == 1 -> return QuranVisualTheme.MAKKAH_KAABA
            s == 17 && a == 82 -> return QuranVisualTheme.REFUGE_SHIFA
            s == 18 && a in 10..26 -> return QuranVisualTheme.MOUNTAINS_STEADFAST
            s == 24 && a == 35 -> return QuranVisualTheme.DIVINE_LIGHT
            s == 33 && a == 56 -> return QuranVisualTheme.MADINAH_LEGACY
            s == 36 && a in 37..40 -> return QuranVisualTheme.HEAVENS_COSMOS
            s == 59 && a in 22..24 -> return QuranVisualTheme.DIVINE_ONENESS
            s == 93 && a in 1..11 -> return QuranVisualTheme.DAWN_MERCY
            s == 94 && a in 1..8 -> return QuranVisualTheme.DAWN_MERCY
            s == 96 && a in 1..5 -> return QuranVisualTheme.REVELATION_QURAN
            s == 97 && a in 1..5 -> return QuranVisualTheme.FASTING_RAMADAN
            s == 105 && a in 1..5 -> return QuranVisualTheme.MAKKAH_KAABA
            s == 108 && a in 1..3 -> return QuranVisualTheme.PARADISE_GARDENS
            s == 112 && a in 1..4 -> return QuranVisualTheme.DIVINE_ONENESS
            s == 113 || s == 114 -> return QuranVisualTheme.REFUGE_SHIFA
        }

        // 2. Semantic Topic & Revelation Context Matching on the Ayah's actual text
        val en = ayah.translations
            .firstOrNull { it.language == AppLanguage.ENGLISH }
            ?.translationText
            ?.lowercase()
            .orEmpty()
        val ar = ayah.textArabic

        if (en.isNotBlank() || ar.isNotBlank()) {
            when {
                // Kaaba, Makkah, Hajj, Qiblah
                containsAny(en, "ka'bah", "kaaba", "sacred house", "sacred mosque", "masjid al-haram", "pilgrimage", "hajj", "umrah", "qiblah", "qibla", "safa", "marwah", "makkah", "mecca", "arafat") ||
                    containsAny(ar, "الْكَعْبَة", "الْمَسْجِدِ الْحَرَام", "الْحَجّ", "الْقِبْلَة", "بَكَّة", "مَكَّة") ->
                    return QuranVisualTheme.MAKKAH_KAABA

                // Ramadan, Fasting, Night of Decree
                containsAny(en, "ramadan", "ramadhan", "fasting", "fast ", "night of decree", "laylatul", "crescent") ||
                    containsAny(ar, "رَمَضَان", "الصِّيَام", "لَيْلَةِ الْقَدْر") ->
                    return QuranVisualTheme.FASTING_RAMADAN

                // Refuge, Protection, Healing (Shifa)
                containsAny(en, "seek refuge", "healing", "cure", "shifa", "whisperer", "envier", "magic", "witchcraft") ||
                    containsAny(ar, "أَعُوذُ", "شِفَاء", "يُشْفِين") ->
                    return QuranVisualTheme.REFUGE_SHIFA

                // Paradise, Gardens, Rivers, Springs
                containsAny(en, "paradise", "gardens", "rivers flow", "springs", "eternity", "pomegranate", "shade", "silk", "kawthar", "firdaus") ||
                    containsAny(ar, "جَنَّات", "الْجَنَّة", "الْأَنْهَار", "فِرْدَوْس") ->
                    return QuranVisualTheme.PARADISE_GARDENS

                // Divine Light, Lamp, Straight Path
                containsAny(en, "light upon light", "straight path", "darkness into light", "lamp", "lantern", "niche", "illuminate", "guided") ||
                    containsAny(ar, "النُّور", "الصِّرَاطَ الْمُسْتَقِيم", "مِشْكَاة", "مِصْبَاح") ->
                    return QuranVisualTheme.DIVINE_LIGHT

                // Oceans, Ships, Rain, Water, Clouds, Winds
                containsAny(en, "ocean", "sea ", "seas", "ships", "ark", "sailing", "rain", "clouds", "thunder", "winds", "water from the sky", "waves") ||
                    containsAny(ar, "الْبَحْر", "الْفُلْك", "الْغَيْث", "السَّحَاب", "الرِّيَاح") ->
                    return QuranVisualTheme.OCEAN_RAIN_SIGNS

                // Heavens, Stars, Sun, Moon, Night, Orbits, Throne
                containsAny(en, "heavens", "sun ", "moon", "stars", "constellations", "orbit", "throne", "kursi", "alternation of night", "seven heavens") ||
                    containsAny(ar, "السَّمَاوَات", "الشَّمْس", "الْقَمَر", "النُّجُوم", "الْعَرْش", "كُرْسِيُّهُ") ->
                    return QuranVisualTheme.HEAVENS_COSMOS

                // Mountains, Cave, Earth
                containsAny(en, "mountain", "mountains", "cave", "sinai", "tur ", "earth", "hills", "rocks") ||
                    containsAny(ar, "الْجِبَال", "الْكَهْف", "الطُّور") ->
                    return QuranVisualTheme.MOUNTAINS_STEADFAST

                // Salah, Prayer, Prostration, Mosque
                containsAny(en, "establish prayer", "prayer", "salah", "prostrate", "bow down", "mosque", "masjid", "friday", "ruk", "sujud") ||
                    containsAny(ar, "الصَّلَاة", "اسْجُدُوا", "الْمَسَاجِد", "رَاكِعِين") ->
                    return QuranVisualTheme.WORSHIP_SALAH

                // Charity, Zakat, Orphans, Spend, Needy
                containsAny(en, "zakah", "zakat", "charity", "spend in the way", "orphan", "needy", "poor", "alms", "sadaqah", "generous") ||
                    containsAny(ar, "الزَّكَاة", "الصَّدَقَات", "الْيَتَامَى", "الْمَسَاكِين") ->
                    return QuranVisualTheme.CHARITY_ZAKAT

                // Day of Judgment, Scales, Resurrection, Accountability
                containsAny(en, "day of judgment", "day of resurrection", "hereafter", "scales", "trumpet", "reckoning", "account", "resurrected", "standing before") ||
                    containsAny(ar, "يَوْمِ الدِّين", "الْقِيَامَة", "الْمِيزَان", "السَّاعَة", "الْحِسَاب") ->
                    return QuranVisualTheme.HEREAFTER_SCALES

                // Justice, Trade, Contracts, Measure, Weight, Lawful
                containsAny(en, "justice", "covenant", "contract", "trade", "business", "usury", "interest", "measure", "weight", "inheritance", "debt", "witness") ||
                    containsAny(ar, "الْعَدْل", "الْبَيْع", "الرِّبَا", "الْمِكْيَال", "الْعَهْد") ->
                    return QuranVisualTheme.ETHICS_TRADE

                // Stories of Prophets & Sacred History
                containsAny(en, "moses", "musa", "pharaoh", "abraham", "ibrahim", "noah", "nuh", "joseph", "yusuf", "jesus", "isa", "mary", "maryam", "david", "solomon", "jonah", "yunus", "adam", "salih", "hud", "shu'ayb", "lot") ||
                    containsAny(ar, "مُوسَى", "إِبْرَاهِيم", "نُوح", "يُوسُف", "عِيسَى", "مَرْيَم", "دَاوُود", "سُلَيْمَان", "فِرْعَوْن") ->
                    return QuranVisualTheme.PROPHETIC_VALLEY

                // Dua, Forgiveness, Repentance, Remembrance
                containsAny(en, "our lord", "forgive", "repent", "call upon", "supplicate", "remember me", "remembrance", "glorify", "praise") ||
                    containsAny(ar, "رَبَّنَا", "اسْتَغْفِرُوا", "تُوبُوا", "ادْعُونِي", "اذْكُرُونِي") ->
                    return QuranVisualTheme.DUA_SUPPLICATION

                // Morning, Dawn, Mercy, Hope, Olive, Fig, Patience
                containsAny(en, "morning", "dawn", "daybreak", "mercy", "merciful", "compassionate", "patience", "patient", "ease", "olive", "fig", "peace") ||
                    containsAny(ar, "الضُّحَى", "الْفَجْر", "الرَّحْمَٰن", "الصَّبْر", "الزَّيْتُون") ->
                    return QuranVisualTheme.DAWN_MERCY

                // Quran, Book, Recite, Pen, Knowledge
                containsAny(en, "qur'an", "quran", "recite", "book", "revelation", "verses", "revealed", "pen", "knowledge", "wisdom") ||
                    containsAny(ar, "الْقُرْآن", "الْكِتَاب", "اقْرَأْ", "الْقَلَم", "الْحِكْمَة") ->
                    return QuranVisualTheme.REVELATION_QURAN

                // Tawheed & Divine Oneness
                containsAny(en, "no deity except", "one god", "almighty", "all-knowing", "all-wise", "sovereign", "creator", "none is worthy of worship") ||
                    containsAny(ar, "لَا إِلَٰهَ إِلَّا", "أَحَدٌ", "الْعَزِيز", "الْحَكِيم") ->
                    return QuranVisualTheme.DIVINE_ONENESS
            }
        }

        // 3. Fallback to the Surah's authentic revelation theme
        val resolvedSurah = surah ?: QuranData.surahs.firstOrNull { it.number == s }
        return resolveForSurahNumber(s, resolvedSurah?.revelationType)
    }

    private fun containsAny(text: String, vararg keywords: String): Boolean {
        if (text.isEmpty()) return false
        return keywords.any { text.contains(it) }
    }
}
