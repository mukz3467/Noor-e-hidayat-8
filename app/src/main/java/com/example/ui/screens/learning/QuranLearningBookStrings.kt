package com.example.ui.screens.learning

import com.example.data.model.AppLanguage

object QuranLearningBookStrings {

    fun libraryProgressTitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "20 صفحات کی کتب کا تعلیمی کتب خانہ"
        AppLanguage.ARABIC -> "مكتبة الكتب التعليمية (٢٠ صفحة لكل درس)"
        AppLanguage.HINDI -> "20-पृष्ठ शैक्षिक पुस्तक पुस्तकालय"
        AppLanguage.ENGLISH -> "20-Page Educational Book Library"
    }

    fun libraryProgressSummary(language: AppLanguage, verified: Int, total: Int): String = when (language) {
        AppLanguage.URDU -> "تصدیق شدہ کتب: $verified / $total اسباق • 4 زبانیں (اردو، انگریزی، عربی، ہندی)"
        AppLanguage.ARABIC -> "الكتب المكتملة الموثقة: $verified / $total درساً • ٤ لغات"
        AppLanguage.HINDI -> "सत्यापित 20-पृष्ठ पुस्तकें: $verified / $total पाठ • 4 भाषाएँ"
        AppLanguage.ENGLISH -> "Verified 20-Page Books: $verified / $total Lessons • 4 Languages"
    }

    fun libraryProgressNote(language: AppLanguage, staged: Int): String = when (language) {
        AppLanguage.URDU -> "مکمل نصاب کے باقی $staged اسباق مرحلہ وار 20 صفحات کی تحقیقی کتب میں توسیع کے لیے شامل ہیں؛ موجودہ اسباق، نورانی قاعدہ، تجوید، حفظ اور کوئز مکمل طور پر فعال ہیں۔"
        AppLanguage.ARABIC -> "بقية الدروس ($staged درساً) مجدولة للتوسعة المرحلية إلى ٢٠ صفحة؛ وجميع الدروس الحالية والقاعدة النورانية والتجويد والحفظ والاختبارات تعمل بالكامل."
        AppLanguage.HINDI -> "शेष $staged पाठ चरणबद्ध 20-पृष्ठ विस्तार के लिए सूचीबद्ध हैं; सभी वर्तमान पाठ, नूरानी क़ाइदा, तजवीद, हिफ़्ज़ और क्विज़ पूरी तरह सक्रिय हैं।"
        AppLanguage.ENGLISH -> "$staged remaining lessons are staged for incremental 20-page expansion; all existing lessons, Qaida, Tajweed, Word-by-Word, Hifz, and quizzes remain active."
    }

    fun verifiedBookBadge(language: AppLanguage, pages: Int): String = when (language) {
        AppLanguage.URDU -> "$pages صفحات کتاب ✓"
        AppLanguage.ARABIC -> "كتاب $pages صفحة ✓"
        AppLanguage.HINDI -> "$pages पृष्ठ पुस्तक ✓"
        AppLanguage.ENGLISH -> "$pages-Page Book ✓"
    }

    fun bookModeTab(language: AppLanguage, totalPages: Int): String = when (language) {
        AppLanguage.URDU -> "کتابی مطالعہ ($totalPages صفحات)"
        AppLanguage.ARABIC -> "قراءة الكتاب ($totalPages صفحة)"
        AppLanguage.HINDI -> "पुस्तक पठन ($totalPages पृष्ठ)"
        AppLanguage.ENGLISH -> "Book Reader ($totalPages Pages)"
    }

    fun overviewToolsTab(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "خلاصہ، مشق اور کوئز"
        AppLanguage.ARABIC -> "الملخص والاختبار"
        AppLanguage.HINDI -> "सारांश और क्विज़"
        AppLanguage.ENGLISH -> "Overview & Quiz"
    }

    fun stagedExpansionBadge(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "مرحلہ وار توسیع (20 صفحات کا کتابی ایڈیشن زیرِ تیاری)"
        AppLanguage.ARABIC -> "التوسعة المرحلية (طبعة الـ ٢٠ صفحة قيد الإعداد)"
        AppLanguage.HINDI -> "चरणबद्ध विस्तार (20-पृष्ठ पुस्तक संस्करण निर्माणाधीन)"
        AppLanguage.ENGLISH -> "Staged Expansion (20-Page Book Queued)"
    }

    fun stagedExpansionNotice(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "اس سبق کا مکمل 20 صفحات اور 4 زبانوں پر مشتمل تحقیقی کتابی ایڈیشن مینی فیسٹ میں درج ہے۔ اس وقت آپ ذیل میں مکمل اصل سبق، مثالیں، مراجع اور کوئز کا مطالعہ کر سکتے ہیں۔"
        AppLanguage.ARABIC -> "الطبعة الموسعة لهذا الدرس (٢٠ صفحة بأربع لغات) مجدولة في خطة الأكاديمية. يمكنك الآن دراسة الدرس الأصلي الكامل والمراجع والاختبار أدناه."
        AppLanguage.HINDI -> "इस पाठ का 20-पृष्ठ चार-भाषी पुस्तक संस्करण विस्तार सूची में दर्ज है। आप नीचे पूरा मूल पाठ, उदाहरण, संदर्भ और क्विज़ पढ़ सकते हैं।"
        AppLanguage.ENGLISH -> "This lesson's full 20-page 4-language book edition is honestly tracked in the academy expansion manifest. Meanwhile, its complete existing lesson, references, recitations, and quiz are available below."
    }

    fun pageOf(language: AppLanguage, page: Int, total: Int): String = when (language) {
        AppLanguage.URDU -> "صفحہ $page از $total"
        AppLanguage.ARABIC -> "صفحة $page من $total"
        AppLanguage.HINDI -> "पृष्ठ $page / $total"
        AppLanguage.ENGLISH -> "Page $page of $total"
    }

    fun progressPercent(language: AppLanguage, pct: Int): String = when (language) {
        AppLanguage.URDU -> "مطالعہ: $pct%"
        AppLanguage.ARABIC -> "التقدم: $pct%"
        AppLanguage.HINDI -> "प्रगति: $pct%"
        AppLanguage.ENGLISH -> "Read: $pct%"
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
        AppLanguage.URDU -> "اس 20 صفحات کی کتاب میں لفظ تلاش کریں..."
        AppLanguage.ARABIC -> "ابحث داخل صفحات هذا الكتاب..."
        AppLanguage.HINDI -> "इस 20-पृष्ठ पुस्तक में शब्द खोजें..."
        AppLanguage.ENGLISH -> "Search inside this 20-page book..."
    }

    fun noBookSearchResults(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "اس کتاب کے کسی صفحے پر یہ لفظ نہیں ملا۔"
        AppLanguage.ARABIC -> "لم يتم العثور على نتائج في صفحات هذا الكتاب."
        AppLanguage.HINDI -> "इस पुस्तक के किसी भी पृष्ठ पर यह शब्द नहीं मिला।"
        AppLanguage.ENGLISH -> "No matching passages found in this book."
    }

    fun bookmarkPage(language: AppLanguage, saved: Boolean): String = when (language) {
        AppLanguage.URDU -> if (saved) "صفحہ محفوظ ہے" else "صفحہ بک مارک کریں"
        AppLanguage.ARABIC -> if (saved) "الصفحة محفوظة" else "حفظ الصفحة"
        AppLanguage.HINDI -> if (saved) "पृष्ठ बुकमार्क है" else "पृष्ठ बुकमार्क करें"
        AppLanguage.ENGLISH -> if (saved) "Page Bookmarked" else "Bookmark Page"
    }

    fun keyLessonsTitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "اہم نکات و اسباق"
        AppLanguage.ARABIC -> "أهم الفوائد والدروس"
        AppLanguage.HINDI -> "मुख्य शिक्षाएँ"
        AppLanguage.ENGLISH -> "Key Takeaways"
    }

    fun practicalExerciseTitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "عملی مشق (تطبیق)"
        AppLanguage.ARABIC -> "التمرين العملي والتطبيق"
        AppLanguage.HINDI -> "व्यावहारिक अभ्यास"
        AppLanguage.ENGLISH -> "Practical Exercise"
    }

    fun reflectionPromptTitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "تدبر اور ذاتی غور و فکر"
        AppLanguage.ARABIC -> "وقفة للتدبر والتأمل"
        AppLanguage.HINDI -> "चिंतन और आत्म-विश्लेषण"
        AppLanguage.ENGLISH -> "Reflection Prompt"
    }

    fun quranEvidenceTitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "قرآنی دلیل (متن و ترجمہ)"
        AppLanguage.ARABIC -> "الشاهد القرآني"
        AppLanguage.HINDI -> "क़ुरआनी प्रमाण (मूल पाठ व अनुवाद)"
        AppLanguage.ENGLISH -> "Quranic Evidence (Verbatim)"
    }

    fun hadithEvidenceTitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "مستند حدیثِ نبوی ﷺ"
        AppLanguage.ARABIC -> "الحديث النبوي الموثق"
        AppLanguage.HINDI -> "प्रामाणिक हदीस"
        AppLanguage.ENGLISH -> "Verified Prophetic Hadith"
    }

    fun referencesTitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "تحقیقی مراجع و مآخذ"
        AppLanguage.ARABIC -> "المراجع والمصادر العلمية"
        AppLanguage.HINDI -> "सत्यापित संदर्भ और स्रोत"
        AppLanguage.ENGLISH -> "Verified References & Sources"
    }

    fun externalLinkOfflineNotice(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "تمام 20 صفحات مکمل طور پر آف لائن دستیاب ہیں۔ بیرونی علمی لنکس کھولنے کے لیے انٹرنیٹ درکار ہوگا۔"
        AppLanguage.ARABIC -> "جميع الصفحات العشرين متاحة دون إنترنت؛ وتتطلب الروابط المرجعية الخارجية اتصالاً بالإنترنت."
        AppLanguage.HINDI -> "सभी 20 पृष्ठ पूरी तरह ऑफ़लाइन उपलब्ध हैं; बाहरी संदर्भ लिंक खोलने के लिए इंटरनेट आवश्यक है।"
        AppLanguage.ENGLISH -> "All 20 pages are fully available offline; opening external source links requires an internet connection."
    }

    fun bibliographyTitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "مکمل کتابیات اور بنیادی مآخذ"
        AppLanguage.ARABIC -> "قائمة المراجع الكاملة للكتاب"
        AppLanguage.HINDI -> "संपूर्ण ग्रंथसूची और प्रमुख स्रोत"
        AppLanguage.ENGLISH -> "Complete Book Bibliography"
    }

    fun scholarlyAdvisoryTitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "علمی وضاحت و رہنمائی"
        AppLanguage.ARABIC -> "تنبيه علمي ومنهجي"
        AppLanguage.HINDI -> "विद्वत मार्गदर्शन एवं सूचना"
        AppLanguage.ENGLISH -> "Scholarly Methodology Note"
    }

    fun relatedLessonsTitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "متعلقہ اسباق"
        AppLanguage.ARABIC -> "دروس ذات صلة"
        AppLanguage.HINDI -> "संबंधित पाठ"
        AppLanguage.ENGLISH -> "Related Lessons"
    }

    fun pageNotesTitle(language: AppLanguage, page: Int): String = when (language) {
        AppLanguage.URDU -> "صفحہ $page کے ذاتی نوٹس (آف لائن محفوظ)"
        AppLanguage.ARABIC -> "ملاحظاتي لصفحة $page (محفوظة محلياً)"
        AppLanguage.HINDI -> "पृष्ठ $page के व्यक्तिगत नोट्स (ऑफ़लाइन)"
        AppLanguage.ENGLISH -> "Personal Study Notes — Page $page"
    }

    fun pageNotePlaceholder(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "اس صفحے سے سیکھا ہوا نکتہ یا سوال یہاں لکھیں..."
        AppLanguage.ARABIC -> "اكتب فائدتك أو ملاحظتك حول هذه الصفحة..."
        AppLanguage.HINDI -> "इस पृष्ठ से सीखी मुख्य बात या प्रश्न लिखें..."
        AppLanguage.ENGLISH -> "Write your takeaway, reflection, or question for this page..."
    }

    fun saveNote(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "نوٹ محفوظ کریں"
        AppLanguage.ARABIC -> "حفظ الملاحظة"
        AppLanguage.HINDI -> "नोट सहेजें"
        AppLanguage.ENGLISH -> "Save Note"
    }

    fun savedOffline(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "آف لائن محفوظ ہو گیا ✓"
        AppLanguage.ARABIC -> "تم الحفظ محلياً ✓"
        AppLanguage.HINDI -> "ऑफ़लाइन सहेजा गया ✓"
        AppLanguage.ENGLISH -> "Saved offline ✓"
    }

    fun previousPage(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "پچھلا صفحہ"
        AppLanguage.ARABIC -> "السابق"
        AppLanguage.HINDI -> "पिछला पृष्ठ"
        AppLanguage.ENGLISH -> "Previous"
    }

    fun nextPage(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "اگلا صفحہ"
        AppLanguage.ARABIC -> "التالي"
        AppLanguage.HINDI -> "अगला पृष्ठ"
        AppLanguage.ENGLISH -> "Next Page"
    }

    fun closeAction(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "بند کریں"
        AppLanguage.ARABIC -> "إغلاق"
        AppLanguage.HINDI -> "बंद करें"
        AppLanguage.ENGLISH -> "Close"
    }

    fun hafsRiwayahTitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "روایت: حفص عن عاصم (تجوید و تصدیق کی وضاحت)"
        AppLanguage.ARABIC -> "الرواية المعتمدة: حفص عن عاصم (تنبيه منهجي)"
        AppLanguage.HINDI -> "रिवायत: हफ़्स अन आसिम (तजवीद सूचना)"
        AppLanguage.ENGLISH -> "Riwayah: Hafs 'an Asim (Tajweed & Audio Scope)"
    }

    fun hafsRiwayahBody(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "یہ تمام قواعدِ تجوید اور نورانی قاعدہ روایتِ حفص عن عاصم کے مطابق ترتیب دیے گئے ہیں۔ آڈیو صرف رہنمائی اور سماعت کی مشق کے لیے ہے؛ یہ ایپ خودکار تلفظ جانچنے (Pronunciation Grading) کا دعویٰ نہیں کرتی—حتمی تصحیح کے لیے مستند قاری یا استاد سے مشق ضروری ہے۔"
        AppLanguage.ARABIC -> "جُمعت أحكام التجويد والقاعدة النورانية هنا وفق رواية حفص عن عاصم. الصوت المرفق للاستماع والتدريب فقط، ولا يدّعي التطبيق تقييماً آلياً للتلاوة؛ بل يُنصح بالتلقي المباشر على شيخ متقن."
        AppLanguage.HINDI -> "यहाँ दिए गए सभी तजवीद नियम और नूरानी क़ाइदा 'हफ़्स अन आसिम' रिवायत के अनुसार हैं। ऑडियो केवल सुनने के अभ्यास के लिए है; यह ऐप स्वचालित उच्चारण स्कोरिंग का दावा नहीं करता—सटीक सुधार के लिए योग्य उस्ताद से अभ्यास करें।"
        AppLanguage.ENGLISH -> "All Tajweed rules and Qaida drills here follow the standard Hafs 'an Asim riwayah. Audio playback is for guided listening only—this app does not claim automated pronunciation grading. Verify articulation directly with a qualified Tajweed teacher."
    }

    fun hifzSelfReportTitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "ذاتی ریکارڈ بمقابلہ استاد کی تصدیق (سبق، سبقی، منزل)"
        AppLanguage.ARABIC -> "التتبع الذاتي مقابل التسميع على شيخ (الحفظ والربط والمراجعة)"
        AppLanguage.HINDI -> "स्व-रिपोर्ट प्रगति बनाम उस्ताद सत्यापन (सबक़ / सबक़ी / दोहराव)"
        AppLanguage.ENGLISH -> "Self-Reported Tracking vs. Teacher Verification"
    }

    fun hifzSelfReportBody(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> "یہاں موجود چیک باکسز صرف آپ کی ذاتی یادداشت اور دہرائی کا ریکارڈ رکھتے ہیں؛ یہ کسی استاد یا قاری کی باقاعدہ تصدیقِ حفظ کا متبادل نہیں۔ مضبوط حفظ کے لیے روزانہ سبق (نیا حصہ)، سبقی (حالیہ اسباق) اور منزل (پرانی سورتیں) کسی ماہر استاد کو سنانا ضروری ہے۔"
        AppLanguage.ARABIC -> "تعكس خانات التحديد هنا تقدمك الذاتي في الحفظ والمراجعة فقط، ولا تُغني عن التسميع المنتظم والتحقق لدى شيخ متقن. احرص على الجمع يومياً بين الحفظ الجديد (السبق)، والربط القريب (السبقي)، والمراجعة القديمة (الدور)."
        AppLanguage.HINDI -> "यहाँ के चेकबॉक्स केवल आपकी स्व-रिपोर्ट की गई प्रगति दर्ज करते हैं, यह उस्ताद द्वारा प्रमाणित हिफ़्ज़ नहीं है। मज़बूत हिफ़्ज़ के लिए रोज़ाना सबक़ (नया पाठ), सबक़ी (हाल का दोहराव) और दोहर/मंज़िल किसी योग्य शिक्षक को सुनाना आवश्यक है।"
        AppLanguage.ENGLISH -> "Checkboxes below track self-reported study progress only and do not represent teacher-verified memorization. Follow the classical discipline of Sabaq (new portion), Sabqi (recent revision), and Dhor (older revision), and have each portion verified by a qualified teacher."
    }
}
