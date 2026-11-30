package com.example.ui.screens.hajj

import com.example.data.hajj.HajjDuaCategory
import com.example.data.model.AppLanguage

object HajjAcademyStrings {

    fun t(lang: AppLanguage, en: String, ur: String, ar: String, hi: String): String = when (lang) {
        AppLanguage.ENGLISH -> en
        AppLanguage.URDU -> ur
        AppLanguage.ARABIC -> ar
        AppLanguage.HINDI -> hi
    }

    fun academyTitle(lang: AppLanguage) = t(
        lang,
        en = "Hajj & Umrah Guidance Academy",
        ur = "حج و عمرہ تعلیمی اکیڈمی",
        ar = "أكاديمية إرشاد الحج والعمرة",
        hi = "हज व उमराह मार्गदर्शन अकादमी"
    )

    fun academyBannerSubtitle(lang: AppLanguage) = t(
        lang,
        en = "8 Stages • 104 Lessons • 25 Comparative Fiqh Issues • 23 Duas • Official Guides",
        ur = "8 مراحل • 104 اسباق • 25 فقہی تقابلی مسائل • 23 دعائیں • سرکاری رہنمائی",
        ar = "٨ مراحل • ١٠٤ دروس • ٢٥ مسألة مقارنة • ٢٣ دعاءً • مصادر رسمية",
        hi = "8 चरण • 104 पाठ • 25 तुलनात्मक फ़िक़्ह विषय • 23 दुआएँ • आधिकारिक स्रोत"
    )

    fun openAcademyBtn(lang: AppLanguage) = t(
        lang,
        en = "Open 8-Stage Academy",
        ur = "8 مراحل کی اکیڈمی کھولیں",
        ar = "افتح الأكاديمية (٨ مراحل)",
        hi = "8-चरणीय अकादमी खोलें"
    )

    fun searchHint(lang: AppLanguage) = t(
        lang,
        en = "Search 104 lessons, 4-Madhhab Fiqh & 23 Duas...",
        ur = "104 اسباق، چاروں مسالک کے مسائل اور دعائیں تلاش کریں...",
        ar = "ابحث في ١٠٤ دروس والفقه المقارن والأدعية...",
        hi = "104 पाठ, तुलनात्मक फ़िक़्ह और दुआएँ खोजें..."
    )

    fun progressLabel(lang: AppLanguage) = t(
        lang,
        en = "Academy Study Progress",
        ur = "اکیڈمی تعلیمی پیش رفت",
        ar = "تقدم الدراسة في الأكاديمية",
        hi = "अकादमी अध्ययन प्रगति"
    )

    fun continueStudying(lang: AppLanguage) = t(
        lang,
        en = "Resume Last Lesson",
        ur = "آخری سبق جاری رکھیں",
        ar = "متابعة آخر درس",
        hi = "पिछला पाठ जारी रखें"
    )

    fun referencesAndOfficialBtn(lang: AppLanguage) = t(
        lang,
        en = "Reference Library & Official Saudi Sources",
        ur = "مستند کتب اور سرکاری سعودی ذرائع",
        ar = "المكتبة المرجعية والمصادر السعودية الرسمية",
        hi = "संदर्भ पुस्तकालय व आधिकारिक सऊदी स्रोत"
    )

    fun educationalNonFatwaNotice(lang: AppLanguage) = t(
        lang,
        en = "Educational Non-Fatwa Notice: This academy teaches authentic Sunni jurisprudence comparatively across Hanafi, Maliki, Shafi'i, and Hanbali schools. It does not issue personal fatwas — always consult a qualified scholar or official Haram Fatwa desk for personal circumstances.",
        ur = "اہم تعلیمی وضاحت (غیر فتویٰ نوٹس): یہ اکیڈمی چاروں سنی مسالک (حنفی، مالکی، شافعی، حنبلی) کی مستند تقابلی تعلیم فراہم کرتی ہے اور ذاتی فتویٰ جاری نہیں کرتی۔ ذاتی یا پیچیدہ مسائل میں ہمیشہ مستند مفتی یا مسجدِ حرام کے فتویٰ کاؤنٹر سے رجوع کریں۔",
        ar = "تنبيه تعليمي (غير إفتائي): تقدم هذه الأكاديمية تعليماً فقهياً مقارناً معتمداً للمذاهب الأربعة ولا تُصدر فتاوى شخصية؛ يُرجى دائماً استفتاء عالم موثوق أو مكاتب الإفتاء الرسمية في الحرمين للحالات الخاصة.",
        hi = "शैक्षिक सूचना (ग़ैर-फ़तवा): यह अकादमी हनफ़ी, मालिकी, शाफ़ेई और हंबली चारों सुन्नी मज़हबों की तुलनात्मक शिक्षा देती है और व्यक्तिगत फ़तवा जारी नहीं करती। व्यक्तिगत परिस्थितियों के लिए सदैव योग्य आलिम या आधिकारिक हरम फ़तवा डेस्क से परामर्श लें।"
    )

    fun officialSeparationHeader(lang: AppLanguage) = t(
        lang,
        en = "Official Saudi Government Sources (Time-Sensitive — Verify Before Travel)",
        ur = "سرکاری سعودی حکومتی ہدایات (وقت کے ساتھ بدلنے والے ضوابط — سفر سے پہلے تصدیق کریں)",
        ar = "المصادر الرسمية السعودية (ضوابط تنظيمية متغيرة — يُرجى التحقق قبل السفر)",
        hi = "आधिकारिक सऊदी सरकारी स्रोत (समय-संवेदनशील — यात्रा से पहले सत्यापित करें)"
    )

    fun officialSeparationSub(lang: AppLanguage) = t(
        lang,
        en = "Strictly separated from permanent religious Fiqh. Visa, Nusuk permits, health vaccines, and age policies are updated seasonally by Saudi authorities.",
        ur = "یہ انتظامی ضوابط دائمی شرعی فقہ سے الگ ہیں۔ ویزا، نسک پرمٹ، ویکسین اور عمر کی شرائط ہر موسم میں سعودی حکام کی جانب سے اپ ڈیٹ ہوتی ہیں۔",
        ar = "منفصلة تماماً عن الأحكام الفقهية الثابتة؛ فأنظمة التأشيرات وتصاريح نسك واللقاحات تُحدّث موسمياً من الجهات الرسمية.",
        hi = "स्थायी धार्मिक फ़िक़्ह से पूर्णतः पृथक। वीज़ा, नुसुक परमिट, टीकाकरण और आयु नियम सऊदी प्रशासन द्वारा हर सीज़न में अद्यतन किए जाते हैं।"
    )

    fun referenceBooksHeader(lang: AppLanguage) = t(
        lang,
        en = "Verified Classical & Modern Reference Library",
        ur = "مستند کلاسیکی و معاصر علمی مراجع",
        ar = "المكتبة المرجعية المعتمدة (التراثية والمعاصرة)",
        hi = "सत्यापित शास्त्रीय व आधुनिक संदर्भ पुस्तकालय"
    )

    fun duaCategoryLabel(category: HajjDuaCategory?, lang: AppLanguage): String = when (category) {
        null -> t(lang, "All (23)", "سب (23)", "الكل (٢٣)", "सभी (23)")
        HajjDuaCategory.QURANIC -> t(lang, "Quranic", "قرآنی", "قرآني", "क़ुरआनी")
        HajjDuaCategory.AUTHENTIC_PROPHETIC -> t(lang, "Prophetic (Sahih)", "مسنون (صحیح)", "نبوي صحيح", "प्रामाणिक नबवी")
        HajjDuaCategory.AUTHENTIC_GENERAL_DHIKR -> t(lang, "General Dhikr", "عام اذکار", "ذكر عام", "सामान्य ज़िक्र")
        HajjDuaCategory.PERMISSIBLE_PERSONAL -> t(lang, "Personal Dua", "ذاتی دعا", "دعاء شخصي", "व्यक्तिगत दुआ")
        HajjDuaCategory.UNESTABLISHED_POPULAR_CLARIFICATION -> t(
            lang,
            "Clarification (Unestablished)",
            "وضاحت (غیر ثابت روایات)",
            "تنبيه علمي (غير ثابت)",
            "स्पष्टीकरण (अप्रमाणित)"
        )
    }

    fun sectionSummary(lang: AppLanguage) = t(lang, "Overview", "خلاصہ", "ملخص الدرس", "सारांश")
    fun sectionExplanation(lang: AppLanguage) = t(lang, "Detailed Explanation", "تفصیلی وضاحت", "الشرح المفصل", "विस्तृत व्याख्या")
    fun sectionQuran(lang: AppLanguage) = t(lang, "Verbatim Quranic Evidence", "قرآنی دلائل (بلا تبدیلی متن)", "الأدلة القرآنية بالنص المعتمد", "सटीक क़ुरआनी प्रमाण")
    fun sectionHadith(lang: AppLanguage) = t(lang, "Authentic Hadith Evidence", "مستند احادیثِ مبارکہ", "الأدلة من السنة الصحيحة", "प्रामाणिक हदीस प्रमाण")
    fun sectionMadhhab(lang: AppLanguage) = t(lang, "Four-Madhhab Perspective", "چاروں مسالک کا تقابلی موقف", "مقارنة المذاهب الأربعة", "चारों मज़हबों का दृष्टिकोण")
    fun sectionPractical(lang: AppLanguage) = t(lang, "Practical Guidance", "عملی رہنمائی", "الإرشاد العملي", "व्यावहारिक मार्गदर्शन")
    fun sectionMistakes(lang: AppLanguage) = t(lang, "Common Mistakes to Avoid", "عام غلطیاں جن سے بچنا ضروری ہے", "أخطاء شائعة ينبغي تجنبها", "बचने योग्य सामान्य ग़लतियाँ")
    fun sectionSpecial(lang: AppLanguage) = t(lang, "Special Circumstances", "خصوصی حالات اور رخصتیں", "الظروف الخاصة والرخص", "विशेष परिस्थितियाँ")
    fun sectionRefs(lang: AppLanguage) = t(lang, "Verified Book References", "مستند کتب و مراجع", "المراجع العلمية المعتمدة", "सत्यापित पुस्तक संदर्भ")

    fun markStudied(lang: AppLanguage) = t(lang, "Mark Studied", "مطالعہ مکمل", "تمت الدراسة", "पढ़ा चिह्नित करें")
    fun studiedDone(lang: AppLanguage) = t(lang, "Studied", "پڑھ لیا گیا", "مدروس", "पूर्ण")
    fun bookmarkLabel(lang: AppLanguage) = t(lang, "Bookmark", "محفوظ کریں", "حفظ", "बुकमार्क")
    fun bookmarkedLabel(lang: AppLanguage) = t(lang, "Saved", "محفوظ شدہ", "محفوظ", "सहेजा गया")

    fun lessonsUnit(lang: AppLanguage) = t(lang, "Lessons", "اسباق", "دروس", "पाठ")
    fun issuesUnit(lang: AppLanguage) = t(lang, "Issues", "مسائل", "مسائل", "विषय")
    fun duasUnit(lang: AppLanguage) = t(lang, "Occasions", "مواقع", "مواضع", "अवसर")
    fun noSearchResults(lang: AppLanguage) = t(
        lang,
        "No matching lessons, Fiqh issues, or Duas found.",
        "کوئی متعلقہ سبق، فقہی مسئلہ یا دعا نہیں ملی۔",
        "لم يتم العثور على نتائج مطابقة.",
        "कोई मिलता-जुलता पाठ, फ़िक़्ह विषय या दुआ नहीं मिली।"
    )
}
