package com.example.data.seerah

internal object SeerahBooksCatalogPart3 {
    val books: List<SeerahReferenceBook> = listOf(
        // BOOK 7: Seerat-ul-Mustafa (3 Volumes) — Maulana Muhammad Idris Kandhlawi
        SeerahReferenceBook(
            id = "book_seerat_ul_mustafa",
            orderIndex = 7,
            title = localized4(
                "Seerat-ul-Mustafa ﷺ (Complete 3 Volumes)",
                "سیرت المصطفیٰ ﷺ (مکمل 3 جلدیں — مستند اردو سیرت)",
                "سيرة المصطفى ﷺ (٣ مجلدات)",
                "सीरत-उल-मुस्तफ़ा ﷺ (संपूर्ण 3 खंड)"
            ),
            originalTitle = "سیرت المصطفیٰ ﷺ — مولانا محمد ادریس کاندھلویؒ",
            author = localized4(
                "Maulana Muhammad Idris Kandhlawi (1899–1974 CE)",
                "شیخ التفسیر مولانا محمد ادریس کاندھلوی رحمہ اللہ (1899–1974ء)",
                "الشيخ المحدث محمد إدريس الكاندهلوي رحمه الله",
                "मौलाना मुहम्मद इदरीस कांधलवी (1899–1974 ई.)"
            ),
            eraAndYear = localized4(
                "20th Century (1940s–1950s) • Classic Hadith-Grounded Urdu Seerah Masterpiece",
                "بیسویں صدی • محدثانہ انداز اور پُراثر اردو اسلوب میں بے حد مقبول سیرت",
                "القرن العشرون • سيرة أردية مشهورة مبنية على الحديث والتفسير",
                "20वीं सदी • हदीस और तफ़सीर पर आधारित अत्यंत लोकप्रिय उर्दू सीरत"
            ),
            volumesInfo = localized4(
                "3 Comprehensive Volumes (Urdu & English Editions Available)",
                "3 جامع جلدیں • مکمل حیاتِ طیبہ، معجزات، غزوات اور ازواجِ مطہرات",
                "٣ مجلدات شاملة • متوفرة بالأردية والإنجليزية",
                "3 विस्तृत खंड (उर्दू और अंग्रेज़ी में उपलब्ध)"
            ),
            tier = SourceCredibilityTier.TIER_3_SCHOLARLY_BIOGRAPHY,
            summary = localized4(
                "One of the most beloved and widely taught Urdu biographies of the Prophet ﷺ. Written by a towering Hadith and Tafsir scholar, Seerat-ul-Mustafa weaves Sahih al-Bukhari, Sahih Muslim, Sunan al-Kubra of al-Bayhaqi, Dala'il an-Nubuwwah, and classical Tafasir into a devotional yet thoroughly referenced three-volume life of the Messenger of Allah ﷺ.",
                "اردو زبان کی مقبول ترین اور روح پرور مستند کتبِ سیرت میں سے ایک۔ شیخ التفسیر و الحدیث مولانا محمد ادریس کاندھلویؒ نے صحیح بخاری، صحیح مسلم، دلائل النبوۃ للبیہقی، زاد المعاد اور مستند تفاسیر کی روشنی میں تین جلدوں میں حیاتِ طیبہ کو نہایت مؤثر، دلنشین اور باحوالہ انداز میں مرتب فرمایا ہے۔",
                "من أشهر كتب السيرة بالأردية وأكثرها قبولاً، ألفه عالم في الحديث والتفسير مستنداً إلى الصحيحين ودلائل النبوة للبيهقي وزاد المعاد بأسلوب علمي وروحي مؤثر.",
                "हदीस और तफ़सीर के महान विद्वान मौलाना इदरीस कांधलवी द्वारा रचित तीन-खंडीय प्रामाणिक सीरत, जो सहीह बुख़ारी, मुस्लिम और दलाइल-उन-नुबुव्वत के सटीक संदर्भों से सुसज्जित है।"
            ),
            methodologyAndAuthenticity = localized4(
                "Authored by a specialist in Hadith and Quranic exegesis (author of Ma'arif-ul-Quran & At-Ta'liq as-Sabih on Mishkat). Combines classical Muhaddith precision with reverent clarity, citing the exact Arabic primary works throughout all three volumes.",
                "مشہور محدث و مفسر کی تالیف جو قدیم عربی کتبِ حدیث و سیرت (صحاحِ ستہ، دلائل النبوۃ، الشفاء، المواہب اللدنیہ، زاد المعاد) کے عین مطابق اور مکمل حوالوں سے مزین ہے۔",
                "تأليف محدث ومفسر متمكن يجمع بين التحقيق الحديثي والتأثير الإيماني مع الإحالة الدقيقة إلى أمهات الكتب.",
                "प्रमुख मुहद्दिस व मुफ़स्सिर द्वारा लिखित, जिसमें हर घटना के लिए मूल अरबी हदीस और सीरत ग्रंथों का सटीक संदर्भ दिया गया है।"
            ),
            coveredEras = SeerahEra.entries,
            chapters = listOf(
                SeerahBookChapter(
                    number = 1,
                    title = localized4(
                        "Volume 1: Birth, Youth, Revelation, Makkah Persecution, Isra-Mi'raj & Hijrah",
                        "جلد اول: ولادت، نبوت، مکی دور کے مصائب، معراج اور ہجرتِ مدینہ",
                        "المجلد الأول: المولد والبعثة والعهد المكي والمعراج والهجرة",
                        "खंड 1: जन्म, नुबुव्वत, मक्का का दौर, मिराज और हिजरत"
                    ),
                    volumeOrRef = localized4(
                        "Seerat-ul-Mustafa Vol. 1 • Pre-Islamic World through Arrival in Madinah",
                        "سیرت المصطفیٰ جلد 1 • قبل از اسلام دنیا کی حالت سے مدینہ منورہ آمد تک",
                        "سيرة المصطفى ج١ • من المولد والبعثة حتى الوصول إلى المدينة",
                        "सीरत-उल-मुस्तफ़ा खंड 1 • जन्म से मदीना आगमन तक"
                    ),
                    content = localized4(
                        "Opens with the spiritual darkness of the world before the Prophet's ﷺ advent, then unfolds his blessed birth, fostering, youth, truthfulness, first revelation in Cave Hira, the trials of early Muslims, the two migrations to Abyssinia, the conversion of Hamzah and Umar (RA), the Boycott, Ta'if, the detailed authenticated narrations of Isra & Mi'raj, the Aqabah pledges, and the Hijrah to Madinah.",
                        "جلد اول میں بعثت سے قبل عالمِ انسانیت کی حالتِ زار، ولادتِ نبوی، رضاعت و طفولیت، غارِ حرا میں نزولِ وحی، سابقون الاولون کی استقامت، ہجرتِ حبشہ، اسلامِ حمزہ و عمرؓ، شعبِ ابی طالب، سفرِ طائف، اسراء و معراج کی مستند تفصیل، بیعتِ عقبہ اور ہجرتِ مدینہ کے تمام واقعات مفصل طور پر بیان کیے گئے ہیں۔",
                        "يعرض حال العالم قبل البعثة ثم المولد والنشأة وبدء الوحي وابتلاء الصحابة والهجرة إلى الحبشة والطائف والإسراء والمعراج والهجرة إلى المدينة.",
                        "खंड 1 में इस्लाम पूर्व विश्व की स्थिति, नबी ﷺ का जन्म, पहली वह्य, हबशा हिजरत, ताइफ़, मिराज और मदीना की हिजरत का हृदयस्पर्शी व प्रामाणिक विवरण है।"
                    ),
                    keyReferences = listOf("Seerat-ul-Mustafa Vol. 1", "Dala'il an-Nubuwwah al-Bayhaqi"),
                    relatedEras = listOf(SeerahEra.BEFORE_PROPHETHOOD, SeerahEra.BEGINNING_OF_REVELATION, SeerahEra.EARLY_MAKKAH, SeerahEra.IMPORTANT_MAKKAH_EVENTS, SeerahEra.HIJRAH_TO_MADINAH)
                ),
                SeerahBookChapter(
                    number = 2,
                    title = localized4(
                        "Volume 2: Madinah Establishment, Badr, Uhud, Khandaq, Hudaybiyyah & Khaybar",
                        "جلد دوم: مدنی دور، بدر، احد، خندق، صلحِ حدیبیہ اور غزوہ خیبر",
                        "المجلد الثاني: تأسيس المجتمع المدني وبدر وأحد والخندق والحديبية وخيبر",
                        "खंड 2: मदीना समाज, बद्र, उहुद, ख़ंदक़, हुदैबिया और ख़ैबर"
                    ),
                    volumeOrRef = localized4(
                        "Seerat-ul-Mustafa Vol. 2 • 1 AH to 7 AH (Including Quranic Tafsir Context of Battles)",
                        "سیرت المصطفیٰ جلد 2 • 1ھ تا 7ھ (غزوات کے ساتھ متعلقہ قرآنی آیات کی تفسیری وضاحت)",
                        "سيرة المصطفى ج٢ • من السنة الأولى إلى السابعة للهجرة مع السياق القرآني",
                        "सीरत-उल-मुस्तफ़ा खंड 2 • 1 से 7 हिजरी तक क़ुरआनी संदर्भों सहित"
                    ),
                    content = localized4(
                        "A unique strength of Volume 2 is how Maulana Kandhlawi links every Madinah event directly with the Quranic Surahs revealed about it—Surah al-Anfal for Badr, Surah Aal-e-Imran for Uhud, Surah al-Ahzab for the Trench, Surah an-Nur for the defense of Aishah (RA), and Surah al-Fath for Hudaybiyyah—giving readers deep spiritual and scholarly insight.",
                        "جلد دوم کی نمایاں خصوصیت یہ ہے کہ مصنف ہر مدنی واقعے کو اس پر نازل ہونے والی قرآنی سورتوں کے ساتھ جوڑ کر سمجھاتے ہیں—غزوہ بدر کے ساتھ سورۃ الانفال، احد کے ساتھ سورہ آلِ عمران، خندق کے ساتھ سورۃ الاحزاب، اور حدیبیہ کے ساتھ سورۃ الفتح کی آیات کا شانِ نزول اور مکمل تاریخی پس منظر بیان کیا گیا ہے۔",
                        "يمتاز المجلد الثاني بربط كل حدث مدني بالسور القرآنية النازلة فيه كالأنفال وآل عمران والأحزاب والفتح، مما يمنح القارئ فهماً عميقاً للسيرة والتفسير معاً.",
                        "खंड 2 की विशेषता यह है कि यह मदीना की हर घटना को उससे जुड़ी क़ुरआनी सूरतों (अनफ़ाल, आले-इमरान, अहज़ाब, फ़त्ह) के साथ जोड़कर गहराई से समझाता है।"
                    ),
                    keyReferences = listOf("Seerat-ul-Mustafa Vol. 2", "Quran Surahs 3, 8, 33, 48"),
                    relatedEras = listOf(SeerahEra.MADINAH_PERIOD, SeerahEra.BATTLES_EXPEDITIONS)
                ),
                SeerahBookChapter(
                    number = 3,
                    title = localized4(
                        "Volume 3: Conquest of Makkah, Tabuk, Farewell Hajj, Passing, Miracles & Noble Household",
                        "جلد سوم: فتحِ مکہ، تبوک، حجۃ الوداع، وصالِ مبارک، معجزات اور ازواجِ مطہرات",
                        "المجلد الثالث: فتح مكة وتبوك وحجة الوداع والوفاة والمعجزات وأمهات المؤمنين",
                        "खंड 3: मक्का विजय, तबूक, अंतिम हज, वफ़ात, मोजिज़ात और परिवार"
                    ),
                    volumeOrRef = localized4(
                        "Seerat-ul-Mustafa Vol. 3 • 8 AH–11 AH + Shama'il, Miracles, Wives & Children of the Prophet ﷺ",
                        "سیرت المصطفیٰ جلد 3 • 8ھ تا 11ھ، خصائص و معجزاتِ نبوی، شمائل، ازواجِ مطہرات اور اولادِ پاک",
                        "سيرة المصطفى ج٣ • من فتح مكة إلى الوفاة، ثم المعجزات والشمائل وآل البيت",
                        "सीरत-उल-मुस्तफ़ा खंड 3 • मक्का विजय से वफ़ात, मोजिज़ात और अहले-बैत"
                    ),
                    content = localized4(
                        "Covers the triumph of Makkah, Hunayn, Tabuk, Year of Delegations, the complete Farewell Pilgrimage, and the moving final days of the Prophet ﷺ, followed by rich thematic chapters on his authenticated miracles, Shama'il (noble traits), daily worship, and the biographies of all Mothers of the Believers (Azwaj-e-Mutahharat) and his noble children.",
                        "جلد سوم میں فتحِ مکہ، حنین، تبوک، عام الوفود، حجۃ الوداع اور وصالِ نبوی ﷺ کے بعد نہایت قیمتی مستقل ابواب شامل ہیں: معجزاتِ نبوی ﷺ، شمائل و اخلاقِ کریمہ، معمولاتِ عبادت، اور تمام امہات المؤمنین و اولادِ رسول ﷺ کے مفصل سوانحی حالات۔",
                        "يغطي فتح مكة وحنين وتبوك وحجة الوداع والوفاة، ثم يفرد أبواباً وافية للمعجزات والشمائل وسير أمهات المؤمنين وأبناء النبي ﷺ.",
                        "खंड 3 में मक्का विजय, तबूक, अंतिम हज व वफ़ात के साथ-साथ मोजिज़ात, शमाइल और नबी ﷺ की पाक पत्नियों व संतानों का विस्तृत जीवन परिचय है।"
                    ),
                    keyReferences = listOf("Seerat-ul-Mustafa Vol. 3", "Ash-Shifa by Qadi Iyad"),
                    relatedEras = listOf(SeerahEra.TREATIES_EVENTS, SeerahEra.CHARACTER_PERSONAL_LIFE)
                )
            ),
            externalLinks = listOf(
                SeerahBookExternalLink(
                    label = localized4(
                        "Browse Seerat-ul-Mustafa (3 Volumes, Urdu & English) on Internet Archive",
                        "سیرت المصطفیٰ ﷺ (مکمل 3 جلدیں، اردو و انگریزی) انٹرنیٹ آرکائیو پر دیکھیں",
                        "تصفح سيرة المصطفى (٣ مجلدات) على أرشيف الإنترنت",
                        "इंटरनेट आर्काइव पर सीरत-उल-मुस्तफ़ा (3 खंड) देखें"
                    ),
                    platform = "Internet Archive",
                    url = "https://archive.org/search?query=Seerat+ul+Mustafa+Idris+Kandhlawi",
                    linkType = SeerahLinkType.DIGITAL_LIBRARY_RECORD
                )
            ),
            languagesAvailable = localized4(
                "Urdu (Original 3 Vols.) & English Translation",
                "اردو (اصل 3 جلدیں) اور انگریزی ترجمہ",
                "الأردية (الأصل في ٣ مجلدات) والإنجليزية",
                "उर्दू (मूल 3 खंड) और अंग्रेज़ी अनुवाद"
            ),
            publisherOrLibrary = localized4(
                "Maktabah-tul-Madinah / Zamzam Publishers / Internet Archive",
                "مکتبۂ علمیہ / انٹرنیٹ آرکائیو",
                "دور النشر الإسلامية / أرشيف الإنترنت",
                "इस्लामी प्रकाशन एवं इंटरनेट आर्काइव"
            )
        ),

        // BOOK 8: Rahmatul-lil-Alameen (3 Volumes) — Qazi Muhammad Sulaiman Mansoorpuri
        SeerahReferenceBook(
            id = "book_rahmatul_lil_alameen",
            orderIndex = 8,
            title = localized4(
                "Rahmatul-lil-Alameen (Mercy for the Worlds — 3 Volumes)",
                "رحمۃ للعالمین ﷺ (مکمل 3 جلدیں — تحقیقی سیرت)",
                "رحمة للعالمين ﷺ (٣ مجلدات)",
                "रहमतुल्लिल-आलमीन ﷺ (संपूर्ण 3 खंड)"
            ),
            originalTitle = "رحمۃ للعالمین ﷺ — قاضی محمد سلیمان سلمان منصورپوریؒ",
            author = localized4(
                "Qazi Muhammad Sulaiman Salman Mansoorpuri (1867–1930 CE)",
                "قاضی محمد سلیمان سلمان منصورپوری رحمہ اللہ (1867–1930ء)",
                "القاضي محمد سليمان المنصورفوري رحمه الله",
                "क़ाज़ी मुहम्मद सुलेमान सलमान मंसूरपुरी (1867–1930 ई.)"
            ),
            eraAndYear = localized4(
                "Early 20th Century (1911–1925 CE) • Celebrated Chronological & Analytical Seerah Reference",
                "1911ء تا 1925ء • مستند تواریخ، جداول اور مکتوباتِ نبوی پر مبنی معروف کتابِ سیرت",
                "بدايات القرن العشرين • مرجع مشهور بدقة التواريخ والوثائق والرسائل النبوية",
                "20वीं सदी की शुरुआत • सटीक तिथियों और ऐतिहासिक तालिकाओं के लिए प्रसिद्ध"
            ),
            volumesInfo = localized4(
                "3 Detailed Volumes (Urdu & English Translation Available)",
                "3 مفصل جلدیں • سوانح، تاریخ، مکتوبات، انساب اور دلائلِ رحمت",
                "٣ مجلدات مفصلة • بالأردية والإنجليزية",
                "3 विस्तृत खंड (उर्दू और अंग्रेज़ी में उपलब्ध)"
            ),
            tier = SourceCredibilityTier.TIER_3_SCHOLARLY_BIOGRAPHY,
            summary = localized4(
                "A widely cited three-volume reference work praised even by Maulana Mubarakpuri in Ar-Raheeq Al-Makhtum for its extraordinary chronological tables, precise lunar-solar date conversions, analysis of the Prophet's ﷺ diplomatic letters to world emperors, thorough genealogy of Banu Hashim and the Prophet's ﷺ family, and compelling proof of the Prophet's ﷺ universal mercy.",
                "تین جلدوں پر مشتمل نہایت معتبر تحقیقی کتابِ سیرت، جس کے مستند تاریخی جداول اور قمری و شمسی تاریخوں کی تطبیق سے خود 'الرحیق المختوم' کے مصنف نے بھی استفادہ کیا۔ اس میں مکمل سوانح، بادشاہوں کے نام مکتوباتِ نبوی، خاندانِ نبوت و ازواجِ مطہرات کے شجرے اور آپ ﷺ کی عالمگیر رحمت کے عقلی و نقلی دلائل نہایت عمدگی سے جمع کیے گئے ہیں۔",
                "موسوعة سيرية موثقة في ثلاثة مجلدات اشتُهرت بجداولها التاريخية الدقيقة وتحقيق الرسائل النبوية والأنساب، وقد اعتمد عليها الشيخ المباركفوري في الرحيق المختوم.",
                "तीन खंडों की प्रसिद्ध शोध पुस्तक, जिसकी सटीक तिथि-तालिकाओं और सम्राटों को लिखे पत्रों के विश्लेषण का उपयोग 'अर-रहीक़ अल-मख़्तूम' में भी किया गया है।"
            ),
            methodologyAndAuthenticity = localized4(
                "Written by a renowned jurist and judge (Qazi), bringing courtroom-grade documentary precision to dates, treaties, letters, names of participants, and cross-examination of historical claims.",
                "ایک ممتاز قاضی و محقق کی تالیف جو تاریخوں، معاہدوں، خطوط اور تاریخی شواہد کو عدالتی و تحقیقی باریک بینی سے جانچتی ہے اور ضعیف الزامات کا مستند جواب دیتی ہے۔",
                "مؤلفه قاضٍ ومؤرخ متمرس طبّق منهج التحقيق التوثيقي الدقيق في التواريخ والمعاهدات والمكاتبات.",
                "एक प्रसिद्ध न्यायाधीश (क़ाज़ी) द्वारा लिखित, जिसमें ऐतिहासिक तिथियों, संधियों और दस्तावेज़ों का सूक्ष्म प्रमाणन किया गया है।"
            ),
            coveredEras = SeerahEra.entries,
            chapters = listOf(
                SeerahBookChapter(
                    number = 1,
                    title = localized4(
                        "Volume 1: Complete Chronological Biography from Birth to Passing",
                        "جلد اول: ولادت سے وصال تک مکمل مرتب سوانحِ حیات اور اہم تاریخیں",
                        "المجلد الأول: السيرة الزمنية الكاملة من المولد إلى الوفاة",
                        "खंड 1: जन्म से वफ़ात तक पूर्ण क्रमबद्ध जीवनी"
                    ),
                    volumeOrRef = localized4(
                        "Rahmatul-lil-Alameen Vol. 1 • Makkah & Madinah Chronology + Diplomatic Letters",
                        "رحمۃ للعالمین جلد 1 • مکی و مدنی دور، غزوات، سلاطین کو خطوط اور حجۃ الوداع",
                        "رحمة للعالمين ج١ • السيرة الكاملة والمكاتبات النبوية",
                        "रहमतुल्लिल-आलमीन खंड 1 • मक्का-मदीना इतिहास और राजनयिक पत्र"
                    ),
                    content = localized4(
                        "Presents a clear, verified chronological narrative of the Prophet's ﷺ 63-year life with exact Hijri and Gregorian equivalents, documenting the peaceful spread of Islam, the wisdom behind defensive battles (showing total casualties across all battles were extraordinarily small compared to ancient wars), and the texts and responses of the Prophet's ﷺ letters to rulers.",
                        "جلد اول میں رسول اللہ ﷺ کی 63 سالہ حیاتِ طیبہ کو ہجری و عیسوی تاریخوں کی عمدہ تطبیق کے ساتھ بیان کیا گیا ہے۔ مصنف نے اعداد و شمار کے ذریعے ثابت کیا کہ عہدِ نبوی کے تمام دفاعی غزوات میں انسانی جانوں کا تحفظ کس قدر ملحوظ رکھا گیا، اور سلاطینِ عالم کو لکھے گئے تمام خطوط کے متن و جوابات محفوظ کیے ہیں۔",
                        "يعرض سيرة الثلاثة والستين عاماً بضبط التواريخ الهجرية والميلادية، مع توثيق نصوص الرسائل للملوك وإظهار الرحمة النبوية في الغزوات.",
                        "खंड 1 में नबी ﷺ के 63 वर्षीय जीवन का हिजरी-ईस्वी तिथियों सहित प्रमाणित क्रम, युद्धों में मानव जीवन की रक्षा और शासकों को भेजे पत्रों का विवरण है।"
                    ),
                    keyReferences = listOf("Rahmatul-lil-Alameen Vol. 1"),
                    relatedEras = listOf(SeerahEra.BEFORE_PROPHETHOOD, SeerahEra.HIJRAH_TO_MADINAH, SeerahEra.BATTLES_EXPEDITIONS, SeerahEra.TREATIES_EVENTS)
                ),
                SeerahBookChapter(
                    number = 2,
                    title = localized4(
                        "Volume 2: Noble Lineage, Ahl al-Bayt, Azwaj-e-Mutahharat & Verified Genealogies",
                        "جلد دوم: نسبِ مبارک، اہلِ بیت، ازواجِ مطہرات اور خاندانِ نبوی کی مستند تحقیق",
                        "المجلد الثاني: النسب الطاهر وأهل البيت وأمهات المؤمنين",
                        "खंड 2: पावन वंश, अहले-बैत और नबी ﷺ का परिवार"
                    ),
                    volumeOrRef = localized4(
                        "Rahmatul-lil-Alameen Vol. 2 • Family Trees, Mothers of the Believers, Children & Companions",
                        "رحمۃ للعالمین جلد 2 • شجرہ نسب، امہات المؤمنین، اولادِ اطہار اور بنو ہاشم کا تذکرہ",
                        "رحمة للعالمين ج٢ • الأنساب وأمهات المؤمنين وأولاد النبي ﷺ",
                        "रहमतुल्लिल-आलमीन खंड 2 • वंशावली और पारिवारिक जीवन"
                    ),
                    content = localized4(
                        "Contains meticulous biographical profiles of the Prophet's ﷺ parents, grandparents, uncles, aunts, all eleven Mothers of the Believers (explaining the historical, humanitarian, and social context of each marriage), his four noble daughters (Zaynab, Ruqayyah, Umm Kulthum, Fatimah RA) and sons, and verified chronological tables of every key milestone.",
                        "جلد دوم میں والدینِ کریمین، اجداد، اعمام، تمام ازواجِ مطہرات (اور ہر نکاح کی تاریخی، انسانی و معاشرتی حکمت)، چاروں صاحبزادیوں (حضرت زینب، رقیہ، ام کلثوم، فاطمہ رضی اللہ عنہن) اور صاحبزادگان کے مستند حالات اور تاریخی جداول نہایت تحقیق سے درج کیے گئے ہیں۔",
                        "يضم تراجم دقيقة للآباء والأعمام وأمهات المؤمنين وحكم زواجهن، وأبناء النبي ﷺ وبناته، مع جداول تاريخية محققة.",
                        "खंड 2 में नबी ﷺ के माता-पिता, दादा, चाचा, सभी पत्नियों (विवाह के मानवीय-सामाजिक कारणों सहित) और संतानों का सटीक जीवन परिचय है।"
                    ),
                    keyReferences = listOf("Rahmatul-lil-Alameen Vol. 2"),
                    relatedEras = listOf(SeerahEra.BEFORE_PROPHETHOOD, SeerahEra.CHARACTER_PERSONAL_LIFE)
                ),
                SeerahBookChapter(
                    number = 3,
                    title = localized4(
                        "Volume 3: Universal Mercy, Rights of Humanity & Proofs of Prophethood",
                        "جلد سوم: رحمتِ عالم ﷺ، حقوقِ انسانی اور دلائلِ نبوت",
                        "المجلد الثالث: الرحمة العالمية وحقوق الإنسان ودلائل النبوة",
                        "खंड 3: सार्वभौमिक दया, मानवाधिकार और नुबुव्वत के प्रमाण"
                    ),
                    volumeOrRef = localized4(
                        "Rahmatul-lil-Alameen Vol. 3 • Mercy to Children, Women, Slaves, Animals, Enemies & All Nations",
                        "رحمۃ للعالمین جلد 3 • خواتین، غلاموں، بچوں، جانوروں اور دشمنوں پر رحمتِ نبوی ﷺ",
                        "رحمة للعالمين ج٣ • مظاهر الرحمة النبوية للمجتمع والإنسانية",
                        "रहमतुल्लिल-आलमीन खंड 3 • मानवता और समस्त सृष्टि पर दया"
                    ),
                    content = localized4(
                        "Demonstrates how the Quranic declaration 'We have not sent you except as a mercy to all the worlds' (21:107) manifested in every sphere of life—lifting women to inheritance and dignity, systematically ending slavery through emancipation ethics, protecting animals and trees, establishing religious freedom, and pardoning bitter enemies.",
                        "جلد سوم میں قرآنی آیت 'وَمَا أَرْسَلْنَاكَ إِلَّا رَحْمَةً لِّلْعَالَمِينَ' کی عملی تفسیر پیش کی گئی ہے: خواتین کو وراثت و عزت دینا، غلامی کے خاتمے کا تدریجی و مؤثر نظام، بچوں و یتیموں کی کفالت، جانوروں اور درختوں پر شفقت، مذہبی آزادی اور جانی دشمنوں کو معاف فرمانے کے لازوال واقعات۔",
                        "يبين التجلي العملي للرحمة المهداة في تكريم المرأة وتحرير الرقيق والرفق بالحيوان وحماية البيئة والتسامح الديني.",
                        "खंड 3 में क़ुरआन की आयत 'रहमतुल्लिल-आलमीन' की व्यावहारिक व्याख्या है—महिला अधिकार, दासता का उन्मूलन, जीव-दया और शत्रुओं को क्षमा।"
                    ),
                    keyReferences = listOf("Quran 21:107", "Rahmatul-lil-Alameen Vol. 3"),
                    relatedEras = listOf(SeerahEra.CHARACTER_PERSONAL_LIFE, SeerahEra.MADINAH_PERIOD)
                )
            ),
            externalLinks = listOf(
                SeerahBookExternalLink(
                    label = localized4(
                        "Browse Rahmatul-lil-Alameen (3 Volumes, Urdu & English) on Internet Archive",
                        "رحمۃ للعالمین ﷺ (3 جلدیں، اردو و انگریزی) انٹرنیٹ آرکائیو پر دیکھیں",
                        "تصفح كتاب رحمة للعالمين (٣ مجلدات) على أرشيف الإنترنت",
                        "इंटरनेट आर्काइव पर रहमतुल्लिल-आलमीन (3 खंड) देखें"
                    ),
                    platform = "Internet Archive",
                    url = "https://archive.org/search?query=Rahmatul+lil+Alameen+Mansoorpuri",
                    linkType = SeerahLinkType.DIGITAL_LIBRARY_RECORD
                )
            ),
            languagesAvailable = localized4(
                "Urdu (Original 3 Vols.) & English Translation",
                "اردو (اصل 3 جلدیں) اور انگریزی ترجمہ",
                "الأردية (الأصل في ٣ مجلدات) والإنجليزية",
                "उर्दू (मूल 3 खंड) और अंग्रेज़ी अनुवाद"
            ),
            publisherOrLibrary = localized4(
                "Darussalam / Classic South Asian Seerah Editions",
                "دارالسلام / مستند کتبِ سیرت ناشرین",
                "دار السلام / أرشيف الإنترنت",
                "दारुस्सलाम एवं डिजिटल आर्काइव"
            )
        ),

        // BOOK 9: Al-Bidayah wan-Nihayah — As-Sirah an-Nabawiyyah (Imam Ibn Kathir)
        SeerahReferenceBook(
            id = "book_ibn_kathir_seerah",
            orderIndex = 9,
            title = localized4(
                "As-Sirah an-Nabawiyyah (from Al-Bidayah wan-Nihayah)",
                "السیرۃ النبویہ لابنِ کثیر (البدایہ والنہایہ — 4 جلدیں)",
                "السيرة النبوية للإمام الحافظ ابن كثير (من البداية والنهاية)",
                "अस-सीरह अन-नबविया — इमाम इब्न कसीर (अल-बिदाया वन-निहाया)"
            ),
            originalTitle = "السيرة النبوية — الإمام الحافظ عماد الدين إسماعيل بن كثير",
            author = localized4(
                "Imam Hafiz Imad al-Din Ismail ibn Kathir (701–774 AH)",
                "امام حافظ عمادالدین اسماعیل بن کثیر رحمہ اللہ (701–774ھ)",
                "الإمام الحافظ عماد الدين إسماعيل بن عمر بن كثير (ت ٧٧٤ هـ)",
                "इमाम हाफ़िज़ इब्न कसीर (701–774 हि.)"
            ),
            eraAndYear = localized4(
                "8th Century AH (~1365 CE) • Masterpiece of Hadith-Verified Classical Historical Criticism",
                "آٹھویں صدی ہجری • محدثانہ تنقید اور سند کی جانچ پر مبنی جامع کلاسیکی سیرت",
                "القرن الثامن الهجري • السيرة النبوية المحققة بنقد المحدثين",
                "आठवीं सदी हिजरी • हदीस-आलोचना से प्रमाणित प्राचीन सीरत ग्रंथ"
            ),
            volumesInfo = localized4(
                "4 Volumes (Extracted from Al-Bidayah wan-Nihayah; Arabic, English & Urdu Editions)",
                "4 ضخیم جلدیں (البدایہ والنہایہ کا حصہ سیرت — اردو، عربی اور انگریزی میں دستیاب)",
                "٤ مجلدات (مستلة من البداية والنهاية) • بالعربية والإنجليزية والأردية",
                "4 खंड (अल-बिदाया वन-निहाया से संकलित — उर्दू, अरबी, अंग्रेज़ी)"
            ),
            tier = SourceCredibilityTier.TIER_2_CLASSICAL_SEERAH,
            summary = localized4(
                "Written by the celebrated commentator of the Quran (Tafsir Ibn Kathir), this four-volume Seerah brings together Ibn Ishaq, al-Bayhaqi, al-Bukhari, Muslim, and Ahmad—and critically examines the chain of narration (Isnad) of every single report so the reader clearly knows which details are Sahih (authentic) and which are weak or unverified.",
                "مشہور مفسرِ قرآن امام حافظ ابن کثیرؒ کی چار جلدوں پر مشتمل عظیم کتابِ سیرت۔ اس کی منفرد خوبی یہ ہے کہ مصنف ابن اسحاق، بیہقی، بخاری، مسلم اور مسند احمد کی تمام روایات جمع کر کے ہر روایت کی سند پر محدثانہ حکم لگاتے ہیں تاکہ قاری کو واضح معلوم ہو جائے کہ کون سی روایت صحیح ہے اور کون سی ضعیف۔",
                "سيرة حافلة لصاحب التفسير المشهور، يجمع فيها روايات ابن إسحاق والبيهقي والصحيحين والمسند ثم يمحّص الأسانيد ويبيّن الصحيح من الضعيف والغريب بدقة الحفاظ.",
                "प्रसिद्ध क़ुरआन व्याख्याकार इमाम इब्न कसीर की चार-खंडीय सीरत, जिसमें हर ऐतिहासिक कथा की सनद (श्रृंखला) की जाँच करके सहीह और कमज़ोर रिपोर्टों को स्पष्ट अलग किया गया है।"
            ),
            methodologyAndAuthenticity = localized4(
                "Hafiz Ibn Kathir was a foremost Hadith master (Hafiz). Whenever a famous Seerah story lacks an authentic chain, he explicitly alerts the reader while anchoring the narrative in Sahih al-Bukhari, Sahih Muslim, and Quranic verses.",
                "امام ابن کثیرؒ بلند پایہ حافظِ حدیث تھے۔ جہاں کسی مشہور تاریخی قصے کی سند کمزور ہو وہ فوراً تنبیہ کر دیتے ہیں اور اصل بنیاد قرآن اور صحیحین پر رکھتے ہیں۔",
                "منهج حديثي نقدي صارم ينبه القارئ على الأسانيد الضعيفة والمنقطعة ويبني أصول السيرة على القرآن والحديث الصحيح.",
                "इब्न कसीर एक उच्चकोटि के हदीस-विशेषज्ञ थे; वे हर कमज़ोर कथा पर स्पष्ट चेतावनी देते हैं और क़ुरआन व सहीह हदीस को आधार बनाते हैं।"
            ),
            coveredEras = SeerahEra.entries,
            chapters = listOf(
                SeerahBookChapter(
                    number = 1,
                    title = localized4(
                        "Vol. 1: Verified Ancestry, Birth, Childhood & First Revelation with Isnad Evaluation",
                        "جلد 1: نسب، ولادت، بچپن اور بدء الوحی کی روایات کی اسنادی تحقیق",
                        "المجلد الأول: النسب والمولد والنشأة وبدء الوحي مع نقد الأسانيد",
                        "खंड 1: वंश, जन्म, बचपन और पहली वह्य की सनद-जाँच"
                    ),
                    volumeOrRef = localized4(
                        "As-Sirah an-Nabawiyyah (Ibn Kathir) Vol. 1 • Birth through Early Makkah Da'wah",
                        "السیرۃ النبویہ ابن کثیر جلد 1 • ولادت سے ابتدائی مکی دعوت اور ہجرتِ حبشہ تک",
                        "السيرة النبوية لابن كثير ج١ • المولد حتى الهجرة إلى الحبشة",
                        "सीरत इब्न कसीर खंड 1 • जन्म से प्रारंभिक मक्का दावत तक"
                    ),
                    content = localized4(
                        "Carefully compares all early reports on the Prophet's ﷺ birth date, lineage, upbringing in Banu Sa'd, marriage to Khadijah (RA), and the coming of revelation in Cave Hira—clearly distinguishing unanimous Sahih facts from weak storyteller additions.",
                        "اس جلد میں ولادت کی تاریخ، نسبِ مبارک، بنو سعد میں پرورش، نکاحِ خدیجہؓ اور غارِ حرا میں پہلی وحی سے متعلق تمام قدیم روایات کا تقابل کر کے صحیح اور ضعیف روایات کو واضح طور پر الگ کیا گیا ہے۔",
                        "يقارن بدقة بين روايات المولد والرضاع وبدء الوحي، مميزاً الثابت الصحيح من الزيادات الضعيفة.",
                        "इसमें जन्म, परवरिश, ख़दीजा से विवाह और पहली वह्य की सभी प्राचीन कथाओं की तुलना करके सहीह तथ्यों को अलग किया गया है।"
                    ),
                    keyReferences = listOf("Al-Bidayah wan-Nihayah Vols. 2–3 (Ibn Kathir)"),
                    relatedEras = listOf(SeerahEra.BEFORE_PROPHETHOOD, SeerahEra.BEGINNING_OF_REVELATION, SeerahEra.EARLY_MAKKAH)
                ),
                SeerahBookChapter(
                    number = 2,
                    title = localized4(
                        "Vol. 2: Isra-Mi'raj Synthesis, Hijrah & Year-by-Year Annals (1–4 AH)",
                        "جلد 2: اسراء و معراج کی تمام روایات کا جامع مطالعہ، ہجرت اور 1 تا 4 ہجری کے واقعات",
                        "المجلد الثاني: جمع روايات الإسراء والمعراج والهجرة وحوادث السنوات ١–٤ هـ",
                        "खंड 2: मिराज की सभी हदीसों का समन्वय, हिजरत और 1–4 हिजरी"
                    ),
                    volumeOrRef = localized4(
                        "As-Sirah an-Nabawiyyah (Ibn Kathir) Vol. 2 • Isra-Mi'raj, Hijrah, Badr & Uhud",
                        "السیرۃ النبویہ ابن کثیر جلد 2 • معراج، ہجرتِ مدینہ، بدر، احد اور 4ھ تک کے سالانہ واقعات",
                        "السيرة النبوية لابن كثير ج٢ • المعراج، الهجرة، بدر، أحد",
                        "सीरत इब्न कसीर खंड 2 • मिराज, हिजरत, बद्र और उहुद"
                    ),
                    content = localized4(
                        "Synthesizes all authentic narrations of Isra and Mi'raj across dozens of Companions, then adopts an exact year-by-year historical chronicle (Hawadith as-Sinin) beginning from 1 AH—documenting the Hijrah, Masjid an-Nabawi, change of Qiblah, Badr, and Uhud with full Quranic Tafsir cross-references.",
                        "اس جلد میں درجنوں صحابہ سے مروی اسراء و معراج کی تمام مستند روایات کو یکجا کر کے تحقیق پیش کی گئی ہے، پھر سنہ 1 ہجری سے سال بہ سال (حوادث السنین) کی ترتیب سے ہجرت، مسجدِ نبوی، تحویلِ قبلہ، بدر اور احد کے واقعات تفسیری حوالوں سمیت بیان کیے گئے ہیں۔",
                        "يجمع طرق حديث الإسراء والمعراج عن الصحابة، ثم يؤرخ للسنة الأولى حتى الرابعة للهجرة بترتيب سنوي محكم مع تفسير الآيات النازلة.",
                        "इसमें दर्जनों सहाबा से वर्णित मिराज की हदीसों का समन्वय और 1 से 4 हिजरी तक का वर्ष-वार प्रमाणित इतिहास दिया गया है।"
                    ),
                    keyReferences = listOf("Al-Bidayah wan-Nihayah Vol. 3–4 (Ibn Kathir)"),
                    relatedEras = listOf(SeerahEra.IMPORTANT_MAKKAH_EVENTS, SeerahEra.HIJRAH_TO_MADINAH, SeerahEra.MADINAH_PERIOD, SeerahEra.BATTLES_EXPEDITIONS)
                ),
                SeerahBookChapter(
                    number = 3,
                    title = localized4(
                        "Vols. 3 & 4: Khandaq to Farewell Pilgrimage, Passing & Encyclopedic Virtues",
                        "جلد 3 اور 4: خندق، حدیبیہ، فتحِ مکہ، تبوک، حجۃ الوداع، وصال اور خصائصِ نبوی ﷺ",
                        "المجلدان ٣–٤: الخندق والحديبية وفتح مكة وتبوك وحجة الوداع والوفاة والشمائل",
                        "खंड 3–4: ख़ंदक़ से मक्का विजय, अंतिम हज, वफ़ात और नबवी गुण"
                    ),
                    volumeOrRef = localized4(
                        "As-Sirah an-Nabawiyyah (Ibn Kathir) Vols. 3–4 • 5 AH–11 AH + Kitab ash-Shama'il & Dala'il",
                        "السیرۃ النبویہ ابن کثیر جلد 3 و 4 • 5ھ تا 11ھ، وصالِ مبارک، شمائل اور دلائلِ نبوت",
                        "السيرة النبوية لابن كثير ج٣–٤ • الأحداث من ٥ إلى ١١ هـ، الوفاة، الشمائل والدلائل",
                        "सीरत इब्न कसीर खंड 3–4 • 5–11 हिजरी, वफ़ात और शमाइल"
                    ),
                    content = localized4(
                        "Completes the year-by-year Madinah history from 5 AH to 11 AH (Khandaq, Hudaybiyyah, Khaybar, Conquest of Makkah, Hunayn, Tabuk, Delegations, Farewell Hajj, and Passing), concluding with Ibn Kathir's monumental thematic chapters on the Prophet's ﷺ physical description, sublime character, and authenticated miracles.",
                        "جلد سوم اور چہارم میں 5 ہجری سے 11 ہجری تک کے سالانہ واقعات—خندق، حدیبیہ، خیبر، فتحِ مکہ، حنین، تبوک، وفود، حجۃ الوداع اور وصالِ نبوی ﷺ—مکمل کر کے آخر میں شمائلِ نبوی، اخلاقِ کریمہ اور مستند معجزات پر ضخیم تحقیقی ابواب شامل کیے گئے ہیں۔",
                        "يتم حوادث السنوات من الخامسة إلى الحادية عشرة للهجرة، ويختم بأبواب موسوعية في الشمائل المحمدية ودلائل النبوة.",
                        "खंड 3 और 4 में 5 से 11 हिजरी तक की संपूर्ण घटनाएँ, अंतिम हज, वफ़ात तथा नबी ﷺ के शमाइल व मोजिज़ात का विस्तृत संकलन है।"
                    ),
                    keyReferences = listOf("Al-Bidayah wan-Nihayah Vols. 4–6 (Ibn Kathir)"),
                    relatedEras = listOf(SeerahEra.BATTLES_EXPEDITIONS, SeerahEra.TREATIES_EVENTS, SeerahEra.CHARACTER_PERSONAL_LIFE)
                )
            ),
            externalLinks = listOf(
                SeerahBookExternalLink(
                    label = localized4(
                        "Al-Bidaya wa al-Nihaya — Islam Museum Source Information",
                        "البدایہ والنہایہ — اسلام میوزیم (کتابی تعارف و کیٹلاگ)",
                        "البداية والنهاية لابن كثير — بطاقة المصدر في متحف الإسلام",
                        "अल-बिदाया वल-निहाया — इस्लाम म्यूज़ियम स्रोत कैटलॉग"
                    ),
                    platform = "Islam Museum",
                    url = "https://www.islam.museum/en/source/al-bidaya-wal-nihaya/",
                    linkType = SeerahLinkType.CATALOGUE_INFO
                ),
                SeerahBookExternalLink(
                    label = localized4(
                        "Read Al-Bidayah wan-Nihayah (Arabic) on Al-Maktabah Al-Shamela",
                        "المکتبۃ الشاملہ پر البدایہ والنہایہ (عربی) پڑھیں",
                        "تصفح السيرة النبوية لابن كثير على المكتبة الشاملة",
                        "शामिला पर अरबी संस्करण देखें"
                    ),
                    platform = "Al-Shamela",
                    url = "https://shamela.ws/search?q=%D8%A7%D9%84%D8%B3%D9%8A%D8%B1%D8%A9+%D8%A7%D9%84%D9%86%D8%A8%D9%88%D9%8A%D8%A9+%D9%84%D8%A7%D8%A8%D9%86+%D9%83%D8%AB%D9%8A%D8%B1",
                    linkType = SeerahLinkType.FULL_TEXT_ONLINE
                )
            ),
            languagesAvailable = localized4(
                "Arabic (Original), English (4-Vol. Seerah Extract) & Urdu",
                "عربی (اصل)، اردو اور انگریزی (4 جلدیں)",
                "العربية (الأصل) والإنجليزية والأردية",
                "अरबी (मूल), अंग्रेज़ी और उर्दू"
            ),
            publisherOrLibrary = localized4(
                "Islam Museum Source Catalogue / Dar Hajar & Al-Shamela",
                "اسلام میوزیم کیٹلاگ / دار ہجر و الشاملہ",
                "متحف الإسلام / دار هجر والمكتبة الشاملة",
                "इस्लाम म्यूज़ियम कैटलॉग एवं अल-शामिला"
            )
        ),

        // BOOK 10: Sahih Muslim — Books of Iman, Virtues (Fada'il) & Jihad/Seerah
        SeerahReferenceBook(
            id = "book_sahih_muslim_seerah",
            orderIndex = 10,
            title = localized4(
                "Sahih Muslim — Books of Faith, Virtues, Jihad & Prophetic Seerah",
                "صحیح مسلم: کتبِ ایمان، فضائلِ نبوی ﷺ اور کتاب الجہاد والسیر",
                "صحيح مسلم: كتب الإيمان والفضائل والجهاد والسير",
                "सहीह मुस्लिम — ईमान, फ़ज़ाइल और किताब अल-जिहाद वल-सियर"
            ),
            originalTitle = "المسند الصحيح المختصر — الإمام مسلم بن الحجاج النيسابوري",
            author = localized4(
                "Imam Muslim ibn al-Hajjaj al-Naysaburi (204–261 AH)",
                "امام مسلم بن حجاج قشیری نیشاپوری رحمہ اللہ (204–261ھ)",
                "الإمام الحافظ أبو الحسين مسلم بن الحجاج النيسابوري (ت ٢٦١ هـ)",
                "इमाम मुस्लिम बिन अल-हज्जाज अल-नैसापुरी (204–261 हि.)"
            ),
            eraAndYear = localized4(
                "3rd Century AH (~865 CE) • Second Highest Tier-1 Authenticated Hadith Source",
                "تیسری صدی ہجری • صحیح بخاری کے ساتھ متفق علیہ بنیادی ماخذ (درجہ اول)",
                "القرن الثالث الهجري • أصح كتب الحديث بعد صحيح البخاري",
                "तीसरी सदी हिजरी • सहीह बुख़ारी के साथ सर्वोच्च प्रामाणिक हदीस स्रोत"
            ),
            volumesInfo = localized4(
                "Books 1, 15, 32, 43 & 44 • Complete Verified Seerah, Hajjat al-Wada & Shama'il Chains (Sunnah.com)",
                "کتب 1، 15، 32، 43 اور 44 • اسراء و معراج، بدر، حدیبیہ، حجۃ الوداع اور فضائلِ نبوی ﷺ",
                "الكتب ١، ١٥، ٣٢، ٤٣، ٤٤ • الإسراء والمعراج، المغازي، حجة الوداع والفضائل",
                "किताब 1, 15, 32, 43 व 44 • मिराज, ग़ज़वात, हज्जतुल वदा और नबवी गुण"
            ),
            tier = SourceCredibilityTier.TIER_1_QURAN_HADITH,
            summary = localized4(
                "Alongside Sahih al-Bukhari, Sahih Muslim forms the supreme Tier-1 pillar of authentic Seerah scholarship. Imam Muslim's unmatched editorial organization gathers all variant chains of an event in one place—preserving Jabir ibn Abdillah's complete long Hadith of the Farewell Pilgrimage (1218a), Anas's detailed narrations of Isra and Mi'raj (162a), Badr, Hudaybiyyah, Conquest of Makkah, Hunayn, the Prophet's ﷺ unmatched mercy (2599), and his noble lineage (2276).",
                "صحیح بخاری کے ساتھ صحیح مسلم سیرتِ نبوی ﷺ کا بلند ترین بنیادی ماخذ (درجہ اول) ہے۔ امام مسلمؒ کی منفرد علمی ترتیب یہ ہے کہ وہ ایک واقعے کی تمام متصل اسناد کو ایک ہی جگہ جمع فرما دیتے ہیں—جس میں حضرت جابرؓ کی طویل حدیثِ حجۃ الوداع (1218a)، اسراء و معراج (162a)، غزوہ بدر، حدیبیہ، فتحِ مکہ، حنین، رحمتِ نبوی ﷺ (2599) اور نسبِ پاک (2276) کی مستند ترین روایات شامل ہیں۔",
                "يشكل صحيح مسلم مع صحيح البخاري العمدة الأولى في توثيق السيرة النبوية، ويمتاز بحسن الجمع والتبويب؛ فحفظ حديث جابر الطويل في حجة الوداع (1218a)، وروايات الإسراء والمعراج (162a)، والغزوات والرسائل وكتاب الفضائل.",
                "सहीह अल-बुख़ारी के साथ सहीह मुस्लिम सीरत की प्रामाणिकता का सर्वोच्च स्तंभ है। इसमें हज़रत जाबिर की हज्जतुल वदा की पूर्ण हदीस (1218a), मिराज (162a), बद्र, हुदैबिया, मक्का विजय और नबी ﷺ के गुणों के सटीक विवरण सुरक्षित हैं।"
            ),
            methodologyAndAuthenticity = localized4(
                "Tier 1 (Unanimous Consensus — Muttafaq 'Alayh when shared with al-Bukhari): Imam Muslim selected roughly 3,000 non-repeated core narrations from 300,000 reports using rigorous chain verification, preserving exact wordings and distinguishing subtle narrator variants with exceptional precision.",
                "درجہ اول (متفق علیہ معیار): امام مسلمؒ نے تین لاکھ روایات میں سے سخت ترین شرائطِ صحت پر پرکھ کر تقریباً تین ہزار بنیادی احادیث منتخب فرمائیں اور الفاظ کے باریک ترین فرق کو بھی نہایت امانت داری سے محفوظ کیا۔",
                "المستوى الأول المتفق على صحته: انتقاه الإمام مسلم من ثلاثمائة ألف حديث مع عناية فائقة بضبط الألفاظ وجمع الطرق في موضع واحد.",
                "स्तर 1 (सर्वसम्मत प्रामाणिकता): इमाम मुस्लिम ने 3,00,000 रिपोर्टों में से कठोर सनद-जाँच के बाद सबसे विश्वसनीय हदीसों का चयन किया।"
            ),
            coveredEras = SeerahEra.entries,
            chapters = listOf(
                SeerahBookChapter(
                    number = 1,
                    title = localized4(
                        "Book of Faith (Kitab al-Iman): Cave Hira, Shaqq as-Sadr & Isra-Mi'raj",
                        "کتاب الایمان: بدء الوحی، واقعہ شقِ صدر اور اسراء و معراج کی مکمل روایات",
                        "كتاب الإيمان: بدء الوحي وشق الصدر والإسراء والمعراج",
                        "किताब अल-ईमान: पहली वह्य, शक़्क़-ए-सद्र और इसरा-मिराज"
                    ),
                    volumeOrRef = localized4(
                        "Sahih Muslim Book 1 • Hadiths 160a–176 (Aishah RA, Anas ibn Malik RA, Abu Hurayrah RA)",
                        "صحیح مسلم کتاب 1 • احادیث 160a تا 176 (سیدہ عائشہؓ اور حضرت انسؓ کی روایات)",
                        "صحيح مسلم كتاب ١ • الأحاديث ١٦٠–١٧٦",
                        "सहीह मुस्लिम किताब 1 • हदीस 160a–176"
                    ),
                    content = localized4(
                        "Preserves complete, multi-chain authentic accounts of the Prophet's ﷺ childhood Opening of the Chest (Shaqq as-Sadr) while with Halimah as-Sa'diyyah, the arrival of Angel Jibril in Cave Hira, the Night Journey from Masjid al-Haram to Masjid al-Aqsa where he led all earlier Prophets in prayer, and the Ascension through the seven heavens where the five daily prayers were enjoined directly by Allah.",
                        "اس کتاب میں بچپن کے واقعہ شقِ صدر، غارِ حرا میں پہلی وحی، مسجدِ حرام سے مسجدِ اقصیٰ تک اسراء جہاں آپ ﷺ نے تمام انبیاء کی امامت فرمائی، اور سات آسمانوں کے سفرِ معراج و پنجگانہ نمازوں کی فرضیت کی تمام متصل صحیح روایات محفوظ ہیں۔",
                        "يحفظ الروايات المسندة المتعددة لشق الصدر في طفولته ﷺ، وبدء الوحي في حراء، والإسراء إلى المسجد الأقصى وإمامته للأنبياء، والمعراج وفرض الصلوات الخمس.",
                        "इसमें बचपन की शक़्क़-ए-सद्र घटना, ग़ार-ए-हिरा में पहली वह्य, मस्जिदुल-अक़्सा में नबियों की इमामत और सात आसमानों की मिराज तथा पाँच नमाज़ों के फ़र्ज़ होने के पूर्ण प्रमाण हैं।"
                    ),
                    keyReferences = listOf(
                        "Sahih Muslim 160a (First Revelation)",
                        "Sahih Muslim 162a–162c (Isra & Mi'raj + Shaqq as-Sadr)"
                    ),
                    relatedEras = listOf(SeerahEra.BEFORE_PROPHETHOOD, SeerahEra.BEGINNING_OF_REVELATION, SeerahEra.IMPORTANT_MAKKAH_EVENTS)
                ),
                SeerahBookChapter(
                    number = 2,
                    title = localized4(
                        "Book of Jihad & Expeditions (Kitab al-Jihad was-Siyar): Badr to Conquest of Makkah & Envoys",
                        "کتاب الجہاد والسیر (کتاب 32): بدر، احد، خندق، حدیبیہ، خیبر، فتحِ مکہ اور سلاطین کو خطوط",
                        "كتاب الجهاد والسير: بدر وأحد والخندق والحديبية وخيبر وفتح مكة ورسائل الملوك",
                        "किताब अल-जिहाद वल-सियर (किताब 32): बद्र से मक्का विजय और राजनयिक पत्र"
                    ),
                    volumeOrRef = localized4(
                        "Sahih Muslim Book 32 • Hadiths 1731–1817 (Ethical Rules of War, Treaties & Mercy)",
                        "صحیح مسلم کتاب 32 • احادیث 1731 تا 1817 (جنگ کے اخلاقی اصول، معاہدے اور رحمتِ نبوی)",
                        "صحيح مسلم كتاب ٣٢ • الأحاديث ١٧٣١–١٨١٧",
                        "सहीह मुस्लिम किताब 32 • हदीस 1731–1817"
                    ),
                    content = localized4(
                        "Documents the Prophet's ﷺ strict prohibition against harming women, children, and non-combatants (1744), his heartfelt supplication before Badr (1763), his letters to Emperor Heraclius and Chosroes (1773–1775), the Treaty of Hudaybiyyah (1783–1785), the bloodless Conquest of Makkah (1780), the battle of Hunayn (1775–1776), and his forgiving clemency toward former enemies like Thumamah ibn Uthal (1764).",
                        "اس کتاب میں جنگ کے دوران خواتین، بچوں اور غیر محارب افراد کے تحفظ کا حکم (1744)، غزوہ بدر کی دعا (1763)، ہرقل و کسریٰ کے نام خطوط (1773-1775)، صلحِ حدیبیہ (1783)، فتحِ مکہ (1780)، حنین اور ثمامہ بن اثال کے ساتھ مثالی حسنِ سلوک (1764) کی صحیح ترین روایات محفوظ ہیں۔",
                        "يوثق تحريم قتل النساء والصبيان في الحرب (1744)، ودعاء يوم بدر (1763)، ومكاتبة الملوك، وصلح الحديبية، وفتح مكة، وحسن معاملة ثمامة بن أثال (1764).",
                        "इसमें युद्ध में स्त्रियों व बच्चों की सुरक्षा का आदेश (1744), बद्र की दुआ (1763), सम्राटों को पत्र, हुदैबिया, मक्का विजय और सुमामा बिन उसाल के प्रति दया (1764) की प्रामाणिक हदीसें हैं।"
                    ),
                    keyReferences = listOf(
                        "Sahih Muslim 1744 (Protection of Civilians)",
                        "Sahih Muslim 1763 (Battle of Badr)",
                        "Sahih Muslim 1780–1785 (Conquest of Makkah & Hudaybiyyah)"
                    ),
                    relatedEras = listOf(SeerahEra.BATTLES_EXPEDITIONS, SeerahEra.TREATIES_EVENTS, SeerahEra.MADINAH_PERIOD)
                ),
                SeerahBookChapter(
                    number = 3,
                    title = localized4(
                        "Book of Pilgrimage (1218a) & Book of Virtues (Kitab al-Fada'il): Farewell Hajj & Prophetic Character",
                        "کتاب الحج (حجۃ الوداع 1218a) اور کتاب الفضائل: خطبہ عرفات اور شمائل و اخلاقِ نبوی ﷺ",
                        "كتاب الحج (حديث جابر ١٢١٨) وكتاب الفضائل: حجة الوداع ومكارم الأخلاق",
                        "किताब अल-हज (1218a) व किताब अल-फ़ज़ाइल: अंतिम हज और नबी ﷺ के गुण"
                    ),
                    volumeOrRef = localized4(
                        "Sahih Muslim Book 15 (1218a) & Book 43 (2276–2380) • Complete Farewell Hajj & Character Portrait",
                        "صحیح مسلم کتاب 15 (1218a) اور کتاب 43 (2276 تا 2380) • حجۃ الوداع اور اخلاقِ کریمہ",
                        "صحيح مسلم كتاب ١٥ (١٢١٨) وكتاب ٤٣ (٢٢٧٦–٢٣٨٠)",
                        "सहीह मुस्लिम किताब 15 (1218a) व किताब 43 (2276–2380)"
                    ),
                    content = localized4(
                        "Contains the single most comprehensive eyewitness account of the Prophet's ﷺ Farewell Pilgrimage and Arafat Sermon (Jabir ibn Abdillah, Hadith 1218a)—proclaiming the sanctity of life, wealth, women's rights, abolition of usury, and holding fast to the Book of Allah—followed by Book 43 (Kitab al-Fada'il) documenting his noble lineage (2276), generosity (2312), bravery, modesty, mercy to children (2318), and gentle domestic character.",
                        "اس میں حضرت جابر بن عبداللہؓ کی وہ طویل ترین مستند حدیث (1218a) شامل ہے جس میں حجۃ الوداع اور میدانِ عرفات کے تاریخی خطبے کی مکمل تفصیل ہے—جان و مال کی حرمت، خواتین کے حقوق، سود کا خاتمہ اور قرآن پر استقامت۔ اس کے ساتھ کتاب الفضائل (کتاب 43) میں نسبِ مبارک (2276)، سخاوت (2312)، شجاعت، حیا اور بچوں پر شفقت (2318) کی صحیح احادیث محفوظ ہیں۔",
                        "يضم حديث جابر بن عبد الله الطويل الجامع لمناسك حجة الوداع وخطبة عرفة (1218a)، ثم كتاب الفضائل (2276–2380) الموثق لشرف نسبه وجوده وشجاعته ورحمته بالأطفال.",
                        "इसमें हज़रत जाबिर की हज्जतुल वदा और अरफ़ात ख़ुत्बे की सबसे संपूर्ण हदीस (1218a) तथा किताब अल-फ़ज़ाइल (2276–2380) में पावन वंश, उदारता और बच्चों के प्रति प्रेम का वर्णन है।"
                    ),
                    keyReferences = listOf(
                        "Sahih Muslim 1218a (Complete Farewell Pilgrimage & Sermon)",
                        "Sahih Muslim 2276 (Noble Lineage)",
                        "Sahih Muslim 2312–2328 (Generosity, Mercy & Character)"
                    ),
                    relatedEras = listOf(SeerahEra.TREATIES_EVENTS, SeerahEra.CHARACTER_PERSONAL_LIFE)
                )
            ),
            externalLinks = listOf(
                SeerahBookExternalLink(
                    label = localized4(
                        "Read Complete Sahih Muslim on Sunnah.com (Arabic & English)",
                        "مکمل صحیح مسلم سنہ ڈاٹ کام پر پڑھیں (عربی اور انگریزی)",
                        "قراءة صحيح مسلم كاملاً على موقع Sunnah.com",
                        "Sunnah.com पर संपूर्ण सहीह मुस्लिम पढ़ें"
                    ),
                    platform = "Sunnah.com",
                    url = "https://sunnah.com/muslim",
                    linkType = SeerahLinkType.FULL_TEXT_ONLINE
                ),
                SeerahBookExternalLink(
                    label = localized4(
                        "Read Book of Jihad & Seerah (Book 32) on Sunnah.com",
                        "صحیح مسلم کتاب الجہاد والسیر (کتاب 32) سنہ ڈاٹ کام پر پڑھیں",
                        "قراءة كتاب الجهاد والسير من صحيح مسلم على Sunnah.com",
                        "Sunnah.com पर किताब अल-जिहाद वल-सियर पढ़ें"
                    ),
                    platform = "Sunnah.com",
                    url = "https://sunnah.com/muslim/32",
                    linkType = SeerahLinkType.FULL_TEXT_ONLINE
                ),
                SeerahBookExternalLink(
                    label = localized4(
                        "Read Book of Virtues of the Prophet ﷺ (Book 43) on Sunnah.com",
                        "صحیح مسلم کتاب الفضائل (کتاب 43) سنہ ڈاٹ کام پر پڑھیں",
                        "قراءة كتاب الفضائل من صحيح مسلم على Sunnah.com",
                        "Sunnah.com पर किताब अल-फ़ज़ाइल पढ़ें"
                    ),
                    platform = "Sunnah.com",
                    url = "https://sunnah.com/muslim/43",
                    linkType = SeerahLinkType.FULL_TEXT_ONLINE
                )
            ),
            languagesAvailable = localized4(
                "Arabic (Original), English, Urdu & Hindi",
                "عربی (اصل)، اردو، انگریزی اور ہندی",
                "العربية (الأصل) والإنجليزية والأردية والهندية",
                "अरबी (मूल), अंग्रेज़ी, उर्दू और हिंदी"
            ),
            publisherOrLibrary = localized4(
                "Sunnah.com Primary Hadith Collection",
                "سنہ ڈاٹ کام (مستند آن لائن ذخیرۂ حدیث)",
                "موسوعة Sunnah.com للحديث النبوي",
                "Sunnah.com प्रामाणिक हदीस संग्रह"
            )
        )
    )
}
