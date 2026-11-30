package com.example.data.sins

import com.example.data.model.AppLanguage

enum class SinCategory(
    val id: String,
    val order: Int,
    val urduName: String,
    val englishName: String,
    val arabicName: String,
    val hindiName: String,
    val urduSubtitle: String,
    val englishSubtitle: String,
    val arabicSubtitle: String,
    val hindiSubtitle: String
) {
    MAJOR_SINS(
        id = "major_sins",
        order = 1,
        urduName = "کبیرہ گناہ",
        englishName = "Major Sins",
        arabicName = "الكبائر",
        hindiName = "कबीरा गुनाह",
        urduSubtitle = "قرآن و سنت سے ثابت سنگین ترین گناہ اور ان کی وعیدیں",
        englishSubtitle = "Severe sins established by explicit Quranic & Prophetic warnings",
        arabicSubtitle = "الذنوب العظيمة التي ورد فيها حد أو وعيد شديد في الكتاب والسنة",
        hindiSubtitle = "क़ुरआन व सुन्नत से साबित गंभीर गुनाह और उनकी वईद"
    ),
    MINOR_SINS(
        id = "minor_sins",
        order = 2,
        urduName = "صغیرہ گناہ",
        englishName = "Minor Sins",
        arabicName = "الصغائر",
        hindiName = "सग़ीरा गुनाह",
        urduSubtitle = "صغیرہ گناہ، اصرار کا خطرہ اور نیکیوں سے کفارہ",
        englishSubtitle = "Lesser sins, the danger of persistence, and expiation through good deeds",
        arabicSubtitle = "صغائر الذنوب، خطورة الإصرار عليها، وتكفيرها بالأعمال الصالحة",
        hindiSubtitle = "सग़ीरा गुनाह, लगातार करने का ख़तरा और नेकियों से कफ़्फ़ारा"
    ),
    TONGUE_SINS(
        id = "tongue_sins",
        order = 3,
        urduName = "زبان کے گناہ",
        englishName = "Sins of the Tongue",
        arabicName = "آفات اللسان",
        hindiName = "ज़बान के गुनाह",
        urduSubtitle = "جھوٹ، غیبت، بہتان، چغلی، گالی اور کلام کی آفات",
        englishSubtitle = "Lying, backbiting, slander, tale-bearing, oaths & harmful speech",
        arabicSubtitle = "الكذب والغيبة والبهتان والنميمة والسب وسائر آفات اللسان",
        hindiSubtitle = "झूठ, ग़ीबत, बोहतान, चुग़ली, गाली और बोलचाल की आफ़तें"
    ),
    HEART_SINS(
        id = "heart_sins",
        order = 4,
        urduName = "دل کے گناہ",
        englishName = "Sins of the Heart",
        arabicName = "أمراض القلوب",
        hindiName = "दिल के गुनाह",
        urduSubtitle = "تکبر، حسد، ریاکاری، کینہ، بدگمانی اور باطنی امراض",
        englishSubtitle = "Arrogance, envy, showing off, malice, suspicion & inward diseases",
        arabicSubtitle = "الكبر والحسد والرياء والغل وسوء الظن وسائر أمراض القلوب",
        hindiSubtitle = "तकब्बुर, हसद, रियाकारी, कीना, बदगुमानी और दिली बीमारियाँ"
    ),
    SENSES_BODY_SINS(
        id = "senses_body_sins",
        order = 5,
        urduName = "نظر، سماعت اور جسم کے گناہ",
        englishName = "Sight, Hearing & Limbs",
        arabicName = "ذنوب الجوارح",
        hindiName = "नज़र, समाअत और जिस्म के गुनाह",
        urduSubtitle = "بدنگاہی، حرام سماعت، تجسس اور اعضاء کا ناجائز استعمال",
        englishSubtitle = "Unlawful gaze, listening to evil, spying & misuse of bodily limbs",
        arabicSubtitle = "إطلاق البصر والاستماع للحرام والتجسس واستعمال الجوارح في المعاصي",
        hindiSubtitle = "बदनिगाही, हराम सुनना, जासूसी और अंगों का ग़लत इस्तेमाल"
    ),
    SEXUAL_MORAL_SINS(
        id = "sexual_moral_sins",
        order = 6,
        urduName = "جنسی اور اخلاقی گناہ",
        englishName = "Sexual & Moral Sins",
        arabicName = "الفواحش والذنوب الأخلاقية",
        hindiName = "यौन और नैतिक गुनाह",
        urduSubtitle = "زنا، فحاشی، تہمت، حیا کی پامالی اور اخلاقی حدود کی خلاف ورزی",
        englishSubtitle = "Zina, immodesty, false accusation, exploitation & marital betrayal",
        arabicSubtitle = "الزنا ومقدماته والقذف وانتهاك الحياء والخيانة الزوجية",
        hindiSubtitle = "ज़िना, बेहयाई, तोहमत, शील-भंग और नैतिक सीमाओं का उल्लंघन"
    ),
    FINANCIAL_BUSINESS_SINS(
        id = "financial_business_sins",
        order = 7,
        urduName = "مالی اور کاروباری گناہ",
        englishName = "Financial & Business Sins",
        arabicName = "المحرمات المالية والتجارية",
        hindiName = "माली और कारोबारी गुनाह",
        urduSubtitle = "سود، رشوت، دھوکہ، ناپ تول میں کمی، یتیم کا مال اور حرام کمائی",
        englishSubtitle = "Riba, bribery, fraud, cheating in measures, orphan wealth & unlawful gain",
        arabicSubtitle = "الربا والرشوة والغش والتطفيف وأكل مال اليتيم والكسب الحرام",
        hindiSubtitle = "सूद, रिश्वत, धोखाधड़ी, नाप-तोल में कमी, यतीम का माल और हराम कमाई"
    ),
    FAMILY_SOCIAL_RIGHTS(
        id = "family_social_rights",
        order = 8,
        urduName = "والدین، خاندان اور معاشرتی حقوق",
        englishName = "Parents, Family & Social Rights",
        arabicName = "حقوق الوالدين والأسرة والمجتمع",
        hindiName = "वालिदैन, ख़ानदान और सामाजिक हुक़ूक़",
        urduSubtitle = "عقوقِ والدین، قطع رحمی، زوجین، بچوں، پڑوسیوں اور ملازمین کے حقوق",
        englishSubtitle = "Disobedience to parents, severing ties, spousal, child & neighbor rights",
        arabicSubtitle = "عقوق الوالدين وقطيعة الرحم وحقوق الزوجين والأبناء والجيران",
        hindiSubtitle = "माता-पिता की नाफ़रमानी, रिश्ते तोड़ना, परिवार और पड़ोसियों के हक़"
    ),
    WORSHIP_SINS(
        id = "worship_sins",
        order = 9,
        urduName = "عبادات سے متعلق گناہ",
        englishName = "Sins Related to Worship",
        arabicName = "المخالفات في العبادات",
        hindiName = "इबादत से जुड़े गुनाह",
        urduSubtitle = "ترکِ نماز، روزہ، زکوٰۃ، حج، طہارت اور قرآن کے آداب میں کوتاہی",
        englishSubtitle = "Abandoning Salah, Sawm, Zakat, Hajj, purity & Quran etiquette",
        arabicSubtitle = "ترك الصلاة وإفطار رمضان ومنع الزكاة وترك الحج والتهاون بالطهارة",
        hindiSubtitle = "नमाज़, रोज़ा, ज़कात, हज, पाकीज़गी और क़ुरआन के आदाब में कोताही"
    ),
    CREED_RELIGION_SINS(
        id = "creed_religion_sins",
        order = 10,
        urduName = "عقیدہ اور دینی معاملات کے گناہ",
        englishName = "Creed & Religious Affairs",
        arabicName = "ذنوب العقيدة والدين",
        hindiName = "अक़ीदा और दीनी मामलात के गुनाह",
        urduSubtitle = "شرک، کفر، نفاق، دین پر جھوٹ، بغیر علم فتویٰ اور جادو و کہانت",
        englishSubtitle = "Shirk, Kufr, Nifaq, fabricating on religion, fatwa without knowledge & magic",
        arabicSubtitle = "الشرك والكفر والنفاق والكذب على الله ورسوله والفتوى بغير علم والسحر",
        hindiSubtitle = "शिर्क, कुफ़्र, निफ़ाक़, दीन पर झूठ, बिना इल्म फ़तवा और जादू-टोना"
    ),
    OPPRESSION_CRIMES(
        id = "oppression_crimes",
        order = 11,
        urduName = "ظلم اور معاشرتی جرائم",
        englishName = "Oppression & Social Crimes",
        arabicName = "الظلم والجرائم الاجتماعية",
        hindiName = "ज़ुल्म और सामाजिक अपराध",
        urduSubtitle = "ناحق قتل، چوری، ڈاکہ، غصب، فساد فی الارض اور طاقت کا ناجائز استعمال",
        englishSubtitle = "Unlawful killing, theft, highway robbery, usurpation, corruption & abuse of power",
        arabicSubtitle = "القتل بغير حق والسرقة والحرابة والغصب والإفساد في الأرض والظلم",
        hindiSubtitle = "नाहक़ क़त्ल, चोरी, डकैती, ग़सब, फ़साद और ताक़त का नाजायज़ इस्तेमाल"
    ),
    OTHER_VERIFIED_SINS(
        id = "other_verified_sins",
        order = 12,
        urduName = "دیگر ثابت شدہ گناہ",
        englishName = "Other Established Sins",
        arabicName = "ذنوب أخرى ثابتة",
        hindiName = "अन्य साबित गुनाह",
        urduSubtitle = "نشہ آور اشیاء، جوا، جانوروں پر ظلم، اسراف اور دیگر شرعی ممنوعات",
        englishSubtitle = "Intoxicants, gambling, cruelty to animals, wastefulness & other prohibitions",
        arabicSubtitle = "المسكرات والميسر وإيذاء الحيوان والإسراف وسائر المحرمات الثابتة",
        hindiSubtitle = "नशीली चीज़ें, जुआ, जानवरों पर ज़ुल्म, फ़िज़ूलख़र्ची और अन्य मनाही"
    );

    fun title(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> urduName
        AppLanguage.ARABIC -> arabicName
        AppLanguage.HINDI -> hindiName
        AppLanguage.ENGLISH -> englishName
    }

    fun subtitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> urduSubtitle
        AppLanguage.ARABIC -> arabicSubtitle
        AppLanguage.HINDI -> hindiSubtitle
        AppLanguage.ENGLISH -> englishSubtitle
    }

    companion object {
        fun fromId(id: String): SinCategory =
            entries.firstOrNull { it.id == id } ?: OTHER_VERIFIED_SINS
    }
}

enum class SinClassification(val id: String) {
    MAJOR("major"),
    MINOR("minor"),
    DISPUTED("disputed");

    fun label(language: AppLanguage): String = when (this) {
        MAJOR -> when (language) {
            AppLanguage.URDU -> "کبیرہ گناہ"
            AppLanguage.ARABIC -> "كبيرة"
            AppLanguage.HINDI -> "कबीरा गुनाह"
            AppLanguage.ENGLISH -> "Major Sin"
        }
        MINOR -> when (language) {
            AppLanguage.URDU -> "صغیرہ گناہ"
            AppLanguage.ARABIC -> "صغيرة"
            AppLanguage.HINDI -> "सग़ीरा गुनाह"
            AppLanguage.ENGLISH -> "Minor Sin"
        }
        DISPUTED -> when (language) {
            AppLanguage.URDU -> "مختلف فیہ درجہ بندی"
            AppLanguage.ARABIC -> "مختلف في تصنيفها"
            AppLanguage.HINDI -> "विद्वानों में मतभेद"
            AppLanguage.ENGLISH -> "Scholarly Difference"
        }
    }

    companion object {
        fun fromId(id: String): SinClassification = when (id.lowercase()) {
            "major" -> MAJOR
            "minor" -> MINOR
            "disputed" -> DISPUTED
            else -> DISPUTED
        }
    }
}

data class LocalizedSinText(
    val ur: String,
    val en: String,
    val ar: String = "",
    val hi: String = ""
) {
    /**
     * Strictly resolves the active language with zero accidental Hindi-for-Urdu substitution.
     * Returns an explicit localized unavailability notice if the active language is genuinely blank.
     */
    fun get(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> ur.ifBlank { "مستند اردو ترجمہ دستیاب نہیں" }
        AppLanguage.ENGLISH -> en.ifBlank { "Verified English translation unavailable" }
        AppLanguage.ARABIC -> ar.ifBlank { "النص العربي التفصيلي غير متوفر حالياً" }
        AppLanguage.HINDI -> hi.ifBlank { "प्रमाणित हिंदी अनुवाद उपलब्ध नहीं है" }
    }

    fun hasTranslationFor(language: AppLanguage): Boolean = when (language) {
        AppLanguage.URDU -> ur.isNotBlank()
        AppLanguage.ENGLISH -> en.isNotBlank()
        AppLanguage.ARABIC -> ar.isNotBlank()
        AppLanguage.HINDI -> hi.isNotBlank()
    }
}

data class LocalizedSinList(
    val ur: List<String>,
    val en: List<String>,
    val ar: List<String> = emptyList(),
    val hi: List<String> = emptyList()
) {
    fun get(language: AppLanguage): List<String> = when (language) {
        AppLanguage.URDU -> ur
        AppLanguage.ENGLISH -> en
        AppLanguage.ARABIC -> ar.ifEmpty { emptyList() }
        AppLanguage.HINDI -> hi.ifEmpty { emptyList() }
    }
}

data class SinVerificationStatus(
    val verifiedAgainstQuran: Boolean,
    val verifiedAgainstHadith: Boolean,
    val scholarlyClassificationChecked: Boolean,
    val translationChecked: Boolean,
    val readyForPublication: Boolean,
    val classificationDisputed: Boolean = false
)

data class SinQuranRefSpec(
    val surahNumber: Int,
    val startAyah: Int,
    val endAyah: Int = startAyah,
    val contextNote: LocalizedSinText
)

data class SinQuranCitation(
    val surahNumber: Int,
    val surahNameArabic: String,
    val surahNameUrdu: String,
    val surahNameEnglish: String,
    val surahNameHindi: String,
    val startAyah: Int,
    val endAyah: Int,
    val arabicText: String,
    val urduTranslation: String,
    val englishTranslation: String,
    val hindiTranslation: String,
    val contextNote: LocalizedSinText,
    val sourceUrl: String
) {
    fun referenceBadge(language: AppLanguage): String {
        val range = if (endAyah > startAyah) "$startAyah–$endAyah" else "$startAyah"
        return when (language) {
            AppLanguage.URDU -> "سورۃ $surahNameUrdu ($surahNumber:$range)"
            AppLanguage.ARABIC -> "سورة $surahNameArabic ($surahNumber:$range)"
            AppLanguage.HINDI -> "सूरह $surahNameHindi ($surahNumber:$range)"
            AppLanguage.ENGLISH -> "Surah $surahNameEnglish ($surahNumber:$range)"
        }
    }

    fun translationFor(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> urduTranslation.ifBlank { "مستند اردو ترجمہ دستیاب نہیں" }
        AppLanguage.ENGLISH -> englishTranslation.ifBlank { "Verified English translation unavailable" }
        AppLanguage.HINDI -> hindiTranslation.ifBlank { "प्रमाणित हिंदी अनुवाद उपलब्ध नहीं है" }
        AppLanguage.ARABIC -> ""
    }
}

data class SinHadithCitation(
    val id: String,
    val collection: String,
    val bookName: String,
    val hadithNumber: String,
    val narrator: String,
    val authenticityGrade: String,
    val isDisputedOrWeak: Boolean = false,
    val arabicText: String,
    val urduTranslation: String,
    val englishTranslation: String,
    val hindiTranslation: String,
    val sourceUrl: String
) {
    fun translationFor(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> urduTranslation.ifBlank { "مستند اردو ترجمہ دستیاب نہیں" }
        AppLanguage.ENGLISH -> englishTranslation.ifBlank { "Verified English translation unavailable" }
        AppLanguage.HINDI -> hindiTranslation.ifBlank { "प्रमाणित हिंदी अनुवाद उपलब्ध नहीं है" }
        AppLanguage.ARABIC -> ""
    }
}

data class SinSourceLink(
    val title: String,
    val url: String
)

/**
 * Lightweight summary object kept in memory for instant offline browsing, filtering, and search
 * without loading full multi-paragraph detail bodies until a user opens a specific sin.
 */
data class SinSummary(
    val id: String,
    val categoryId: String,
    val subcategoryId: String,
    val subcategoryLabel: LocalizedSinText,
    val arabicName: String,
    val urduName: String,
    val englishName: String,
    val hindiName: String,
    val classification: SinClassification,
    val shortDefinition: LocalizedSinText,
    val quranRefTags: List<String>,
    val hadithIds: List<String>,
    val readyForPublication: Boolean
) {
    val category: SinCategory get() = SinCategory.fromId(categoryId)

    fun primaryName(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> urduName
        AppLanguage.ARABIC -> arabicName
        AppLanguage.HINDI -> hindiName.ifBlank { englishName }
        AppLanguage.ENGLISH -> englishName
    }
}

data class SinEntry(
    val id: String,
    val arabicName: String,
    val urduName: String,
    val englishName: String,
    val hindiName: String,
    val categoryId: String,
    val subcategoryId: String,
    val subcategoryLabel: LocalizedSinText,
    val definition: LocalizedSinText,
    val explanation: LocalizedSinText,
    val examples: LocalizedSinList,
    val whyProhibited: LocalizedSinText,
    val classification: SinClassification,
    val classificationEvidence: LocalizedSinText,
    val quranRefSpecs: List<SinQuranRefSpec>,
    val hadithIds: List<String>,
    val worldlyConsequences: LocalizedSinText,
    val afterlifeWarnings: LocalizedSinText,
    val impactOnIndividualFamilySociety: LocalizedSinText,
    val preventionSteps: LocalizedSinList,
    val repentanceSteps: LocalizedSinList,
    val restitutionGuidance: LocalizedSinText,
    val scholarlyNotes: LocalizedSinText,
    val sourceLinks: List<SinSourceLink>,
    val relatedSinIds: List<String>,
    val verificationStatus: SinVerificationStatus
) {
    val category: SinCategory get() = SinCategory.fromId(categoryId)

    fun primaryName(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> urduName
        AppLanguage.ARABIC -> arabicName
        AppLanguage.HINDI -> hindiName.ifBlank { englishName }
        AppLanguage.ENGLISH -> englishName
    }

    fun toSummary(): SinSummary = SinSummary(
        id = id,
        categoryId = categoryId,
        subcategoryId = subcategoryId,
        subcategoryLabel = subcategoryLabel,
        arabicName = arabicName,
        urduName = urduName,
        englishName = englishName,
        hindiName = hindiName,
        classification = classification,
        shortDefinition = definition,
        quranRefTags = quranRefSpecs.map { spec ->
            if (spec.endAyah > spec.startAyah) "${spec.surahNumber}:${spec.startAyah}-${spec.endAyah}"
            else "${spec.surahNumber}:${spec.startAyah}"
        },
        hadithIds = hadithIds,
        readyForPublication = verificationStatus.readyForPublication
    )
}

data class RepentanceTopic(
    val id: String,
    val order: Int,
    val title: LocalizedSinText,
    val summary: LocalizedSinText,
    val detailedGuidance: LocalizedSinText,
    val actionSteps: LocalizedSinList,
    val quranRefSpecs: List<SinQuranRefSpec>,
    val hadithIds: List<String>,
    val sourceLinks: List<SinSourceLink>
)
