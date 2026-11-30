package com.example.ui.screens.business

import com.example.data.model.AppLanguage

internal object BusinessBookStrings {

    fun bookModeTab(lang: AppLanguage, totalPages: Int): String = when (lang) {
        AppLanguage.ENGLISH -> "Book Reader ($totalPages Pages)"
        AppLanguage.URDU -> "کتاب مطالعہ ($totalPages صفحات)"
        AppLanguage.ARABIC -> "قارئ الكتاب ($totalPages صفحة)"
        AppLanguage.HINDI -> "पुस्तक पाठक ($totalPages पृष्ठ)"
    }

    fun overviewQuizTab(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Overview, Quiz & Tools"
        AppLanguage.URDU -> "خلاصہ، کوئز اور مشق"
        AppLanguage.ARABIC -> "الملخص والاختبار والتمارين"
        AppLanguage.HINDI -> "सारांश, क्विज़ और अभ्यास"
    }

    fun pageOf(lang: AppLanguage, page: Int, total: Int): String = when (lang) {
        AppLanguage.ENGLISH -> "Page $page of $total"
        AppLanguage.URDU -> "صفحہ $page از $total"
        AppLanguage.ARABIC -> "صفحة $page من $total"
        AppLanguage.HINDI -> "पृष्ठ $page / $total"
    }

    fun progressPercent(lang: AppLanguage, percent: Int): String = when (lang) {
        AppLanguage.ENGLISH -> "$percent% read"
        AppLanguage.URDU -> "$percent% مکمل"
        AppLanguage.ARABIC -> "$percent٪ مقروء"
        AppLanguage.HINDI -> "$percent% पढ़ा गया"
    }

    fun previousPage(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Previous"
        AppLanguage.URDU -> "پچھلا صفحہ"
        AppLanguage.ARABIC -> "السابق"
        AppLanguage.HINDI -> "पिछला"
    }

    fun nextPage(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Next Page"
        AppLanguage.URDU -> "اگلا صفحہ"
        AppLanguage.ARABIC -> "التالي"
        AppLanguage.HINDI -> "अगला पृष्ठ"
    }

    fun tableOfContents(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Contents"
        AppLanguage.URDU -> "فہرستِ صفحات"
        AppLanguage.ARABIC -> "فهرس الصفحات"
        AppLanguage.HINDI -> "विषय-सूची"
    }

    fun searchInBook(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Search in Book"
        AppLanguage.URDU -> "کتاب میں تلاش"
        AppLanguage.ARABIC -> "بحث في الكتاب"
        AppLanguage.HINDI -> "पुस्तक में खोजें"
    }

    fun searchInBookPlaceholder(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Search terms across all 20 pages…"
        AppLanguage.URDU -> "تمام 20 صفحات میں تلاش کریں…"
        AppLanguage.ARABIC -> "ابحث في جميع الصفحات العشرين…"
        AppLanguage.HINDI -> "सभी 20 पृष्ठों में खोजें…"
    }

    fun noBookSearchResults(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "No matching passages found in this book."
        AppLanguage.URDU -> "اس کتاب میں کوئی متعلقہ عبارت نہیں ملی۔"
        AppLanguage.ARABIC -> "لم يتم العثور على فقرات مطابقة في هذا الكتاب."
        AppLanguage.HINDI -> "इस पुस्तक में कोई मिलान नहीं मिला।"
    }

    fun bookmarkPage(lang: AppLanguage, isBookmarked: Boolean): String = when (lang) {
        AppLanguage.ENGLISH -> if (isBookmarked) "Saved" else "Bookmark"
        AppLanguage.URDU -> if (isBookmarked) "محفوظ" else "بک مارک"
        AppLanguage.ARABIC -> if (isBookmarked) "محفوظة" else "إشارة"
        AppLanguage.HINDI -> if (isBookmarked) "सहेजा" else "बुकमार्क"
    }

    fun keyConceptsTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Highlighted Key Concepts"
        AppLanguage.URDU -> "نمایاں کلیدی تصورات"
        AppLanguage.ARABIC -> "المفاهيم الأساسية المميزة"
        AppLanguage.HINDI -> "प्रमुख अवधारणाएं"
    }

    fun practicalExampleTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Global Practical Application"
        AppLanguage.URDU -> "عالمی عملی مثال"
        AppLanguage.ARABIC -> "تطبيق عملي دولي"
        AppLanguage.HINDI -> "वैश्विक व्यावहारिक उदाहरण"
    }

    fun referencesTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Academic & Shariah References"
        AppLanguage.URDU -> "علمی و شرعی مآخذ اور حوالہ جات"
        AppLanguage.ARABIC -> "المراجع الأكاديمية والشرعية"
        AppLanguage.HINDI -> "शैक्षणिक एवं शरीअत संदर्भ"
    }

    fun externalLinkOfflineNotice(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Full book text is stored offline. Opening external publisher or institutional URLs requires an internet connection."
        AppLanguage.URDU -> "مکمل کتاب آف لائن دستیاب ہے۔ بیرونی پبلشر یا ادارہ جاتی لنکس کھولنے کے لیے انٹرنیٹ درکار ہوگا۔"
        AppLanguage.ARABIC -> "نص الكتاب الكامل متاح دون إنترنت. يتطلب فتح الروابط الخارجية اتصالاً بالإنترنت."
        AppLanguage.HINDI -> "पूरी पुस्तक ऑफ़लाइन उपलब्ध है। बाहरी प्रकाशक या संस्थागत लिंक खोलने के लिए इंटरनेट आवश्यक है।"
    }

    fun relatedTopicsTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Related Lessons & Topics"
        AppLanguage.URDU -> "متعلقہ اسباق اور موضوعات"
        AppLanguage.ARABIC -> "دروس وموضوعات ذات صلة"
        AppLanguage.HINDI -> "संबंधित पाठ एवं विषय"
    }

    fun pageNotesTitle(lang: AppLanguage, pageNumber: Int): String = when (lang) {
        AppLanguage.ENGLISH -> "Personal Notes — Page $pageNumber"
        AppLanguage.URDU -> "ذاتی نوٹس — صفحہ $pageNumber"
        AppLanguage.ARABIC -> "ملاحظات شخصية — صفحة $pageNumber"
        AppLanguage.HINDI -> "व्यक्तिगत नोट्स — पृष्ठ $pageNumber"
    }

    fun pageNotePlaceholder(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Write your reflections or key takeaways for this page…"
        AppLanguage.URDU -> "اس صفحے کے متعلق اپنے ذاتی نوٹس لکھیں…"
        AppLanguage.ARABIC -> "اكتب ملاحظاتك واستنتاجاتك لهذه الصفحة…"
        AppLanguage.HINDI -> "इस पृष्ठ के लिए अपने व्यक्तिगत नोट्स लिखें…"
    }

    fun saveNote(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Save Page Note"
        AppLanguage.URDU -> "نوٹ محفوظ کریں"
        AppLanguage.ARABIC -> "حفظ الملاحظة"
        AppLanguage.HINDI -> "नोट सहेजें"
    }

    fun savedOffline(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Saved offline"
        AppLanguage.URDU -> "آف لائن محفوظ ہو گیا"
        AppLanguage.ARABIC -> "تم الحفظ دون إنترنت"
        AppLanguage.HINDI -> "ऑफ़लाइन सहेजा गया"
    }

    fun verifiedBookBadge(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "20-Page Verified Book"
        AppLanguage.URDU -> "20 صفحات — مستند کتاب"
        AppLanguage.ARABIC -> "كتاب موثق (٢٠ صفحة)"
        AppLanguage.HINDI -> "20-पृष्ठ सत्यापित पुस्तक"
    }

    fun stagedExpansionBadge(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "20-Page Expansion Staged"
        AppLanguage.URDU -> "20 صفحات کی توسیع زیرِ تحقیق"
        AppLanguage.ARABIC -> "توسعة ٢٠ صفحة قيد الإعداد"
        AppLanguage.HINDI -> "20-पृष्ठ विस्तार निर्माणाधीन"
    }

    fun stagedExpansionNotice(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "This item currently displays its complete existing offline study guide. Its expanded 20-page university book edition is queued in our verified research manifest (no placeholder text is shown)."
        AppLanguage.URDU -> "اس موضوع کا مکمل موجودہ آف لائن نصاب دستیاب ہے۔ اس کی 20 صفحات پر مشتمل جامع تحقیقی کتاب مرحلہ وار مینی فیسٹ میں زیرِ تکمیل ہے (کوئی مصنوعی یا دہرایا ہوا مواد شامل نہیں کیا گیا)۔"
        AppLanguage.ARABIC -> "يعرض هذا الموضوع دليله الدراسي الكامل المتاح دون إنترنت. نسخته الموسعة المكونة من ٢٠ صفحة قيد الإعداد البحثي الموثق ضمن سجل الإنجاز."
        AppLanguage.HINDI -> "यह विषय वर्तमान में अपनी पूर्ण ऑफ़लाइन अध्ययन मार्गदर्शिका दिखाता है। इसका 20-पृष्ठीय विश्वविद्यालय संस्करण सत्यापित शोध सूची में निर्माणाधीन है।"
    }

    fun libraryProgressSummary(lang: AppLanguage, completedBooks: Int, totalItems: Int): String = when (lang) {
        AppLanguage.ENGLISH -> "Global Library: $completedBooks / $totalItems Verified 20-Page Books"
        AppLanguage.URDU -> "عالمی لائبریری: $completedBooks / $totalItems مستند 20 صفحاتی کتب"
        AppLanguage.ARABIC -> "المكتبة العالمية: $completedBooks / $totalItems كتاباً موثقاً (٢٠ صفحة)"
        AppLanguage.HINDI -> "वैश्विक पुस्तकालय: $completedBooks / $totalItems सत्यापित 20-पृष्ठ पुस्तकें"
    }

    fun closeAction(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Close"
        AppLanguage.URDU -> "بند کریں"
        AppLanguage.ARABIC -> "إغلاق"
        AppLanguage.HINDI -> "बंद करें"
    }
}
