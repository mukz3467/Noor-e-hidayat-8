package com.example.ui.screens.huqooq

import com.example.data.model.AppLanguage

/**
 * Four-language UI string helper for the Huqooq-ul-Ibad 20-Page Educational Library reader.
 */
object HuqooqBookStrings {

    fun bookModeTab(language: AppLanguage, totalPages: Int): String = when (language) {
        AppLanguage.URDU -> "مکمل کتاب ($totalPages صفحات)"
        AppLanguage.ARABIC -> "الكتاب الكامل ($totalPages صفحة)"
        AppLanguage.HINDI -> "पूर्ण पुस्तक ($totalPages पृष्ठ)"
        AppLanguage.ENGLISH -> "Book Reader ($totalPages Pages)"
    }

    fun overviewQuizTab(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "خلاصہ اور کوئز"
        AppLanguage.ARABIC -> "الملخص والاختبار"
        AppLanguage.HINDI -> "सारांश और प्रश्नोत्तरी"
        AppLanguage.ENGLISH -> "Overview & Quiz"
    }

    fun pageOf(language: AppLanguage, page: Int, total: Int): String = when (language) {
        AppLanguage.URDU -> "صفحہ $page از $total"
        AppLanguage.ARABIC -> "صفحة $page من $total"
        AppLanguage.HINDI -> "पृष्ठ $page / $total"
        AppLanguage.ENGLISH -> "Page $page of $total"
    }

    fun progressPercent(language: AppLanguage, percent: Int): String = when (language) {
        AppLanguage.URDU -> "مطالعہ: $percent%"
        AppLanguage.ARABIC -> "التقدم: $percent%"
        AppLanguage.HINDI -> "प्रगति: $percent%"
        AppLanguage.ENGLISH -> "Progress: $percent%"
    }

    fun tableOfContents(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "فہرستِ ابواب"
        AppLanguage.ARABIC -> "فهرس الصفحات"
        AppLanguage.HINDI -> "विषय-सूची"
        AppLanguage.ENGLISH -> "Contents"
    }

    fun searchInBook(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "کتاب میں تلاش"
        AppLanguage.ARABIC -> "بحث في الكتاب"
        AppLanguage.HINDI -> "पुस्तक में खोजें"
        AppLanguage.ENGLISH -> "Search Book"
    }

    fun searchInBookPlaceholder(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "اس کتاب کے تمام صفحات میں تلاش کریں..."
        AppLanguage.ARABIC -> "ابحث في جميع صفحات هذا الكتاب..."
        AppLanguage.HINDI -> "इस पुस्तक के सभी पृष्ठों में खोजें..."
        AppLanguage.ENGLISH -> "Search all 20 pages of this book..."
    }

    fun noBookSearchResults(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "اس کتاب میں کوئی مماثل صفحہ نہیں ملا۔"
        AppLanguage.ARABIC -> "لم يتم العثور على نتائج مطابقة في هذا الكتاب."
        AppLanguage.HINDI -> "इस पुस्तक में कोई मिलता-जुलता पृष्ठ नहीं मिला।"
        AppLanguage.ENGLISH -> "No matching pages found in this book."
    }

    fun bookmarkPage(language: AppLanguage, isBookmarked: Boolean): String = when (language) {
        AppLanguage.URDU -> if (isBookmarked) "صفحہ محفوظ ہے" else "صفحہ بک مارک کریں"
        AppLanguage.ARABIC -> if (isBookmarked) "الصفحة محفوظة" else "حفظ الصفحة"
        AppLanguage.HINDI -> if (isBookmarked) "पृष्ठ सहेजा गया" else "पृष्ठ बुकमार्क करें"
        AppLanguage.ENGLISH -> if (isBookmarked) "Page Bookmarked" else "Bookmark Page"
    }

    fun keyLessonsTitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "اہم علمی نکات و اسباق"
        AppLanguage.ARABIC -> "أبرز الفوائد والدروس"
        AppLanguage.HINDI -> "मुख्य शिक्षाएँ और सिद्धांत"
        AppLanguage.ENGLISH -> "Key Lessons & Takeaways"
    }

    fun dutiesBoundariesTitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "شرعی ذمہ داریاں اور حدود"
        AppLanguage.ARABIC -> "الواجبات والحدود الشرعية"
        AppLanguage.HINDI -> "शरई ज़िम्मेदारियाँ और सीमाएँ"
        AppLanguage.ENGLISH -> "Duties & Ethical Boundaries"
    }

    fun practicalExampleTitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "عملی زندگی کی مثال و اطلاق"
        AppLanguage.ARABIC -> "تطبيق ومثال عملي معاصر"
        AppLanguage.HINDI -> "व्यावहारिक जीवन का उदाहरण"
        AppLanguage.ENGLISH -> "Real-Life Practical Application"
    }

    fun referencesTitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "مستند علمی و شرعی مراجع"
        AppLanguage.ARABIC -> "المصادر والمراجع الشرعية والعلمية"
        AppLanguage.HINDI -> "प्रामाणिक इस्लामी व शैक्षणिक संदर्भ"
        AppLanguage.ENGLISH -> "Verified Islamic & Academic References"
    }

    fun bibliographyTitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "مکمل کتابیات (اس کتاب کے مراجع)"
        AppLanguage.ARABIC -> "قائمة المراجع الكاملة لهذا الكتاب"
        AppLanguage.HINDI -> "संपूर्ण ग्रंथ-सूची (इस पुस्तक के स्रोत)"
        AppLanguage.ENGLISH -> "Complete Book Bibliography"
    }

    fun externalLinkOfflineNotice(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "مکمل متن آف لائن دستیاب ہے۔ بیرونی مراجع کے لنکس انٹرنیٹ پر کھلتے ہیں۔"
        AppLanguage.ARABIC -> "النص الكامل متاح دون إنترنت. الروابط الخارجية للمراجع تفتح عند الاتصال بالإنترنت."
        AppLanguage.HINDI -> "पूर्ण पाठ ऑफ़लाइन उपलब्ध है। बाहरी संदर्भ लिंक इंटरनेट से खुलते हैं।"
        AppLanguage.ENGLISH -> "Full book text works 100% offline. External reference links open online."
    }

    fun relatedTopicsTitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "متعلقہ موضوعات"
        AppLanguage.ARABIC -> "موضوعات ذات صلة"
        AppLanguage.HINDI -> "संबंधित विषय"
        AppLanguage.ENGLISH -> "Related Topics"
    }

    fun pageNotesTitle(language: AppLanguage, pageNumber: Int): String = when (language) {
        AppLanguage.URDU -> "صفحہ $pageNumber کے ذاتی نوٹس"
        AppLanguage.ARABIC -> "ملاحظاتي على الصفحة $pageNumber"
        AppLanguage.HINDI -> "पृष्ठ $pageNumber के व्यक्तिगत नोट्स"
        AppLanguage.ENGLISH -> "Personal Notes (Page $pageNumber)"
    }

    fun pageNotePlaceholder(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "اس صفحے کے اہم نکات یا عملی عہد یہاں محفوظ کریں..."
        AppLanguage.ARABIC -> "دوّن تأملاتك وفوائدك العملية لهذه الصفحة..."
        AppLanguage.HINDI -> "इस पृष्ठ के मुख्य विचार या संकल्प यहाँ लिखें..."
        AppLanguage.ENGLISH -> "Write your reflections or action notes for this page..."
    }

    fun saveNote(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "نوٹ محفوظ کریں"
        AppLanguage.ARABIC -> "حفظ الملاحظة"
        AppLanguage.HINDI -> "नोट सहेजें"
        AppLanguage.ENGLISH -> "Save Note"
    }

    fun savedOffline(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "آف لائن محفوظ ہو گیا"
        AppLanguage.ARABIC -> "تم الحفظ دون إنترنت"
        AppLanguage.HINDI -> "ऑफ़लाइन सहेजा गया"
        AppLanguage.ENGLISH -> "Saved offline"
    }

    fun previousPage(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "پچھلا صفحہ"
        AppLanguage.ARABIC -> "السابق"
        AppLanguage.HINDI -> "पिछला"
        AppLanguage.ENGLISH -> "Previous"
    }

    fun nextPage(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "اگلا صفحہ"
        AppLanguage.ARABIC -> "التالي"
        AppLanguage.HINDI -> "अगला"
        AppLanguage.ENGLISH -> "Next"
    }

    fun closeAction(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "بند کریں"
        AppLanguage.ARABIC -> "إغلاق"
        AppLanguage.HINDI -> "बंद करें"
        AppLanguage.ENGLISH -> "Close"
    }

    fun verifiedBookBadge(language: AppLanguage, pages: Int = 20): String = when (language) {
        AppLanguage.URDU -> "$pages صفحات کی مستند کتاب"
        AppLanguage.ARABIC -> "كتاب موثق ($pages صفحة)"
        AppLanguage.HINDI -> "$pages-पृष्ठ प्रामाणिक पुस्तक"
        AppLanguage.ENGLISH -> "$pages-Page Verified Book"
    }

    fun libraryProgressSummary(language: AppLanguage, verifiedCount: Int, totalCount: Int): String = when (language) {
        AppLanguage.URDU -> "مکمل 20 صفحات کی مستند کتب: $verifiedCount / $totalCount"
        AppLanguage.ARABIC -> "الكتب المكتملة والموثقة (٢٠ صفحة): $verifiedCount / $totalCount"
        AppLanguage.HINDI -> "पूर्ण 20-पृष्ठ प्रामाणिक पुस्तकें: $verifiedCount / $totalCount"
        AppLanguage.ENGLISH -> "Verified 20-Page Books: $verifiedCount / $totalCount"
    }

    fun stagedExpansionBadge(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "مرحلہ وار 20 صفحات کی توسیع زیرِ تکمیل"
        AppLanguage.ARABIC -> "التوسعة العلمية (٢٠ صفحة) قيد الإعداد المرحلي"
        AppLanguage.HINDI -> "20-पृष्ठ शैक्षणिक विस्तार चरणबद्ध प्रगति पर"
        AppLanguage.ENGLISH -> "20-Page Book Expansion Staged"
    }

    fun stagedExpansionNotice(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "اس موضوع کا مکمل خلاصہ، قرآنی و حدیثی حوالہ جات اور کوئز نیچے دستیاب ہیں۔ اس عنوان کی 20 صفحات پر مشتمل چار لسانی کتاب مرحلہ وار علمی تحقیق کے تحت تیار کی جا رہی ہے۔"
        AppLanguage.ARABIC -> "الملخص الكامل والأدلة القرآنية والنبوية والاختبار متاحة أدناه. والكتاب الموسع من ٢٠ صفحة بأربع لغات قيد الإعداد المرحلي الموثق."
        AppLanguage.HINDI -> "इस विषय का पूरा सारांश, क़ुरआन-हदीस के संदर्भ और प्रश्नोत्तरी नीचे उपलब्ध हैं। इसकी 20-पृष्ठीय चार-भाषी शैक्षणिक पुस्तक चरणबद्ध शोध के अंतर्गत तैयार की जा रही है।"
        AppLanguage.ENGLISH -> "The full existing lesson, verified Quran & Hadith citations, and quiz are available below. Its dedicated 20-page four-language educational book is queued in the staged scholarly expansion manifest."
    }

    fun scholarlyAdvisoryTitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "علمی و فقہی تنبیہ"
        AppLanguage.ARABIC -> "تنبيه علمي وفقهي"
        AppLanguage.HINDI -> "शैक्षणिक एवं फ़िक़्ह मार्गदर्शन"
        AppLanguage.ENGLISH -> "Scholarly & Legal Advisory"
    }
}
