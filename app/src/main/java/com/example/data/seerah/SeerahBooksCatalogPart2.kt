package com.example.data.seerah

internal object SeerahBooksCatalogPart2 {
    val books: List<SeerahReferenceBook> = listOf(
        // BOOK 4: Sahih al-Bukhari — Seerah, Bad' al-Wahy, Manaqib & Maghazi
        SeerahReferenceBook(
            id = "book_sahih_bukhari_seerah",
            orderIndex = 4,
            title = localized4(
                "Sahih al-Bukhari — Books of Revelation, Virtues & Maghazi",
                "صحیح بخاری: کتبِ بدء الوحی، المناقب اور کتاب المغازی",
                "صحيح البخاري: بدء الوحي والمناقب والمغازي",
                "सहीह अल-बुख़ारी — वह्य, मनाक़िब और किताब अल-मग़ाज़ी"
            ),
            originalTitle = "الجامع المسند الصحيح المختصر — كتب السيرة والمغازي",
            author = localized4(
                "Imam Muhammad ibn Ismail al-Bukhari (194–256 AH)",
                "امام محمد بن اسماعیل بخاری رحمہ اللہ (194–256ھ)",
                "الإمام أبو عبد الله محمد بن إسماعيل البخاري (ت ٢٥٦ هـ)",
                "इमाम मुहम्मद बिन इस्माईल अल-बुख़ारी (194–256 हि.)"
            ),
            eraAndYear = localized4(
                "3rd Century AH (~846 CE) • Highest Tier-1 Primary Authenticated Hadith Source",
                "تیسری صدی ہجری • قرآن کے بعد سب سے صحیح ترین بنیادی ماخذ (درجہ اول)",
                "القرن الثالث الهجري • أصح كتاب بعد كتاب الله تعالى",
                "तीसरी सदी हिजरी • क़ुरआन के बाद सबसे प्रामाणिक हदीस स्रोत"
            ),
            volumesInfo = localized4(
                "Books 1, 61, 63 & 64 • Over 750 Sahih Seerah & Maghazi Narrations (Direct on Sunnah.com)",
                "کتب 1، 61، 63 اور 64 • 750 سے زائد صحیح ترین روایاتِ سیرت و غزوات (سنہ ڈاٹ کام پر مکمل)",
                "الكتب ١، ٦١، ٦٣، ٦٤ • أكثر من ٧٥٠ حديثاً صحيحاً في السيرة والمغازي",
                "किताब 1, 61, 63 और 64 • 750+ सहीह सीरत व मग़ाज़ी हदीसें"
            ),
            tier = SourceCredibilityTier.TIER_1_QURAN_HADITH,
            summary = localized4(
                "The gold standard of Seerah authenticity. Imam al-Bukhari preserved the most reliable eyewitness testimonies of the Companions regarding the beginning of revelation, the Prophet's ﷺ character and miracles, the migration from Makkah to Madinah, every major battle and treaty (Kitab al-Maghazi), the Farewell Pilgrimage, and his final days—subjected to the strictest Isnad criteria in Islamic history.",
                "سیرتِ نبوی ﷺ کے واقعات کو پرکھنے کا سب سے اعلیٰ اور حتمی معیار۔ امام بخاری رحمہ اللہ نے تاریخِ اسلام کی سخت ترین شرائطِ صحت پر پرکھ کر وحی کی ابتدا، شمائل و معجزاتِ نبوی، ہجرتِ مدینہ، تمام بڑے غزوات و معاہدوں (کتاب المغازی)، حجۃ الوداع اور مرضِ وفات کی مستند ترین روایات محفوظ فرمائیں۔",
                "المعيار الذهبي لصحة أخبار السيرة النبوية؛ جمع فيه الإمام البخاري أصح الروايات المسندة في بدء الوحي وعلامات النبوة والهجرة والغزوات وحجة الوداع والوفاة بأشد شروط التوثيق.",
                "सीरत की प्रामाणिकता का सर्वोच्च मानदंड। इमाम बुख़ारी ने सबसे कठोर सनद जाँच के साथ पहली वह्य, हिजरत, सभी प्रमुख युद्धों, संधियों और नबी ﷺ के अंतिम दिनों का वर्णन संकलित किया है।"
            ),
            methodologyAndAuthenticity = localized4(
                "Tier 1 (Unanimous Consensus): Every single narration included by Imam al-Bukhari has a continuous chain of upright, precise narrators who verifiably met one another. Whenever Seerah historians differ on an event, scholars turn to Sahih al-Bukhari and Sahih Muslim as the decisive criterion.",
                "درجہ اول (متفق علیہ صحت): امام بخاریؒ نے صرف انہی روایات کو قبول کیا جن کی سند متصل ہو اور ہر راوی عادل، ضابط اور اپنے استاد سے ملاقات یافتہ ہو۔ مؤرخین کے اختلاف کے وقت علماء صحیح بخاری و صحیح مسلم ہی کو فیصل قرار دیتے ہیں۔",
                "المستوى الأول المتفق على صحته: يشترط الإمام البخاري اتصال السند وثبوت اللقاء بين الرواة مع تمام العدالة والضبط.",
                "स्तर 1 (सर्वसम्मत प्रामाणिकता): ऐतिहासिक मतभेद होने पर विद्वान सहीह बुख़ारी को ही अंतिम प्रमाण मानते हैं।"
            ),
            coveredEras = SeerahEra.entries,
            chapters = listOf(
                SeerahBookChapter(
                    number = 1,
                    title = localized4(
                        "Book 1 (Bad' al-Wahy): Beginning of Revelation & Letter to Emperor Heraclius",
                        "کتاب بدء الوحی (کتاب 1): غارِ حرا میں پہلی وحی اور ہرقلِ روم کو مکتوبِ نبوی",
                        "كتاب بدء الوحي: غار حراء ورسالة النبي ﷺ إلى هرقل",
                        "किताब बद-उल-वह्य (किताब 1): पहली वह्य और सम्राट हेराक्लियस को पत्र"
                    ),
                    volumeOrRef = localized4(
                        "Sahih al-Bukhari Book 1 • Hadiths 1–7 (Aishah RA, Ibn Abbas RA, Abu Sufyan)",
                        "صحیح بخاری کتاب 1 • احادیث 1 تا 7 (سیدہ عائشہؓ، ابن عباسؓ اور ابوسفیان کا واقعہ)",
                        "صحيح البخاري كتاب ١ • الأحاديث ١–٧",
                        "सहीह बुख़ारी किताब 1 • हदीस 1–7"
                    ),
                    content = localized4(
                        "Preserves Aishah's (RA) foundational narration (Hadith #3) of the Prophet's ﷺ true dreams, solitude in Cave Hira, Angel Jibril's threefold embrace, Surah al-Alaq (96:1–5), Khadijah's (RA) immortal tribute to his character ('By Allah, Allah will never disgrace you: you maintain family ties, help the needy, honor guests, and assist the afflicted'), and Waraqah ibn Nawfal's confirmation. Also preserves Hadith #7—the full verbatim interrogation of Abu Sufyan by Byzantine Emperor Heraclius, testifying to the Prophet's ﷺ complete truthfulness even from his then-adversary.",
                        "اس باب میں سیدہ عائشہ رضی اللہ عنہا کی بنیادی حدیث (نمبر 3) محفوظ ہے جس میں سچے خوابوں، غارِ حرا کی عبادت، جبریل علیہ السلام کی آمد، سورۃ العلق کے نزول، سیدہ خدیجہؓ کی عظیم گواہی ('خدا کی قسم! اللہ آپ کو کبھی رسوا نہیں کرے گا، آپ صلہ رحمی کرتے ہیں، بے کسوں کا بوجھ اٹھاتے ہیں، مہمان نوازی کرتے ہیں اور حق کے معاملات میں مدد کرتے ہیں') اور ورقہ بن نوفل کی تصدیق درج ہے۔ اسی کتاب کی حدیث نمبر 7 میں قیصرِ روم ہرقل اور ابوسفیان کا طویل تاریخی مکالمہ محفوظ ہے جس میں دشمن ہونے کے باوجود ابوسفیان نے آپ ﷺ کی سچائی اور پاکیزہ سیرت کا اعتراف کیا۔",
                        "يحفظ حديث عائشة رضي الله عنها التأسيسي (رقم ٣) في بدء الوحي وموقف خديجة وورقة بن نوفل، وحديث هرقل وأبي سفيان الطويل (رقم ٧) بشهادة الخصم بصدق النبي ﷺ وأمانته.",
                        "इसमें हज़रत आयशा की मूल हदीस (नंबर 3) में पहली वह्य और ख़दीजा की गवाही तथा हदीस नंबर 7 में रोमन सम्राट हेराक्लियस व अबू सुफ़यान का ऐतिहासिक संवाद दर्ज है।"
                    ),
                    keyReferences = listOf(
                        "Sahih al-Bukhari 3 (Cave Hira)",
                        "Sahih al-Bukhari 7 (Heraclius & Abu Sufyan)"
                    ),
                    relatedEras = listOf(SeerahEra.BEGINNING_OF_REVELATION, SeerahEra.TREATIES_EVENTS)
                ),
                SeerahBookChapter(
                    number = 2,
                    title = localized4(
                        "Book 61 (Kitab al-Manaqib): Noble Lineage, Appearance, Character & Signs of Prophethood",
                        "کتاب المناقب (کتاب 61): نسب، حلیہ مبارک، اخلاق اور دلائلِ نبوت",
                        "كتاب المناقب: النسب الشريف وصفاته ﷺ وعلامات النبوة في الإسلام",
                        "किताब अल-मनाक़िब (किताब 61): वंश, स्वरूप, चरित्र और नुबुव्वत की निशानियाँ"
                    ),
                    volumeOrRef = localized4(
                        "Sahih al-Bukhari Book 61 • Hadiths 3489–3648 (Over 150 Authentic Narrations)",
                        "صحیح بخاری کتاب 61 • احادیث 3489 تا 3648 (150 سے زائد مستند احادیث)",
                        "صحيح البخاري كتاب ٦١ • الأحاديث ٣٤٨٩–٣٦٤٨",
                        "सहीह बुख़ारी किताब 61 • हदीस 3489–3648"
                    ),
                    content = localized4(
                        "Contains over 150 primary Sahih narrations covering the Seal of Prophethood, the Prophet's ﷺ names and lineage, his gentle demeanor, the Companions' firsthand descriptions of his radiant face, and the authenticated signs of Prophethood—including the weeping palm trunk (Al-Jidh' al-Hannan) when the pulpit was built, water springing between his blessed fingers for hundreds of thirsty Companions at Hudaybiyyah, the multiplication of food at the Trench, and his fulfilled prophecies.",
                        "اس کتاب میں 150 سے زائد صحیح احادیث ہیں جن میں خاتم النبیین ﷺ کے اسمائے گرامی، نسب، نورانی چہرے کا حلیہ، نرم خوئی، اور صحیح اسناد سے ثابت شدہ دلائلِ نبوت شامل ہیں—جیسے منبر بننے پر کھجور کے تنے کا ہجرِ رسول میں رونا، حدیبیہ میں سینکڑوں پیاسے صحابہ کے لیے آپ ﷺ کی انگلیوں سے پانی کا چشمہ جاری ہونا، غزوہ خندق میں تھوڑے سے کھانے میں برکت اور آپ کی سچی پیش گوئیاں۔",
                        "يضم أكثر من ١٥٠ حديثاً صحيحاً في أسماء النبي ﷺ وصفاته الخَلقية والخُلقية وعلامات النبوة كحنين الجذع ونبع الماء من بين أصابعه الشريفة وتكثير الطعام.",
                        "इसमें 150 से अधिक सहीह हदीसें हैं जो नबी ﷺ के स्वरूप, चरित्र और प्रामाणिक मोजिज़ात (जैसे खजूर के तने का रोना और हुदैबिया में पानी का चमत्कार) का प्रमाण देती हैं।"
                    ),
                    keyReferences = listOf(
                        "Sahih al-Bukhari 3532–3648",
                        "Sahih Muslim Book 43 (Kitab al-Fada'il)"
                    ),
                    relatedEras = listOf(SeerahEra.BEFORE_PROPHETHOOD, SeerahEra.CHARACTER_PERSONAL_LIFE)
                ),
                SeerahBookChapter(
                    number = 3,
                    title = localized4(
                        "Book 63 (Manaqib al-Ansar): Persecution in Makkah, Isra-Mi'raj & Hijrah to Madinah",
                        "کتاب مناقب الانصار (کتاب 63): مکی مظالم، معراج، بیعتِ عقبہ اور ہجرتِ مدینہ",
                        "كتاب مناقب الأنصار: مكة والإسراء والمعراج والهجرة النبوية",
                        "किताब मनाक़िब अल-अंसार (किताब 63): मक्का के कष्ट, मिराज और हिजरत"
                    ),
                    volumeOrRef = localized4(
                        "Sahih al-Bukhari Book 63 • Hadiths 3850–3948 (Detailed Hijrah & Brotherhood Narrations)",
                        "صحیح بخاری کتاب 63 • احادیث 3850 تا 3948 (ہجرتِ حبشہ، معراج، ہجرتِ مدینہ و مواخات)",
                        "صحيح البخاري كتاب ٦٣ • الأحاديث ٣٨٥٠–٣٩٤٨",
                        "सहीह बुख़ारी किताब 63 • हदीस 3850–3948"
                    ),
                    content = localized4(
                        "Preserves the authentic Makkah-to-Madinah transition: the boycott and hardship in Makkah, the migration to Abyssinia, the full authentic narration of Isra and Mi'raj (Hadith 3887), the Aqabah pledges, Aishah's and Abu Bakr's (RA) dramatic eyewitness account of the Hijrah journey (Hadith 3905–3906)—including Asma's courage, Abdullah ibn Urayqit's desert route, Suraqah's pursuit, and the Ansar welcoming the Prophet ﷺ into Madinah and establishing Brotherhood (Mu'akhat) with the Muhajirun.",
                        "اس کتاب میں مکی دور سے مدنی دور کی منتقلی کی مستند ترین روایات جمع ہیں: قریش کے مظالم، ہجرتِ حبشہ، اسراء و معراج کی مفصل صحیح حدیث (3887)، بیعتِ عقبہ، اور سیدہ عائشہؓ و حضرت ابوبکرؓ کی زبانی ہجرتِ مدینہ کی مکمل داستان (احادیث 3905–3906)—جس میں سیدہ اسماء کی جرات، غارِ ثور، سراقہ بن مالک کا تعاقب اور انصارِ مدینہ کا والہانہ استقبال و مواخات بیان ہے۔",
                        "يحفظ أصح روايات الهجرة إلى الحبشة، والإسراء والمعراج (٣٨٨٧)، وبيعة العقبة، وقصة الهجرة إلى المدينة كاملة (٣٩٠٥–٣٩٠٦) والمؤاخاة بين المهاجرين والأنصار.",
                        "इसमें मक्का के अत्याचार, मिराज (3887), अक़बा की बैअत और हज़रत आयशा व अबू बक्र से वर्णित मदीना हिजरत (3905–3906) का सबसे सटीक प्रमाण मिलता है।"
                    ),
                    keyReferences = listOf(
                        "Sahih al-Bukhari 3887 (Isra & Mi'raj)",
                        "Sahih al-Bukhari 3905–3906 (Complete Hijrah Account)"
                    ),
                    relatedEras = listOf(
                        SeerahEra.EARLY_MAKKAH,
                        SeerahEra.IMPORTANT_MAKKAH_EVENTS,
                        SeerahEra.HIJRAH_TO_MADINAH,
                        SeerahEra.MADINAH_PERIOD
                    )
                ),
                SeerahBookChapter(
                    number = 4,
                    title = localized4(
                        "Book 64 (Kitab al-Maghazi): Badr, Uhud, Khandaq, Hudaybiyyah, Khaybar, Conquest of Makkah & Passing",
                        "کتاب المغازی (کتاب 64): بدر، احد، خندق، حدیبیہ، خیبر، فتحِ مکہ، تبوک اور وصالِ نبوی ﷺ",
                        "كتاب المغازي: بدر وأحد والخندق والحديبية وخيبر وفتح مكة وحجة الوداع والوفاة",
                        "किताब अल-मग़ाज़ी (किताब 64): बद्र से मक्का विजय, अंतिम हज और वफ़ात तक"
                    ),
                    volumeOrRef = localized4(
                        "Sahih al-Bukhari Book 64 • Hadiths 3949–4473 (Over 520 Primary Seerah Narrations!)",
                        "صحیح بخاری کتاب 64 • احادیث 3949 تا 4473 (520 سے زائد تفصیلی صحیح احادیثِ سیرت!)",
                        "صحيح البخاري كتاب ٦٤ • الأحاديث ٣٩٤٩–٤٤٧٣ (أكثر من ٥٢٠ حديثاً صحيحاً)",
                        "सहीह बुख़ारी किताब 64 • हदीस 3949–4473 (520+ प्रामाणिक हदीसें)"
                    ),
                    content = localized4(
                        "The single richest Tier-1 historical section in Hadith literature, containing over 520 authentic narrations organized chronologically across the ten years in Madinah: Badr and the martyrs/participants, Uhud and the archers' hill, Bi'r Ma'unah, Khandaq, Hudaybiyyah and the Pledge of Ridwan, Khaybar, Mu'tah, the Conquest of Makkah and smashing of the idols, Hunayn, Tabuk (including Ka'b ibn Malik's famous 50-day repentance story in Hadith 4418), the Farewell Pilgrimage, and Aishah's & Anas's deeply moving eyewitness narrations of the Prophet's ﷺ final illness and passing (Hadiths 4428–4473).",
                        "ذخیرۂ حدیث میں سیرت و تاریخ کا سب سے بڑا اور مستند ترین خزانہ، جس میں مدنی دس سالہ زندگی کی 520 سے زائد صحیح احادیث تاریخی ترتیب سے محفوظ ہیں: غزوہ بدر، غزوہ احد اور تیراندازوں کا پہاڑ، خندق، حدیبیہ و بیعتِ رضوان، خیبر، موتہ، فتحِ مکہ، حنین، غزوہ تبوک (اور حضرت کعب بن مالکؓ کی توبہ کا مشہور واقعہ، حدیث 4418)، حجۃ الوداع، اور سیدہ عائشہؓ و حضرت انسؓ کی زبانی مرضِ وفات و وصالِ نبوی ﷺ کے رقت انگیز واقعات (احادیث 4428–4473)۔",
                        "أوسع وأوثق سجل حديثي للعهد المدني بأكثر من ٥٢٠ حديثاً مرتباً تاريخياً: بدر، أحد، الخندق، الحديبية، خيبر، مؤتة، فتح مكة، حنين، تبوك (قصة كعب بن مالك ٤٤١٨)، حجة الوداع، ومرض النبي ﷺ ووفاته (٤٤٢٨–٤٤٧٣).",
                        "हदीस साहित्य का सबसे बड़ा और प्रामाणिक मदीना इतिहास संग्रह (520+ हदीसें), जिसमें बद्र, उहुद, ख़ंदक़, हुदैबिया, ख़ैबर, मक्का विजय, तबूक (काब बिन मालिक की तौबा, 4418), अंतिम हज और नबी ﷺ के अंतिम दिनों का पूर्ण वर्णन है।"
                    ),
                    keyReferences = listOf(
                        "Sahih al-Bukhari 3949–4473 (Complete Kitab al-Maghazi)",
                        "Sahih al-Bukhari 4418 (Tabuk & Ka'b ibn Malik)",
                        "Sahih al-Bukhari 4428–4473 (Final Illness & Passing)"
                    ),
                    relatedEras = listOf(SeerahEra.BATTLES_EXPEDITIONS, SeerahEra.TREATIES_EVENTS, SeerahEra.MADINAH_PERIOD)
                )
            ),
            externalLinks = listOf(
                SeerahBookExternalLink(
                    label = localized4(
                        "Read Complete Sahih al-Bukhari on Sunnah.com",
                        "مکمل صحیح بخاری سنہ ڈاٹ کام پر پڑھیں",
                        "قراءة صحيح البخاري كاملاً على Sunnah.com",
                        "Sunnah.com पर संपूर्ण सहीह अल-बुख़ारी पढ़ें"
                    ),
                    platform = "Sunnah.com",
                    url = "https://sunnah.com/bukhari",
                    linkType = SeerahLinkType.FULL_TEXT_ONLINE
                ),
                SeerahBookExternalLink(
                    label = localized4(
                        "Read Kitab al-Maghazi (Book 64) Complete on Sunnah.com",
                        "صحیح بخاری کتاب المغازی (520+ احادیث) سنہ ڈاٹ کام پر مکمل پڑھیں",
                        "قراءة كتاب المغازي من صحيح البخاري كاملاً على Sunnah.com",
                        "Sunnah.com पर किताब अल-मग़ाज़ी (संपूर्ण) पढ़ें"
                    ),
                    platform = "Sunnah.com",
                    url = "https://sunnah.com/bukhari/64",
                    linkType = SeerahLinkType.FULL_TEXT_ONLINE
                ),
                SeerahBookExternalLink(
                    label = localized4(
                        "Read Virtues & Merits of the Prophet ﷺ (Book 61) on Sunnah.com",
                        "صحیح بخاری کتاب المناقب (کتاب 61) سنہ ڈاٹ کام پر پڑھیں",
                        "قراءة كتاب المناقب من صحيح البخاري على Sunnah.com",
                        "Sunnah.com पर किताब अल-मनाक़िब पढ़ें"
                    ),
                    platform = "Sunnah.com",
                    url = "https://sunnah.com/bukhari/61",
                    linkType = SeerahLinkType.FULL_TEXT_ONLINE
                ),
                SeerahBookExternalLink(
                    label = localized4(
                        "Read Book of Revelation (Book 1) on Sunnah.com",
                        "صحیح بخاری کتاب بدء الوحی (کتاب 1) سنہ ڈاٹ کام پر پڑھیں",
                        "قراءة كتاب بدء الوحي من صحيح البخاري على Sunnah.com",
                        "Sunnah.com पर किताब बद-उल-वह्य पढ़ें"
                    ),
                    platform = "Sunnah.com",
                    url = "https://sunnah.com/bukhari/1",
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
        ),

        // BOOK 5: Sirat Ibn Hisham (from Ibn Ishaq)
        SeerahReferenceBook(
            id = "book_sirat_ibn_hisham",
            orderIndex = 5,
            title = localized4(
                "As-Sirah an-Nabawiyyah (Sirat Ibn Hisham)",
                "سیرتِ ابنِ ہشام (قدیم ترین مکمل کتابِ سیرت)",
                "السيرة النبوية لابن هشام (تهذيب سيرة ابن إسحاق)",
                "सीरत इब्न हिशाम (सबसे प्राचीन पूर्ण सीरत ग्रंथ)"
            ),
            originalTitle = "السيرة النبوية لأبي محمد عبد الملك بن هشام المعافري",
            author = localized4(
                "Imam Ibn Hisham (d. 218 AH) editing Muhammad ibn Ishaq (85–151 AH)",
                "امام ابو محمد عبدالملک بن ہشامؒ (وفات 218ھ) — تہذیبِ سیرتِ ابن اسحاقؒ (وفات 151ھ)",
                "أبو محمد عبد الملك بن هشام (ت ٢١٨ هـ) عن محمد بن إسحاق (ت ١٥١ هـ)",
                "इमाम इब्न हिशाम (मृ. 218 हि.) — इब्न इस्हाक (मृ. 151 हि.) पर आधारित"
            ),
            eraAndYear = localized4(
                "2nd–3rd Century AH (~767 / 833 CE) • Earliest Surviving Complete Biography of the Prophet ﷺ",
                "دوسری و تیسری صدی ہجری • آج تک محفوظ قدیم ترین مکمل کتابِ سیرتِ نبوی ﷺ",
                "القرنان الثاني والثالث الهجريان • أقدم كتاب كامل واصل إلينا في السيرة النبوية",
                "दूसरी–तीसरी सदी हिजरी • नबी ﷺ की सबसे पुरानी उपलब्ध संपूर्ण जीवनी"
            ),
            volumesInfo = localized4(
                "4 Classical Arabic Volumes (Also in 2–4 Urdu & English Volumes)",
                "4 کلاسیکی عربی جلدیں (اردو ترجمہ 2 سے 4 جلدوں میں دستیاب)",
                "٤ أجزاء محققة • العمدة الأولى لكتب السيرة التاريخية",
                "4 प्राचीन खंड (उर्दू, अरबी व अंग्रेज़ी में उपलब्ध)"
            ),
            tier = SourceCredibilityTier.TIER_2_CLASSICAL_SEERAH,
            summary = localized4(
                "The foundational classical source upon which nearly every later Seerah book draws. Muhammad ibn Ishaq (born just 75 years after the Prophet's ﷺ passing) gathered reports directly from the Tabi'un and children of the Companions, and Imam Ibn Hisham refined and organized them into a coherent, preserved chronological record including primary documents like the complete text of the Constitution of Madinah.",
                "سیرتِ نبوی ﷺ کا وہ بنیادی کلاسیکی ماخذ جس پر بعد کی تقریباً تمام کتبِ سیرت کا انحصار ہے۔ محمد بن اسحاق (ولادت 85ھ) نے تابعین اور صحابہ کرام کے فرزندوں سے براہِ راست واقعات جمع کیے اور امام ابن ہشامؒ (وفات 218ھ) نے انہیں نہایت سلیقے سے مرتب و مہذب فرمایا۔ میثاقِ مدینہ کا مکمل تاریخی متن اسی کتاب کے ذریعے امت تک پہنچا۔",
                "المصدر التاريخي الأول الذي عوّل عليه مؤرخو السيرة عبر العصور؛ جمع ابن إسحاق رواياته عن التابعين وأبناء الصحابة، وهذبه ابن هشام وحفظ فيه وثائق نفيسة كصحيفة المدينة كاملة.",
                "यह वह आधारभूत प्राचीन ग्रंथ है जिस पर बाद की लगभग सभी सीरत पुस्तकें आधारित हैं। इसमें मदीना का पूरा ऐतिहासिक संविधान और प्रारंभिक पीढ़ियों के प्रत्यक्ष विवरण सुरक्षित हैं।"
            ),
            methodologyAndAuthenticity = localized4(
                "Tier 2 Classical Seerah Chronicle: Indispensable for chronological framework, tribal names, geography, poetry, and civic documents (like Mithaq al-Madinah). Scholars note that Ibn Ishaq's chains include both authentic and Mursal/historical reports, so legal rulings (Fiqh/Aqidah) are always verified against Tier 1 Sahih Hadith (as Imam Ibn Kathir and al-Suhayli did in their commentaries).",
                "درجہ دوم (کلاسیکی تاریخ و سیرت): واقعات کے تسلسل، قبائل و مقامات کے ناموں اور تاریخی دستاویزات (جیسے میثاقِ مدینہ) کے لیے بنیادی ترین ماخذ ہے۔ محدثین کے مطابق تاریخ میں مرسل اور تاریخی روایات بھی شامل ہوتی ہیں، اس لیے شرعی احکام و عقائد کے لیے صحیح احادیث (درجہ اول) سے تقابل کیا جاتا ہے جیسا کہ امام سہیلیؒ نے 'الروض الانف' میں کیا۔",
                "المستوى الثاني (كتب السيرة والتاريخ): مرجع أساسي لتسلسل الأحداث والأنساب والوثائق، مع تنبيه المحدثين على ضرورة تمييز أسانيده بالصحيحين كما فعل السهيلي في الروض الأنف وابن كثير.",
                "स्तर 2 (प्राचीन ऐतिहासिक ग्रंथ): घटनाक्रम, स्थानों और मदीना संविधान के लिए अमूल्य, जबकि शरई मसलों के लिए इसे सहीह हदीसों के साथ मिलाकर पढ़ा जाता है।"
            ),
            coveredEras = SeerahEra.entries,
            chapters = listOf(
                SeerahBookChapter(
                    number = 1,
                    title = localized4(
                        "Genealogy, Wells of Zamzam, Year of the Elephant & Pre-Prophethood Life",
                        "نسبِ مبارک، چاہِ زمزم کی کھدائی، عام الفیل اور قبل از نبوت حیاتِ طیبہ",
                        "النسب الشريف وحفر زمزم وعام الفيل والحياة قبل البعثة",
                        "वंशावली, ज़मज़म की खुदाई, आमुल-फ़ील और नुबुव्वत से पूर्व जीवन"
                    ),
                    volumeOrRef = localized4(
                        "Sirat Ibn Hisham Vol. 1 • From Ibrahim & Ismail (AS) to Rebuilding the Kaaba",
                        "سیرتِ ابنِ ہشام جلد 1 • حضرت اسماعیلؑ، عبدالمطلب، ولادت، رضاعت تا تعمیرِ کعبہ",
                        "السيرة النبوية ج١ • من نسب عدنان وحفر زمزم إلى بناء الكعبة",
                        "सीरत इब्न हिशाम खंड 1 • ज़मज़म, जन्म, बचपन से काबा निर्माण तक"
                    ),
                    content = localized4(
                        "Preserves early Arabian historical context rarely found elsewhere: Abd al-Muttalib's rediscovery of the Well of Zamzam, Abraha's march on Makkah with elephants and its miraculous defeat, the Prophet's ﷺ fostering in Banu Sa'd, his youth under Abu Talib, the chivalry pact Hilf al-Fudul, Khadijah's (RA) proposal through Nafisah, and the rebuilding of the Kaaba by the clans of Quraysh.",
                        "اس جلد میں قدیم عرب کی وہ تاریخی تفصیلات محفوظ ہیں جو دوسری کتب میں کم ملتی ہیں: عبدالمطلب کا چاہِ زمزم کو دوبارہ دریافت کرنا، ابرہہ کا لشکرِ فیل اور کعبہ کی حفاظت، بنو سعد میں رضاعت، ابو طالب کی کفالت، حلف الفضول، حضرت خدیجہؓ کی جانب سے نکاح کا پیغام، اور قریش کے قبائل کی جانب سے تعمیرِ کعبہ و حجرِ اسود کا فیصلہ۔",
                        "يحفظ تفاصيل نادرة عن حفر عبد المطلب لزمزم، وقصة أبرهة وعام الفيل، والرضاع في بني سعد، وحلف الفضول، وزواجه من خديجة، وبناء الكعبة.",
                        "इसमें अब्दुल मुत्तलिब द्वारा ज़मज़म की पुनः खोज, अबरहा के हाथी हमले, हिल्फ़ुल फ़ुज़ूल, ख़दीजा से विवाह और काबा पुनर्निर्माण का प्राचीनतम विवरण सुरक्षित है।"
                    ),
                    keyReferences = listOf("Sirat Ibn Hisham Vol. 1", "Al-Rawd al-Unuf (Commentary by al-Suhayli)"),
                    relatedEras = listOf(SeerahEra.BEFORE_PROPHETHOOD)
                ),
                SeerahBookChapter(
                    number = 2,
                    title = localized4(
                        "Early Converts, Persecution, Abyssinia Debate & Pledges of Aqabah",
                        "سابقون الاولون، مظالمِ قریش، دربارِ نجاشی اور بیعتِ عقبہ",
                        "السابقون الأولون والهجرة إلى الحبشة وبيعتا العقبة",
                        "प्रारंभिक मुसलमान, हबशा का संवाद और अक़बा की प्रतिज्ञाएँ"
                    ),
                    volumeOrRef = localized4(
                        "Sirat Ibn Hisham Vol. 1–2 • Names of Early Muslims, Abyssinia List & Aqabah Delegates",
                        "سیرتِ ابنِ ہشام جلد 1 و 2 • ابتدائی صحابہ کے نام، مہاجرینِ حبشہ اور 73 انصارِ عقبہ",
                        "السيرة النبوية ج١–٢ • أسماء السابقين ومهاجري الحبشة وأهل العقبة",
                        "सीरत इब्न हिशाम खंड 1–2 • प्रारंभिक सहाबा, हबशा और अक़बा"
                    ),
                    content = localized4(
                        "Records the full roster of the earliest men and women who accepted Islam in Makkah, the courageous stand of Umm Salamah and Ja'far ibn Abi Talib before the Negus of Abyssinia against Quraysh's envoys, the text of the unjust boycott parchment hung inside the Kaaba, the painful rejection at Ta'if, and the historic meetings at Aqabah where 12 and then 73 men and 2 women from Yathrib pledged to protect the Prophet ﷺ.",
                        "اس حصے میں مکہ کے ابتدائی مرد و زن صحابہ کی فہرست، دربارِ نجاشی میں قریش کے وفد کے مقابلے میں حضرت جعفرؓ کی تاریخی گفتگو اور حضرت ام سلمہؓ کی روایت، کعبہ میں لٹکائے گئے مقاطعہ کے ظالمانہ صحیفے کی تفصیل، طائف کا سفر، اور عقبہ کے مقام پر پہلے بارہ اور پھر تہتر مرد و دو خواتین انصار کی تاریخی بیعت کا مفصل بیان ہے۔",
                        "يسجل أسماء السابقين إلى الإسلام، ومناظرة جعفر بن أبي طالب أمام النجاشي برواية أم سلمة، وصحيفة المقاطعة، ورحلة الطائف، وتفاصيل بيعتي العقبة وأسماء النقباء.",
                        "इसमें मक्का के प्रारंभिक मुसलमानों, नजाशी के दरबार में जाफ़र के संवाद, बहिष्कार पत्र और अक़बा की दोनों बैअतों के सदस्यों के नामों सहित पूरा विवरण है।"
                    ),
                    keyReferences = listOf("Sirat Ibn Hisham Vols. 1–2"),
                    relatedEras = listOf(SeerahEra.BEGINNING_OF_REVELATION, SeerahEra.EARLY_MAKKAH, SeerahEra.IMPORTANT_MAKKAH_EVENTS)
                ),
                SeerahBookChapter(
                    number = 3,
                    title = localized4(
                        "Hijrah & Complete Text of the Constitution of Madinah (Mithaq al-Madinah)",
                        "ہجرتِ مدینہ اور میثاقِ مدینہ کا مکمل تاریخی متن",
                        "الهجرة النبوية والنص الكامل لوثيقة المدينة",
                        "हिजरत और मदीना के संविधान (मीसाक़-ए-मदीना) का पूर्ण पाठ"
                    ),
                    volumeOrRef = localized4(
                        "Sirat Ibn Hisham Vol. 2 • Complete 47-Clause Civic Charter of Madinah",
                        "سیرتِ ابنِ ہشام جلد 2 • ہجرت، مسجدِ نبوی، مواخات اور میثاقِ مدینہ کی مکمل دفعات",
                        "السيرة النبوية ج٢ • الهجرة وبناء المسجد وكتاب النبي ﷺ بين المهاجرين والأنصار ويهود",
                        "सीरत इब्न हिशाम खंड 2 • हिजरत और मदीना का पूर्ण नागरिक संविधान"
                    ),
                    content = localized4(
                        "One of Sirat Ibn Hisham's greatest historical contributions is preserving the full Arabic text of the Constitution of Madinah—the world's earliest surviving written pluralistic civic charter—defining the Muhajirun, Ansar, and Jewish tribes of Madinah as a single political community with shared mutual defense, religious liberty ('to the Jews their religion and to the Muslims their religion'), rule of law, and protection for the oppressed.",
                        "سیرتِ ابنِ ہشام کا سب سے بڑا تاریخی کارنامہ 'میثاقِ مدینہ' کے مکمل عربی متن کو محفوظ کرنا ہے—جو دنیا کا قدیم ترین تحریری آئین مانا جاتا ہے۔ اس میں مہاجرین، انصار اور مدینہ کے یہودی قبائل کے مابین مشترکہ دفاع، مذہبی آزادی ('یہود کے لیے ان کا دین اور مسلمانوں کے لیے ان کا دین')، قانون کی بالادستی اور مظلوم کی حمایت کی تمام شقیں محفوظ ہیں۔",
                        "من أعظم مآثر سيرة ابن هشام حفظها للنص الكامل لصحيفة المدينة التي أرست دولة المواطنة والعدل والدفاع المشترك وحرية الاعتقاد بين مكونات المدينة.",
                        "सीरत इब्न हिशाम का सबसे बड़ा ऐतिहासिक योगदान मदीना के संविधान के पूर्ण पाठ को सुरक्षित रखना है, जिसमें धार्मिक स्वतंत्रता, साझा रक्षा और न्याय का उल्लेख है।"
                    ),
                    keyReferences = listOf("Sirat Ibn Hisham Vol. 2 (Kitab al-Nabi bayna al-Muhajirin wal-Ansar)"),
                    relatedEras = listOf(SeerahEra.HIJRAH_TO_MADINAH, SeerahEra.MADINAH_PERIOD, SeerahEra.TREATIES_EVENTS)
                ),
                SeerahBookChapter(
                    number = 4,
                    title = localized4(
                        "Complete Register of Battles, Expeditions, Delegations & Final Sermon",
                        "غزوات، سرایا، قبائل کے وفود اور خطبہ حجۃ الوداع کا مکمل ریکارڈ",
                        "تفاصيل الغزوات والسرايا والوفود وخطبة الوداع والوفاة",
                        "सभी ग़ज़वात, प्रतिनिधिमंडलों और अंतिम ख़ुत्बे का संपूर्ण विवरण"
                    ),
                    volumeOrRef = localized4(
                        "Sirat Ibn Hisham Vols. 3–4 • Badr to Farewell Pilgrimage & Passing of the Prophet ﷺ",
                        "سیرتِ ابنِ ہشام جلد 3 و 4 • بدر، احد، خندق، حدیبیہ، فتحِ مکہ، حنین، تبوک، وفود اور وصال",
                        "السيرة النبوية ج٣–٤ • الغزوات الكبرى، الوفود، حجة الوداع، والوفاة",
                        "सीरत इब्न हिशाम खंड 3–4 • बद्र से मक्का विजय, अंतिम हज और वफ़ात"
                    ),
                    content = localized4(
                        "Documents every major campaign (Ghazwah) and expedition (Sariyyah) with lists of participants and martyrs, the negotiations at Hudaybiyyah, the peaceful entry into Makkah, the delegations from Thaqif, Najran, Abd al-Qays, and Yemen, the full Farewell Sermon at Arafat, and the moving accounts of the Prophet's ﷺ final days and burial.",
                        "جلد سوم اور چہارم میں تمام غزوات اور سرایا، شرکائے بدر و شہدائے احد کے نام، صلح حدیبیہ کی شرائط، فتحِ مکہ، ثقیف و نجران و یمن کے وفود کی آمد، میدانِ عرفات میں خطبہ حجۃ الوداع، اور وصالِ نبوی ﷺ و تدفین کے مکمل واقعات محفوظ ہیں۔",
                        "توثق الأجزاء الأخيرة جميع الغزوات وأسماء البدريين وشهداء أحد ووفود العرب وخطبة حجة الوداع وأحداث الوفاة النبوية.",
                        "खंड 3 व 4 में बद्र से लेकर तबूक तक के सभी अभियानों, अरब प्रतिनिधिमंडलों, अंतिम ख़ुत्बे और वफ़ात का व्यापक ऐतिहासिक रिकॉर्ड है।"
                    ),
                    keyReferences = listOf("Sirat Ibn Hisham Vols. 3–4"),
                    relatedEras = listOf(SeerahEra.BATTLES_EXPEDITIONS, SeerahEra.TREATIES_EVENTS)
                )
            ),
            externalLinks = listOf(
                SeerahBookExternalLink(
                    label = localized4(
                        "Sirat Ibn Hisham — NYU Arabic Collections Online (Digital Library Record)",
                        "سیرتِ ابنِ ہشام — این وائی یو عربی ڈیجیٹل لائبریری ریکارڈ",
                        "السيرة النبوية لابن هشام — مكتبة جامعة نيويورك الرقمية (ACO)",
                        "सीरत इब्न हिशाम — NYU अरेबिक कलेक्शन्स ऑनलाइन (डिजिटल लाइब्रेरी)"
                    ),
                    platform = "NYU Arabic Collections Online",
                    url = "https://sites.dlib.nyu.edu/viewer/books/aub_aco002965/1",
                    linkType = SeerahLinkType.DIGITAL_LIBRARY_RECORD
                ),
                SeerahBookExternalLink(
                    label = localized4(
                        "Read Verified Arabic Text on Al-Maktabah Al-Shamela",
                        "المکتبۃ الشاملہ پر محقق عربی متن پڑھیں",
                        "تصفح النص العربي المحقق على المكتبة الشاملة",
                        "शामिला पर अरबी मूल पाठ देखें"
                    ),
                    platform = "Al-Shamela",
                    url = "https://shamela.ws/search?q=%D8%A7%D9%84%D8%B3%D9%8A%D8%B1%D8%A9+%D8%A7%D9%84%D9%86%D8%A8%D9%88%D9%8A%D8%A9+%D9%84%D8%A7%D8%A8%D9%86+%D9%87%D8%B4%D8%A7%D9%85",
                    linkType = SeerahLinkType.FULL_TEXT_ONLINE
                )
            ),
            languagesAvailable = localized4(
                "Arabic (Original 4 Vols.), Urdu & English Translations",
                "عربی (اصل 4 جلدیں)، اردو اور انگریزی تراجم",
                "العربية (الأصل) والأردية والإنجليزية",
                "अरबी (मूल 4 खंड), उर्दू और अंग्रेज़ी अनुवाद"
            ),
            publisherOrLibrary = localized4(
                "NYU Arabic Collections Online / American University of Beirut Library",
                "این وائی یو عربی ڈیجیٹل لائبریری / جامعہ بیروت",
                "مجموعة الكتب العربية الرقمية — جامعة نيويورك",
                "NYU अरेबिक कलेक्शन्स ऑनलाइन / डिजिटल आर्काइव"
            )
        ),

        // BOOK 6: Zad al-Ma'ad — Imam Ibn al-Qayyim
        SeerahReferenceBook(
            id = "book_zad_al_maad",
            orderIndex = 6,
            title = localized4(
                "Zad al-Ma'ad fi Hady Khayr al-Ibad (5 Volumes)",
                "زاد المعاد فی ہدی خیر العباد (مکمل 5 جلدیں — فقہ السیرۃ)",
                "زاد المعاد في هدي خير العباد (٥ مجلدات)",
                "ज़ाद अल-मआद फ़ी हद्य ख़ैर अल-इबाद (5 खंड)"
            ),
            originalTitle = "زاد المعاد في هدي خير العباد — الإمام ابن قيم الجوزية",
            author = localized4(
                "Imam Shams al-Din Ibn al-Qayyim al-Jawziyyah (691–751 AH)",
                "امام شمس الدین ابن قیم الجوزیہ رحمہ اللہ (691–751ھ)",
                "الإمام الحافظ شمس الدين ابن قيم الجوزية (ت ٧٥١ هـ)",
                "इमाम इब्न अल-क़य्यिम अल-जौज़िया (691–751 हि.)"
            ),
            eraAndYear = localized4(
                "8th Century AH (~1345 CE) • Supreme Masterpiece of Fiqh as-Seerah (Practical Prophetic Guidance)",
                "آٹھویں صدی ہجری • فقہ السیرۃ اور اسوۂ حسنہ کے عملی احکام پر بے نظیر شاہکار",
                "القرن الثامن الهجري • أعظم كتاب يجمع بين السيرة والفقه والهدي النبوي العملي",
                "आठवीं सदी हिजरी • सीरत और व्यावहारिक नबवी मार्गदर्शन का महानतम ग्रंथ"
            ),
            volumesInfo = localized4(
                "5 Verified Volumes (Shuaib al-Arnaut Edition; Complete Urdu Translation Available)",
                "5 محقق جلدیں (مکمل اردو ترجمہ دستیاب — عبادات، غزوات، طبِ نبوی اور قضاء)",
                "٥ مجلدات محققة • شاملة للعبادات والغزوات والطب النبوي والأقضية",
                "5 प्रमाणित खंड (उर्दू, अरबी व अंग्रेज़ी में उपलब्ध)"
            ),
            tier = SourceCredibilityTier.TIER_2_CLASSICAL_SEERAH,
            summary = localized4(
                "Written by Imam Ibn al-Qayyim largely from memory while traveling on pilgrimage, Zad al-Ma'ad uniquely transforms the Prophet's ﷺ biography into living guidance: after every event, battle, treaty, worship act, or domestic moment, Ibn al-Qayyim derives its authentic Fiqh rulings, spiritual wisdom, and practical lessons for Muslims in every age.",
                "امام ابن قیم رحمہ اللہ کا یہ بے مثال شاہکار سیرتِ نبوی ﷺ کو محض تاریخ نہیں بلکہ عملی زندگی کا دستور بنا کر پیش کرتا ہے۔ ہر غزوہ، معاہدہ، عبادت اور گھریلو معاملے کے بعد مصنف اس سے مستنبط ہونے والے شرعی احکام، حکمتیں اور فقہی فوائد نہایت بصیرت کے ساتھ بیان کرتے ہیں۔",
                "عمل فريد يربط أحداث السيرة النبوية باستنباط الفوائد الفقهية والتربوية؛ يعرض هدي النبي ﷺ في عباداته وغزواته وسفره وطبه وأقضيته بعمق علمي نادر.",
                "इमाम इब्न अल-क़य्यिम की यह अद्वितीय रचना नबी ﷺ की जीवनी के हर पहलू—इबादत, युद्ध, संधियाँ, चिकित्सा और न्याय—से व्यावहारिक जीवन के नियम और सबक निकालती है।"
            ),
            methodologyAndAuthenticity = localized4(
                "Grounded firmly in the Six Canonical Hadith Collections, Musnad Ahmad, and critical Hadith evaluation. Modern verified editions (e.g., Shuaib & Abd al-Qadir al-Arnaut) authenticate every single Hadith citation in the footnotes.",
                "صحاحِ ستہ، مسند احمد اور فنِ حدیث کی تنقید پر مبنی ہے۔ شعیب الارناؤط کی محقق طباعت اور مستند اردو تراجم میں ہر حدیث کی مکمل تخریج موجود ہے۔",
                "مبني على دواوين السنة الصحيحة ونقد المحدثين، وقد حُقق الكتاب تحقيقاً علمياً متقناً مع تخريج جميع أحاديثه.",
                "यह सिहाह-ए-सित्ता और मुसनद अहमद के गहन हदीस-आलोचना पर आधारित है, और इसके आधुनिक संस्करणों में हर हदीस का संदर्भ प्रमाणित है।"
            ),
            coveredEras = SeerahEra.entries,
            chapters = listOf(
                SeerahBookChapter(
                    number = 1,
                    title = localized4(
                        "Volumes 1 & 2: Complete Daily Guidance in Worship, Fasting, Zakat, Hajj & Adhkar",
                        "جلد 1 اور 2: نماز، روزہ، زکوٰۃ، حج اور صبح و شام کے اذکار میں اسوۂ نبوی ﷺ",
                        "المجلدان ١–٢: هديه ﷺ في الصلاة والجمعة والعيدين والصيام والزكاة والحج والأذكار",
                        "खंड 1–2: नमाज़, रोज़ा, ज़कात, हज और दैनिक ज़िक्र में नबवी तरीक़ा"
                    ),
                    volumeOrRef = localized4(
                        "Zad al-Ma'ad Vols. 1–2 • Prophetic Family, Names, Wudu, Salah, Ramadan, Hajjat al-Wada",
                        "زاد المعاد جلد 1 و 2 • خاندانِ نبوی، وضو، نماز، جمعہ، رمضان، حجۃ الوداع اور مسنون دعائیں",
                        "زاد المعاد ج١–٢ • خصائص النبي ﷺ وهديه في سائر العبادات والأدعية",
                        "ज़ाद अल-मआद खंड 1–2 • इबादत और दैनिक दुआओं का पूर्ण विवरण"
                    ),
                    content = localized4(
                        "Traces the Prophet's ﷺ exact day-to-day routine from waking for Tahajjud to sleeping: how he made Wudu, stood in Salah, delivered Friday sermons, prayed for rain and eclipses, observed Ramadan and I'tikaf, performed his Farewell Hajj step by step, and remembered Allah upon waking, traveling, eating, and facing distress.",
                        "ان دو جلدوں میں تہجد سے رات سونے تک رسول اللہ ﷺ کے روزمرہ معمولات، وضو، نماز، خطبہ جمعہ، عیدین، رمضان و اعتکاف، حجۃ الوداع کے ایک ایک رکن، اور سفر و حضر و غم و خوشی کے مسنون اذکار نہایت تفصیل اور صحیح احادیث کی روشنی میں بیان کیے گئے ہیں۔",
                        "يفصل هديه ﷺ اليومي في الطهارة والصلاة والخطب والصيام والاعتكاف وحجة الوداع والأذكار النبوية الثابتة في كل حال.",
                        "इसमें तहज्जुद से सोने तक नबी ﷺ की दैनिक इबादत, जुमा, रमज़ान, हज्जतुल वदा और हर स्थिति की मसनून दुआओं का विस्तृत वर्णन है।"
                    ),
                    keyReferences = listOf("Zad al-Ma'ad Vols. 1 & 2 (Arnaut Edition)"),
                    relatedEras = listOf(SeerahEra.CHARACTER_PERSONAL_LIFE, SeerahEra.TREATIES_EVENTS)
                ),
                SeerahBookChapter(
                    number = 2,
                    title = localized4(
                        "Volume 3: Battles, Treaties, Letters to Kings & Legal Wisdom (Fiqh of Seerah)",
                        "جلد 3: غزوات، صلحِ حدیبیہ، سلاطین کو خطوط اور فقہ السیرۃ کے اسباق",
                        "المجلد ٣: الغزوات والسرايا وصلح الحديبية ورسائل الملوك والفوائد المستنبطة",
                        "खंड 3: ग़ज़वात, हुदैबिया, शासकों को पत्र और सीरत की फ़िक़्ह"
                    ),
                    volumeOrRef = localized4(
                        "Zad al-Ma'ad Vol. 3 • Complete Chronology from Hijrah to Passing + 100s of Derived Principles",
                        "زاد المعاد جلد 3 • ہجرت سے وصال تک تمام غزوات، حدیبیہ، فتحِ مکہ، تبوک اور فقہی فوائد",
                        "زاد المعاد ج٣ • السيرة الكاملة من الهجرة إلى الوفاة مع استنباط الأحكام",
                        "ज़ाद अल-मआद खंड 3 • हिजरत से वफ़ात तक के युद्ध, संधियाँ और नियम"
                    ),
                    content = localized4(
                        "Volume 3 is celebrated worldwide as the premier analysis of the Madinah period. After narrating Badr, Uhud, Khandaq, Hudaybiyyah, Khaybar, Conquest of Makkah, Hunayn, Tabuk, and the delegations, Ibn al-Qayyim extracts dozens of timeless principles of leadership, consultation (Shura), ethical warfare (prohibiting harm to civilians, women, children, and trees), honoring treaties, and forgiving defeated enemies.",
                        "جلد سوم مدنی دور کی سیرت پر دنیا کی مقبول ترین تحقیقی تحریر ہے۔ بدر، احد، خندق، حدیبیہ، خیبر، فتحِ مکہ، حنین اور تبوک کے ہر واقعے کے بعد امام ابن قیمؒ قیادت، مشاورت، اخلاقیاتِ جنگ (عورتوں، بچوں، بوڑھوں اور درختوں کے تحفظ)، ایفائے عہد اور دشمنوں سے عفو و درگزر کے درجنوں زریں اصول مستنبط کرتے ہیں۔",
                        "يعد المجلد الثالث قمة في فقه السيرة، حيث يستخلص بعد كل غزوة ومعاهدة عشرات الدروس في القيادة والشورى وأخلاقيات الحرب والوفاء بالعهود.",
                        "खंड 3 में बद्र, उहुद, हुदैबिया, मक्का विजय और तबूक के बाद नेतृत्व, परामर्श (शूरा), युद्ध की नैतिकता और संधियों के पालन के दर्जनों सिद्धांत निकाले गए हैं।"
                    ),
                    keyReferences = listOf("Zad al-Ma'ad Vol. 3 (Fiqh of Hudaybiyyah & Fath Makkah)"),
                    relatedEras = listOf(SeerahEra.HIJRAH_TO_MADINAH, SeerahEra.MADINAH_PERIOD, SeerahEra.BATTLES_EXPEDITIONS, SeerahEra.TREATIES_EVENTS)
                ),
                SeerahBookChapter(
                    number = 3,
                    title = localized4(
                        "Volumes 4 & 5: Prophetic Medicine (At-Tibb an-Nabawi), Family Law & Judicial Rulings",
                        "جلد 4 اور 5: طبِ نبوی ﷺ، خاندانی معاشرت اور نبوی عدالتی فیصلے",
                        "المجلدان ٤–٥: الطب النبوي وأقضية النبي ﷺ في الأسرة والمعاملات",
                        "खंड 4–5: तिब्ब-ए-नबवी, पारिवारिक जीवन और नबवी न्याय निर्णय"
                    ),
                    volumeOrRef = localized4(
                        "Zad al-Ma'ad Vols. 4–5 • Health, Ruqyah, Marriage, Trade Ethics & Justice",
                        "زاد المعاد جلد 4 و 5 • حفظانِ صحت، مسنون رقیہ، نکاح و طلاق، تجارت اور قضاءِ نبوی ﷺ",
                        "زاد المعاد ج٤–٥ • هدي النبي ﷺ في الطب والرقية والأسرة والبيوع والقضاء",
                        "ज़ाद अल-मआद खंड 4–5 • स्वास्थ्य, रुक़या, परिवार और न्याय"
                    ),
                    content = localized4(
                        "Volume 4 presents the classic treatise on Prophetic Medicine (holistic balance of physical care, clean nutrition, honey, black seed, and authentic Quranic Ruqyah without superstition). Volume 5 compiles the Prophet's ﷺ actual judicial verdicts in family disputes, inheritance, fair trade, consumer protection, and rights of neighbors and children.",
                        "جلد چہارم میں 'طبِ نبوی ﷺ' کا مشہور رسالہ شامل ہے جس میں صحت و تندرستی، متوازن غذا، شہد، کلونجی اور توہمات سے پاک مسنون رقیہ کی وضاحت ہے۔ جلد پنجم میں خاندانی معاملات، وراثت، منصفانہ تجارت، صارفین کے تحفظ اور پڑوسیوں و بچوں کے حقوق پر رسول اللہ ﷺ کے عملی فیصلے یکجا کیے گئے ہیں۔",
                        "يتناول المجلد الرابع الطب النبوي والرقية الشرعية بعيداً عن الخرافات، بينما يجمع المجلد الخامس أقضية النبي ﷺ في الأسرة والمواريث والبيوع العادلة.",
                        "खंड 4 में तिब्ब-ए-नबवी और संतुलित स्वास्थ्य, जबकि खंड 5 में परिवार, विरासत, ईमानदार व्यापार और न्याय पर नबी ﷺ के वास्तविक निर्णय संकलित हैं।"
                    ),
                    keyReferences = listOf("Zad al-Ma'ad Vols. 4 & 5"),
                    relatedEras = listOf(SeerahEra.CHARACTER_PERSONAL_LIFE, SeerahEra.MADINAH_PERIOD)
                )
            ),
            externalLinks = listOf(
                SeerahBookExternalLink(
                    label = localized4(
                        "Zad al-Ma'ad — NYU Arabic Collections Online (Digital Library Record)",
                        "زاد المعاد — این وائی یو عربی ڈیجیٹل لائبریری ریکارڈ",
                        "زاد المعاد — مكتبة جامعة نيويورك الرقمية (ACO)",
                        "ज़ाद अल-मआद — NYU अरेबिक कलेक्शन्स ऑनलाइन (डिजिटल लाइब्रेरी)"
                    ),
                    platform = "NYU Arabic Collections Online",
                    url = "https://sites.dlib.nyu.edu/viewer/books/nyu_aco000825/1",
                    linkType = SeerahLinkType.DIGITAL_LIBRARY_RECORD
                ),
                SeerahBookExternalLink(
                    label = localized4(
                        "Read Verified Arabic Text on Al-Maktabah Al-Shamela",
                        "المکتبۃ الشاملہ پر زاد المعاد کا عربی متن پڑھیں",
                        "تصفح زاد المعاد على المكتبة الشاملة",
                        "शामिला पर अरबी मूल पाठ देखें"
                    ),
                    platform = "Al-Shamela",
                    url = "https://shamela.ws/search?q=%D8%B2%D8%A7%D8%AF+%D8%A7%D9%84%D9%85%D8%B9%D8%A7%D8%AF+%D9%81%D9%8A+%D9%87%D8%AF%D9%8A+%D8%AE%D9%8A%D8%B1+%D8%A7%D9%84%D8%B9%D8%A8%D8%A7%D8%AF",
                    linkType = SeerahLinkType.FULL_TEXT_ONLINE
                )
            ),
            languagesAvailable = localized4(
                "Arabic (Original 5 Vols.), Urdu & English Translations",
                "عربی (اصل 5 جلدیں)، اردو اور انگریزی تراجم",
                "العربية (الأصل في ٥ مجلدات) والأردية والإنجليزية",
                "अरबी (मूल 5 खंड), उर्दू और अंग्रेज़ी अनुवाद"
            ),
            publisherOrLibrary = localized4(
                "NYU Arabic Collections Online / Mu'assasat al-Risalah",
                "این وائی یو ڈیجیٹل لائبریری / مؤسسۃ الرسالہ",
                "مكتبة جامعة نيويورك الرقمية / مؤسسة الرسالة",
                "NYU अरेबिक कलेक्शन्स ऑनलाइन"
            )
        )
    )
}
