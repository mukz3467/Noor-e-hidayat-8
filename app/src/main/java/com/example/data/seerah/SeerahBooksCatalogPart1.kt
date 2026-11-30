package com.example.data.seerah

internal object SeerahBooksCatalogPart1 {
    val books: List<SeerahReferenceBook> = listOf(
        // BOOK 1: Ar-Raheeq Al-Makhtum (The Sealed Nectar)
        SeerahReferenceBook(
            id = "book_raheeq_al_makhtum",
            orderIndex = 1,
            title = localized4(
                "Ar-Raheeq Al-Makhtum (The Sealed Nectar)",
                "الرحیق المختوم (مکمل مستند سیرتِ نبوی ﷺ)",
                "الرحيق المختوم (بحث في السيرة النبوية)",
                "अर-रहीक़ अल-मख़्तूम (सीरत-उन-नबी ﷺ)"
            ),
            originalTitle = "الرحيق المختوم — بحث في السيرة النبوية",
            author = localized4(
                "Maulana Safi-ur-Rahman al-Mubarakpuri (1943–2006)",
                "مولانا صفی الرحمن مبارکپوری رحمہ اللہ (1943–2006)",
                "الشيخ صفي الرحمن المباركفوري رحمه الله",
                "मौलाना सफ़ी-उर-रहमान मुबारकपुरी"
            ),
            eraAndYear = localized4(
                "1396 AH / 1976 CE • First Prize Winner, Muslim World League Worldwide Seerah Competition",
                "1396ھ / 1976ء • رابطہ عالمِ اسلامی کے عالمی مقابلہ سیرت میں اول انعام یافتہ",
                "١٣٩٦ هـ / ١٩٧٦م • الفائز بالمركز الأول في مسابقة رابطة العالم الإسلامي للسيرة",
                "1396 हिजरी / 1976 ई. • मुस्लिम वर्ल्ड लीग वैश्विक सीरत प्रतियोगिता प्रथम पुरस्कार विजेता"
            ),
            volumesInfo = localized4(
                "1 Complete Comprehensive Volume • Chronological Masterpiece (Arabic, Urdu & English)",
                "1 مکمل جامع جلد • عربی، اردو اور انگریزی میں مقبول ترین مستند کتاب",
                "مجلد شامل واحد • مرتب ترتيباً زمنياً دقيقاً",
                "1 संपूर्ण विस्तृत खंड • अरबी, उर्दू और अंग्रेज़ी में उपलब्ध"
            ),
            tier = SourceCredibilityTier.TIER_3_SCHOLARLY_BIOGRAPHY,
            summary = localized4(
                "Widely regarded as the most balanced, verified modern single-volume biography of Prophet Muhammad ﷺ. Synthesizes Quranic verses, Sahih al-Bukhari, Sahih Muslim, Sirat Ibn Hisham, Zad al-Ma'ad, and Fath al-Bari into an unbroken chronological narrative from pre-Islamic Arabia to the Prophet's ﷺ passing.",
                "دورِ حاضر کی سب سے زیادہ پڑھی جانے والی، متوازن اور مستند یک جلدی سیرتِ نبوی ﷺ۔ مصنف نے قرآنِ مجید، صحیح بخاری، صحیح مسلم، سیرت ابن ہشام، زاد المعاد اور فتح الباری سے چھان بین کر کے زمانہ جاہلیت سے وصالِ نبوی ﷺ تک تمام واقعات کو مربوط تاریخی ترتیب میں بیان کیا ہے۔",
                "من أجمع وأدق كتب السيرة النبوية المعاصرة، يجمع بين الرواية الصحيحة والأسلوب الأدبي المحكم، مستنداً إلى القرآن الكريم والصحيحين وسيرة ابن هشام وزاد المعاد.",
                "आधुनिक युग की सबसे विश्वसनीय और व्यापक एक-खंडीय सीरत पुस्तक, जो क़ुरआन, सहीह बुख़ारी, सहीह मुस्लिम और प्राचीन सीरत ग्रंथों से प्रमाणित घटनाओं को क्रमबद्ध रूप में प्रस्तुत करती है।"
            ),
            methodologyAndAuthenticity = localized4(
                "Selected #1 out of 171 international scholarly manuscripts by a panel of senior Hadith and Seerah scholars in Makkah. Weak or fabricated reports are filtered out, dates are cross-checked against lunar calendars and Sahih narrations, and every battle, treaty, and diplomatic letter is documented with citations.",
                "مکہ مکرمہ میں عالمی علماء و محدثین کی کمیٹی نے دنیا بھر سے آئے 171 علمی مسودات میں سے اسے اول قرار دیا۔ ضعیف اور من گھڑت روایات سے اجتناب کیا گیا ہے، تاریخوں کی تحقیق قمری تقویم اور صحیح احادیث کی روشنی میں کی گئی ہے اور ہر غزوہ، معاہدہ اور مکتوبِ نبوی باحوالہ درج ہے۔",
                "اختيرت الأولى من بين ١٧١ بحثاً عالمياً في مكة المكرمة، مع تحري الصحيح واجتناب الموضوعات وضبط التواريخ والغزوات بالمصادر المعتمدة.",
                "मक्का में 171 अंतर्राष्ट्रीय पांडुलिपियों में प्रथम स्थान प्राप्त। इसमें कमज़ोर कथाओं को छोड़कर केवल सहीह और विश्वसनीय ऐतिहासिक स्रोतों का प्रयोग किया गया है।"
            ),
            coveredEras = SeerahEra.entries,
            chapters = listOf(
                SeerahBookChapter(
                    number = 1,
                    title = localized4(
                        "Arabia Before Islam, Noble Lineage & Forty Years Before Prophethood",
                        "عرب کے حالات، نسبِ مبارک اور نبوت سے قبل چالیس سال",
                        "موقع العرب وأقوامهم ونسبه الشريف وأربعون عاماً قبل النبوة",
                        "इस्लाम पूर्व अरब, पावन वंश और नुबुव्वत से पहले के चालीस वर्ष"
                    ),
                    volumeOrRef = localized4(
                        "Chapters 1–5 • Lineage, Birth in Year of Elephant, Youth, Hilf al-Fudul, Rebuilding Kaaba",
                        "ابواب 1 تا 5 • عرب کا جغرافیہ، ولادت، رضاعت، حلف الفضول، تعمیر کعبہ",
                        "الأبواب ١–٥ • أحوال العرب، المولد، الرضاع، حلف الفضول، بناء الكعبة",
                        "अध्याय 1–5 • अरब की स्थिति, जन्म, युवावस्था, हिल्फ़ुल फ़ुज़ूल, काबा निर्माण"
                    ),
                    content = localized4(
                        "Mubarakpuri opens by painting the religious, tribal, and political landscape of sixth-century Arabia—showing how the descendants of Prophet Ismail (AS) drifted from pure monotheism into idolatry around the Kaaba. He traces the Prophet's ﷺ verified genealogy through Adnan and Quraysh to Banu Hashim, then details the Year of the Elephant (~570 CE), the passing of Abdullah, his nursing in the clean desert air of Banu Sa'd with Halimah al-Sa'diyyah, the Opening of the Chest (Shaqq as-Sadr), the grief of losing his mother Aminah at Abwa at age six and grandfather Abd al-Muttalib at age eight, and the steadfast care of Abu Talib. He highlights the Prophet's ﷺ self-reliance as a shepherd and trustworthy merchant, his participation in the justice pact Hilf al-Fudul, his honorable marriage to Khadijah bint Khuwaylid (RA) at age twenty-five, and his decisive wisdom at age thirty-five when he prevented tribal bloodshed during the placement of the Black Stone (Hajar al-Aswad).",
                        "مولانا مبارکپوری کتاب کا آغاز چھٹی صدی عیسوی کے عرب کے مذہبی، قبائلی اور سیاسی ماحول سے کرتے ہیں کہ کس طرح اولادِ اسماعیل علیہ السلام خالص توحید سے ہٹ کر بت پرستی میں مبتلا ہوئی۔ اس کے بعد عدنان اور قریش سے بنو ہاشم تک نسبِ مبارک کی تحقیق بیان کی گئی ہے۔ پھر عام الفیل (تقریباً 570ء) میں ولادتِ باسعادت، والد حضرت عبداللہ کا انتقال، بنو سعد میں حضرت حلیمہ سعدیہ کے ہاں پرورش، واقعہ شقِ صدر، چھ سال کی عمر میں ابواء کے مقام پر والدہ حضرت آمنہ کا وصال، آٹھ سال کی عمر میں دادا عبدالمطلب کی وفات اور چچا ابو طالب کی سرپرستی کی مکمل تفصیل درج ہے۔ کتاب میں آپ ﷺ کی بکریاں چرانے، دیانت دارانہ تجارت، مظلوموں کی مدد کے معاہدے حلف الفضول میں شرکت، پچیس سال کی عمر میں سیدہ خدیجہ رضی اللہ عنہا سے نکاح اور پینتیس سال کی عمر میں تعمیرِ کعبہ کے وقت حجرِ اسود کی تنصیب میں حکمت سے قریش کو خونریزی سے بچانے کے واقعات نہایت تفصیل سے بیان کیے گئے ہیں۔",
                        "يستعرض المؤلف أحوال الجزيرة العربية الدينية والسياسية قبل البعثة، ثم يحقق النسب الشريف إلى عدنان، ويفصل المولد في عام الفيل والرضاع في بني سعد وشق الصدر ووفاة السيدة آمنة وجده عبد المطلب وكفالة أبي طالب، وحلف الفضول وزواجه من خديجة رضي الله عنها وتحكيمه في وضع الحجر الأسود.",
                        "मुबारकपुरी छठी शताब्दी के अरब की सामाजिक-धार्मिक स्थिति, पावन वंश, आमुल-फ़ील में जन्म, हलीमा सादिया के यहाँ परवरिश, माता आमिना व दादा के निधन, हिल्फ़ुल फ़ुज़ूल, हज़रत ख़दीजा से विवाह और काबा पुनर्निर्माण में हजर-ए-अस्वद रखने की बुद्धिमत्ता का विस्तृत वर्णन करते हैं।"
                    ),
                    keyReferences = listOf(
                        "Sahih Muslim 2276 (Noble Lineage)",
                        "Sahih al-Bukhari 2262 (Shepherding)",
                        "Sahih Muslim 162 (Shaqq as-Sadr)",
                        "Sirat Ibn Hisham Vol. 1"
                    ),
                    relatedEras = listOf(SeerahEra.BEFORE_PROPHETHOOD)
                ),
                SeerahBookChapter(
                    number = 2,
                    title = localized4(
                        "Cave of Hira, Secret & Public Da'wah, Persecution & Abyssinia",
                        "غارِ حرا میں پہلی وحی، خفیہ و اعلانیہ دعوت، مظالم اور ہجرتِ حبشہ",
                        "في ظلال النبوة: بدء الوحي والدعوة السرية والجهرية والهجرة إلى الحبشة",
                        "ग़ार-ए-हिरा, गुप्त व खुली दावत, अत्याचार और हबशा की हिजरत"
                    ),
                    volumeOrRef = localized4(
                        "Chapters 6–11 • First Revelation, Dar al-Arqam, Torture of Early Muslims, Two Migrations to Abyssinia",
                        "ابواب 6 تا 11 • بدء الوحی، دارِ ارقم، صحابہ پر مظالم، ہجرتِ حبشہ اولیٰ و ثانیہ",
                        "الأبواب ٦–١١ • غار حراء، دار الأرقم، الاضطهاد، الهجرتان إلى الحبشة",
                        "अध्याय 6–11 • पहली वह्य, दार-ए-अरक़म, उत्पीड़न, हबशा की दोनों हिजरतें"
                    ),
                    content = localized4(
                        "This section details the Prophet's ﷺ spiritual retreats in Cave Hira, the arrival of Angel Jibril (AS) with Surah al-Alaq (96:1–5), Khadijah's (RA) unforgettable words of reassurance, and the testimony of Waraqah ibn Nawfal. It chronicles the three years of quiet Da'wah in Dar al-Arqam—where Abu Bakr, Khadijah, Ali, Zayd ibn Harithah, Uthman, Zubayr, Talhah, and Abd al-Rahman ibn Awf (RA) accepted Islam—followed by the command to proclaim Islam publicly on Mount Safa (Surah ash-Shu'ara 26:214). Mubarakpuri documents the fierce persecution endured by Bilal, Ammar, Sumayyah, Yasir, and Khabbab (RA), the wisdom behind the two migrations to the just Christian king Najashi (Negus) of Abyssinia, Ja'far ibn Abi Talib's eloquent speech reciting Surah Maryam in the royal court, and the major turning point when Hamzah ibn Abd al-Muttalib and Umar ibn al-Khattab (RA) embraced Islam.",
                        "اس حصے میں غارِ حرا میں عبادت، حضرت جبریل علیہ السلام کی آمد اور سورۃ العلق کی ابتدائی پانچ آیات کے نزول، سیدہ خدیجہ رضی اللہ عنہا کی تسلی اور ورقہ بن نوفل کی گواہی کا مفصل تذکرہ ہے۔ تین سال تک دارِ ارقم میں خفیہ دعوت—جس میں حضرت ابوبکر، خدیجہ، علی، زید بن حارثہ اور عشرہ مبشرہ کے جلیل القدر صحابہ اسلام لائے—اور پھر کوہِ صفا پر اعلانیہ دعوت کی تفصیل بیان کی گئی ہے۔ مصنف نے حضرت بلال، یاسر، سمیہ، عمار اور خباب رضی اللہ عنہم پر قریش کے مظالم، عادل بادشاہ نجاشی کے ملک حبشہ کی طرف دو ہجرتوں، دربارِ نجاشی میں حضرت جعفر طیار کی تاریخی تقریر اور سورہ مریم کی تلاوت، اور حضرت حمزہ و حضرت عمر فاروق رضی اللہ عنہما کے قبولِ اسلام کے واقعات مستند حوالوں کے ساتھ قلم بند کیے ہیں۔",
                        "يفصل هذا القسم بدء الوحي في غار حراء، والدعوة السرية ثلاث سنوات في دار الأرقم، ثم الجهر على الصفا، وصبر المستضعفين كبلال وآل ياسر، والهجرتين إلى الحبشة وخطبة جعفر بن أبي طالب أمام النجاشي، وإسلام حمزة وعمر رضي الله عنهما.",
                        "इसमें ग़ार-ए-हिरा में पहली वह्य, तीन वर्ष की गुप्त दावत, सफ़ा पहाड़ी पर खुली घोषणा, सहाबा पर अत्याचार, हबशा के न्यायप्रिय राजा नजाशी के दरबार में जाफ़र तय्यार का भाषण और हमज़ा व उमर के इस्लाम स्वीकार करने का विस्तृत विवरण है।"
                    ),
                    keyReferences = listOf(
                        "Sahih al-Bukhari 3 (First Revelation)",
                        "Sahih al-Bukhari 4770 (Mount Safa)",
                        "Musnad Ahmad 1740 (Ja'far before Negus)"
                    ),
                    relatedEras = listOf(SeerahEra.BEGINNING_OF_REVELATION, SeerahEra.EARLY_MAKKAH)
                ),
                SeerahBookChapter(
                    number = 3,
                    title = localized4(
                        "Boycott of Shi'b Abi Talib, Year of Sorrow, Ta'if, Isra-Mi'raj & Hijrah",
                        "شعبِ ابی طالب کا مقاطعہ، عام الحزن، سفرِ طائف، معراج اور ہجرتِ مدینہ",
                        "المقاطعة وعام الحزن والطائف والإسراء والمعراج وبيعتا العقبة والهجرة",
                        "बहिष्कार, ग़म का वर्ष, ताइफ़, इसरा-मिराज और मदीना की हिजरत"
                    ),
                    volumeOrRef = localized4(
                        "Chapters 12–16 • 3-Year Boycott, Ta'if Mercy, Night Journey, Aqabah Pledges, Cave Thawr to Madinah",
                        "ابواب 12 تا 16 • تین سالہ مقاطعہ، طائف کی دعا، اسراء و معراج، بیعتِ عقبہ، غارِ ثور تا مدینہ",
                        "الأبواب ١٢–١٦ • حصار الشعب، الطائف، الإسراء والمعراج، العقبة، الهجرة النبوية",
                        "अध्याय 12–16 • तीन वर्षीय बहिष्कार, ताइफ़, मिराज, अक़बा की बैअत, हिजरत"
                    ),
                    content = localized4(
                        "Describes the harsh three-year social and economic boycott in Shi'b Abi Talib, followed by the Year of Sorrow (10th year of Prophethood) with the passing of both Abu Talib and Khadijah (RA). Mubarakpuri narrates the heartbreaking journey to Ta'if, where the Prophet ﷺ was stoned until his sandals filled with blood yet refused the Angel of the Mountains' offer to crush the city—praying instead for their descendants to worship Allah. He then details the miraculous Night Journey and Ascension (Al-Isra wal-Mi'raj) where the five daily prayers were prescribed, the First and Second Pledges of Aqabah with the Ansar of Yathrib, Mus'ab ibn Umayr's mission in Madinah, the Quraysh assassination plot at Dar an-Nadwah, Ali (RA) sleeping in the Prophet's ﷺ bed to return trusts, the three nights in Cave Thawr with Abu Bakr (RA), the pursuit of Suraqah ibn Malik, the founding of Masjid Quba, and the joyous arrival in Madinah.",
                        "اس باب میں شعبِ ابی طالب کے تین سالہ سخت سماجی و معاشی مقاطعے، دسویں نبوی (عام الحزن) میں ابو طالب اور ام المؤمنین حضرت خدیجہ رضی اللہ عنہا کے وصال، اور طائف کے دردناک سفر کا مکمل احوال ہے جہاں لہولہان ہونے کے باوجود رحمۃ للعالمین ﷺ نے پہاڑوں کے فرشتے کو شہر تباہ کرنے سے روکا اور ان کی نسلوں کی ہدایت کی دعا فرمائی۔ پھر واقعہ اسراء و معراج اور پانچ نمازوں کی فرضیت، انصارِ مدینہ کے ساتھ بیعتِ عقبہ اولیٰ و ثانیہ، حضرت مصعب بن عمیر کی مدینہ میں دعوتی جدوجہد، دارالندوہ کی قتل کی سازش، امانتوں کی واپسی کے لیے حضرت علی کا بسترِ نبوی پر سونا، حضرت ابوبکر کے ساتھ غارِ ثور میں تین راتیں، سراقہ بن مالک کا تعاقب، مسجدِ قباء کی بنیاد اور مدینہ منورہ میں تاریخی استقبال کی مکمل روئیداد بیان کی گئی ہے۔",
                        "يتناول حصار شعب أبي طالب ثلاث سنوات، وعام الحزن بوفاة أبي طالب وخديجة، ورحلة الطائف ودعاء النبي ﷺ لهم بالهداية، ثم معجزة الإسراء والمعراج وفرض الصلوات الخمس، وبيعتي العقبة، ومؤامرة دار الندوة، ومبيت علي رضي الله عنه، ورحلة الهجرة وغار ثور وتأسيس مسجد قباء.",
                        "इसमें तीन साल के सामाजिक बहिष्कार, ग़म के वर्ष, ताइफ़ यात्रा में नबी ﷺ की असीम दया, इसरा-मिराज व पाँच नमाज़ों के फ़र्ज़ होने, अक़बा की बैअतों, ग़ार-ए-सौर और मदीना आगमन का विस्तार से वर्णन है।"
                    ),
                    keyReferences = listOf(
                        "Sahih al-Bukhari 3231 (Ta'if & Angel of Mountains)",
                        "Sahih Muslim 162 (Isra & Mi'raj)",
                        "Sahih al-Bukhari 3905 (Hijrah & Cave Thawr)",
                        "Quran 9:40 & 17:1"
                    ),
                    relatedEras = listOf(SeerahEra.IMPORTANT_MAKKAH_EVENTS, SeerahEra.HIJRAH_TO_MADINAH)
                ),
                SeerahBookChapter(
                    number = 4,
                    title = localized4(
                        "Founding the Madinah Society & Defensive Battles (Badr, Uhud, Khandaq)",
                        "مدنی معاشرے کی تشکیل اور اہم غزوات (بدر، احد، احزاب)",
                        "بناء المجتمع المدني والغزوات الكبرى: بدر وأحد والأحزاب",
                        "मदीना समाज की स्थापना और प्रमुख ग़ज़वात (बद्र, उहुद, ख़ंदक़)"
                    ),
                    volumeOrRef = localized4(
                        "Chapters 17–24 • Masjid an-Nabawi, Mu'akhat, Mithaq al-Madinah, Badr (2 AH), Uhud (3 AH), Trench (5 AH)",
                        "ابواب 17 تا 24 • مسجد نبوی، مواخات، میثاقِ مدینہ، غزوہ بدر، غزوہ احد اور غزوہ خندق",
                        "الأبواب ١٧–٢٤ • المسجد النبوي، المؤاخاة، صحيفة المدينة، بدر، أحد، الخندق",
                        "अध्याय 17–24 • मस्जिद-ए-नबवी, भाईचारा, मदीना संविधान, बद्र, उहुद और ख़ंदक़"
                    ),
                    content = localized4(
                        "Examines the four pillars the Prophet ﷺ established immediately upon arriving in Madinah: building Masjid an-Nabawi as a spiritual and civic center, establishing deep brotherhood (Mu'akhat) between Muhajirun and Ansar, instituting the Adhan, and drafting the Constitution of Madinah (Mithaq al-Madinah) defining mutual defense and religious freedom among tribes. Mubarakpuri then presents an analytical, map-grounded study of the decisive early battles: Badr (17 Ramadan 2 AH) where 313 believers defeated a 1,000-strong Quraysh army with angelic aid and treated captives humanely (teaching literacy as ransom); Uhud (Shawwal 3 AH), highlighting the archers' lesson on obedience, the martyrdom of Hamzah (RA), and the Prophet's ﷺ steadfast courage; and the Battle of the Trench / Confederates (5 AH), detailing Salman al-Farsi's trench strategy against 10,000 allied troops and the endurance of hunger and siege.",
                        "اس حصے میں مدینہ منورہ پہنچتے ہی رسول اللہ ﷺ کے چار بنیادی اقدامات کا تفصیلی مطالعہ ہے: مسجدِ نبوی کی تعمیر، مہاجرین و انصار کے درمیان تاریخی مواخات (بھائی چارہ)، اذان کی ابتدا اور میثاقِ مدینہ جس میں تمام قبائل کے شہری حقوق، مذہبی آزادی اور مشترکہ دفاع کے اصول طے ہوئے۔ اس کے بعد ابتدائی فیصلہ کن غزوات کا محققانہ تجزیہ ہے: غزوہ بدر (17 رمضان 2ھ) جہاں 313 صحابہ کو فتحِ مبین نصیب ہوئی اور قیدیوں سے مثالی حسنِ سلوک کیا گیا (تعلیم کے بدلے رہائی)؛ غزوہ احد (شوال 3ھ) میں تیراندازوں کے واقعے سے اطاعتِ نبوی کا درس، حضرت حمزہ کی شہادت اور آپ ﷺ کی استقامت؛ اور غزوہ خندق/احزاب (5ھ) میں حضرت سلمان فارسی کے مشورے سے خندق کی کھدائی اور دس ہزار کے لشکر کے مقابلے میں صبر و ثبات کی تفصیل درج ہے۔",
                        "يتناول بناء المسجد النبوي والمؤاخاة ووثيقة المدينة، ثم يحلل بدقة غزوة بدر الكبرى ومعاملة الأسرى، وغزوة أحد ودروس طاعة الرسول ﷺ واستشهاد حمزة، وغزوة الأحزاب وحفر الخندق بمشورة سلمان الفارسي رضي الله عنه.",
                        "इसमें मस्जिद-ए-नबवी का निर्माण, मुहाजिरीन-अंसार भाईचारा, मदीना का संविधान तथा बद्र, उहुद और ख़ंदक़ की लड़ाइयों का सटीक ऐतिहासिक और रणनीतिक विवरण दिया गया है।"
                    ),
                    keyReferences = listOf(
                        "Quran 3:123–159 (Badr & Uhud)",
                        "Quran 33:9–25 (Battle of the Confederates)",
                        "Sahih al-Bukhari Book 64 (Kitab al-Maghazi)"
                    ),
                    relatedEras = listOf(SeerahEra.MADINAH_PERIOD, SeerahEra.BATTLES_EXPEDITIONS)
                ),
                SeerahBookChapter(
                    number = 5,
                    title = localized4(
                        "Treaty of Hudaybiyyah, Letters to World Rulers, Khaybar & Conquest of Makkah",
                        "صلحِ حدیبیہ، سلاطینِ عالم کو خطوط، غزوہ خیبر اور فتحِ مکہ",
                        "صلح الحديبية ومكاتبة الملوك وفتح خيبر وفتح مكة الأعظم",
                        "हुदैबिया की संधि, सम्राटों को पत्र, ख़ैबर और मक्का की विजय"
                    ),
                    volumeOrRef = localized4(
                        "Chapters 25–29 • Hudaybiyyah (6 AH), Letters to Heraclius/Chosroes/Muqawqis, Khaybar (7 AH), Fath Makkah (8 AH)",
                        "ابواب 25 تا 29 • صلح حدیبیہ (6ھ)، بادشاہوں کو دعوتی خطوط، خیبر، موتہ اور فتحِ مکہ (8ھ)",
                        "الأبواب ٢٥–٢٩ • الحديبية، رسائل الملوك، خيبر، مؤتة، فتح مكة",
                        "अध्याय 25–29 • हुदैबिया, विश्व शासकों को पत्र, ख़ैबर, मुता और मक्का विजय"
                    ),
                    content = localized4(
                        "Chronicles how the Treaty of Hudaybiyyah (6 AH)—called a 'Clear Victory' (Fathan Mubina) by Surah al-Fath (48:1)—opened ten years of peace during which Islam spread exponentially across Arabia. Details the Prophet's ﷺ diplomatic letters sealed with 'Muhammad Rasul Allah' sent to Emperor Heraclius of Byzantium, Khosrow of Persia, the Muqawqis of Egypt, and the Negus of Abyssinia, including Abu Sufyan's famous dialogue with Heraclius recorded in Sahih al-Bukhari. Covers the expedition of Khaybar (7 AH), the Umrah of Fulfilment, the heroic Battle of Mu'tah (8 AH), and the grand, virtually bloodless Conquest of Makkah (20 Ramadan 8 AH)—where the Prophet ﷺ entered Makkah with his head bowed in humility upon his camel, cleared the Kaaba of 360 idols while reciting Quran 17:81, and granted general amnesty to his former persecutors.",
                        "اس حصے میں 6 ہجری کی صلحِ حدیبیہ کا تفصیلی مطالعہ ہے جسے قرآنِ مجید (سورۃ الفتح) نے 'فتحِ مبین' قرار دیا اور جس کے نتیجے میں امن کے ماحول میں اسلام تیزی سے پھیلا۔ پھر 'محمد رسول اللہ' کی مہر کے ساتھ روم کے بادشاہ ہرقل، ایران کے کسریٰ، مصر کے مقوقس اور حبشہ کے نجاشی کو بھیجے گئے دعوتی خطوط اور صحیح بخاری میں مذکور ہرقل و ابوسفیان کے تاریخی مکالمے کا بیان ہے۔ اس کے بعد غزوہ خیبر (7ھ)، عمرۃ القضاء، غزوہ موتہ (8ھ) اور 20 رمضان 8ھ کو فتحِ مکہ کا ایمان افروز منظر بیان کیا گیا ہے، جب رسول اللہ ﷺ نے انتہائی عاجزی سے سر جھکائے مکہ میں داخل ہو کر کعبہ کو 360 بتوں سے پاک فرمایا اور اپنے تمام سابقہ دشمنوں کو عام معافی عطا فرمائی۔",
                        "يعرض صلح الحديبية الذي سماه القرآن فتحاً مبيناً، ومكاتبة الملوك والأمراء، وحوار هرقل وأبي سفيان، وفتح خيبر وعمرة القضاء وغزوة مؤتة، ثم فتح مكة الأعظم ودخول النبي ﷺ متواضعاً وعفوه العام عن قريش.",
                        "इसमें हुदैबिया की संधि (फ़त्ह-ए-मुबीन), रोम व ईरान के शासकों को भेजे गए पत्र, ख़ैबर, मुता और 8 हिजरी में मक्का की शांतिपूर्ण विजय तथा आम माफ़ी का विस्तार से वर्णन है।"
                    ),
                    keyReferences = listOf(
                        "Sahih al-Bukhari 7 (Letter to Heraclius)",
                        "Sahih al-Bukhari 2731 (Treaty of Hudaybiyyah)",
                        "Sahih al-Bukhari 4280–4290 (Conquest of Makkah)",
                        "Quran 48:1–29"
                    ),
                    relatedEras = listOf(SeerahEra.TREATIES_EVENTS, SeerahEra.BATTLES_EXPEDITIONS)
                ),
                SeerahBookChapter(
                    number = 6,
                    title = localized4(
                        "Hunayn, Tabuk, Year of Delegations, Farewell Sermon, Passing & Noble Character",
                        "حنین، تبوک، عام الوفود، خطبہ حجۃ الوداع، وصالِ مبارک اور شمائلِ نبوی ﷺ",
                        "حنين وتبوك وعام الوفود وحجة الوداع والوفاة والشمائل المحمدية",
                        "हुनैन, तबूक, प्रतिनिधिमंडलों का वर्ष, अंतिम हज, वफ़ात और पावन चरित्र"
                    ),
                    volumeOrRef = localized4(
                        "Chapters 30–35 • Hunayn & Ta'if (8 AH), Tabuk (9 AH), Delegations, Hajjat al-Wada (10 AH), Passing (11 AH), Household & Akhlaq",
                        "ابواب 30 تا 35 • حنین و طائف، غزوہ تبوک، وفودِ عرب، حجۃ الوداع (10ھ)، وصالِ نبوی (11ھ) اور اخلاقِ کریمہ",
                        "الأبواب ٣٠–٣٥ • حنين وتبوك، الوفود، حجة الوداع، الرفيق الأعلى، البيت النبوي والصفات",
                        "अध्याय 30–35 • हुनैन, तबूक, अरब प्रतिनिधिमंडल, हज्जतुल वदा, वफ़ात और चरित्र"
                    ),
                    content = localized4(
                        "Concludes the Prophet's ﷺ earthly mission with the lessons of Hunayn (showing victory comes from Allah, not numbers), the arduous summer march to Tabuk (9 AH) where Abu Bakr, Umar, and Uthman (RA) set timeless standards of generosity, and the Year of Delegations when tribes across Arabia entered Islam in multitudes (Surah an-Nasr). Mubarakpuri presents the full Farewell Pilgrimage (10 AH) and Arafat Sermon establishing the sanctity of life, property, women's rights, abolition of usury (Riba), and racial equality, followed by the deeply moving account of the Prophet's ﷺ final days in Aishah's (RA) room, his final counsel on Salah and kindness to the vulnerable, his passing in Rabi' al-Awwal 11 AH, and an encyclopedic closing portrait of his physical beauty, household, worship, humility, and unmatched mercy.",
                        "کتاب کے آخری ابواب میں غزوہ حنین (کہ فتح کثرتِ تعداد سے نہیں بلکہ اللہ کی نصرت سے ملتی ہے)، غزوہ تبوک (9ھ) میں صحابہ کرام کے ایثار اور عام الوفود (جب عرب کے تمام قبائل جوق در جوق اسلام میں داخل ہوئے) کی مکمل تفصیل درج ہے۔ اس کے بعد 10 ہجری کے حجۃ الوداع اور میدانِ عرفات کے عالمی منشورِ انسانیت کا تفصیلی بیان ہے جس میں جان و مال کے تحفظ، خواتین کے حقوق، سود کے خاتمے اور نسلی مساوات کا اعلان فرمایا گیا۔ آخر میں سیدہ عائشہ رضی اللہ عنہا کے حجرے میں مرضِ وفات، نماز اور کمزوروں کے حقوق کی آخری وصیت، 11 ہجری میں رفیقِ اعلیٰ سے وصال، اور ازواجِ مطہرات و اخلاقِ نبوی ﷺ کا جامع خاکہ پیش کیا گیا ہے۔",
                        "يختتم الكتاب بغزوة حنين وتبوك وعام الوفود، ثم خطبة حجة الوداع الجامعة لحقوق الإنسان وإبطال الربا، فأحداث المرض الأخير ووصاياه ﷺ بالصلاة والنساء والالتحاق بالرفيق الأعلى، ثم فصل وافٍ عن البيت النبوي وصفاته وأخلاقه ﷺ.",
                        "अंतिम अध्यायों में हुनैन, तबूक, अरब के प्रतिनिधिमंडल, अंतिम हज का ऐतिहासिक मानवता घोषणापत्र, बीमारी के अंतिम दिन, वफ़ात और नबी ﷺ के पावन चरित्र व पारिवारिक जीवन का संपूर्ण विवरण है।"
                    ),
                    keyReferences = listOf(
                        "Sahih Muslim 1218 (Farewell Pilgrimage & Sermon)",
                        "Sahih al-Bukhari 4440–4460 (Final Days & Passing)",
                        "Quran 5:3 & 110:1–3"
                    ),
                    relatedEras = listOf(SeerahEra.TREATIES_EVENTS, SeerahEra.CHARACTER_PERSONAL_LIFE)
                )
            ),
            externalLinks = listOf(
                SeerahBookExternalLink(
                    label = localized4(
                        "Ar-Raheeq Al-Makhtum (Urdu Edition) — Darussalam Publishers",
                        "الرحیق المختوم (اردو ایڈیشن) — دارالسلام پبلشرز",
                        "الرحيق المختوم (النسخة الأردية) — دار السلام للنشر",
                        "अर-रहीक़ अल-मख़्तूम (उर्दू संस्करण) — दारुस्सलाम पब्लिशर्स"
                    ),
                    platform = "Darussalam",
                    url = "https://darussalam.pk/products/ar-raheeq-al-makhtum-urdu",
                    linkType = SeerahLinkType.PUBLISHER_PURCHASE_PAGE
                ),
                SeerahBookExternalLink(
                    label = localized4(
                        "Browse Ar-Raheeq Al-Makhtum Editions on Internet Archive",
                        "الرحیق المختوم کے ایڈیشنز انٹرنیٹ آرکائیو پر دیکھیں",
                        "تصفح نسخ الرحيق المختوم على أرشيف الإنترنت",
                        "इंटरनेट आर्काइव पर अर-रहीक़ अल-मख़्तूम संस्करण देखें"
                    ),
                    platform = "Internet Archive",
                    url = "https://archive.org/search?query=Ar-Raheeq+Al-Makhtum+Mubarakpuri",
                    linkType = SeerahLinkType.DIGITAL_LIBRARY_RECORD
                )
            ),
            languagesAvailable = localized4(
                "Arabic, Urdu, English, Hindi & 20+ Languages",
                "عربی، اردو، انگریزی، ہندی اور 20 سے زائد زبانیں",
                "العربية والأردية والإنجليزية والهندية وغيرها",
                "अरबी, उर्दू, अंग्रेज़ी, हिंदी व अन्य भाषाएँ"
            ),
            publisherOrLibrary = localized4(
                "Darussalam Publishers / Muslim World League Award Edition",
                "دارالسلام پبلشرز / رابطہ عالمِ اسلامی",
                "دار السلام للنشر والتوزيع",
                "दारुस्सलाम पब्लिशर्स / मुस्लिम वर्ल्ड लीग"
            )
        ),

        // BOOK 2: Seerat-un-Nabi (7 Volumes) — Allama Shibli Nomani & Syed Sulaiman Nadvi
        SeerahReferenceBook(
            id = "book_seerat_un_nabi_shibli",
            orderIndex = 2,
            title = localized4(
                "Seerat-un-Nabi ﷺ (Complete 7-Volume Encyclopedia)",
                "سیرت النبی ﷺ (مکمل 7 جلدیں — مستند علمی موسوعہ)",
                "سيرة النبي ﷺ (الموسوعة العلمية في ٧ مجلدات)",
                "सीरत-उन-नबी ﷺ (संपूर्ण 7 खंड विश्वकोश)"
            ),
            originalTitle = "سیرت النبی ﷺ — دارالمصنفین شبلی اکیڈمی اعظم گڑھ",
            author = localized4(
                "Allama Shibli Nomani (d. 1914) & Allama Syed Sulaiman Nadvi (d. 1953)",
                "علامہ شبلی نعمانیؒ اور علامہ سید سلیمان ندویؒ",
                "العلامة شبلي النعماني والعلامة السيد سليمان الندوي رحمهما الله",
                "अल्लामा शिबली नोमानी एवं अल्लामा सैयद सुलेमान नदवी"
            ),
            eraAndYear = localized4(
                "1914–1938 CE • Darul Musannefin Shibli Academy, Azamgarh",
                "1914ء تا 1938ء • دارالمصنفین شبلی اکیڈمی، اعظم گڑھ",
                "١٩١٤–١٩٣٨م • دار المصنفين شبلي أكاديمي",
                "1914–1938 ई. • दारुल मुसन्निफ़ीन शिबली अकादमी"
            ),
            volumesInfo = localized4(
                "7 Monumental Volumes (~4,500+ Pages) • Urdu Masterpiece (Also Translated to English)",
                "7 ضخیم علمی جلدیں (4500 سے زائد صفحات) • اردو زبان کی سب سے عظیم کتابِ سیرت",
                "٧ مجلدات ضخمة • أوسع موسوعة سيرية باللغة الأردية",
                "7 विस्तृत खंड (4500+ पृष्ठ) • उर्दू में सबसे महान सीरत विश्वकोश"
            ),
            tier = SourceCredibilityTier.TIER_3_SCHOLARLY_BIOGRAPHY,
            summary = localized4(
                "The crowning achievement of South Asian Islamic scholarship. Begun by Allama Shibli Nomani (Volumes 1–2) and completed over two decades by his foremost disciple Allama Syed Sulaiman Nadvi (Volumes 3–7), this seven-volume encyclopedia covers not only every historical event of the Prophet's ﷺ life, but also his miracles, theology, worship, ethics, governance, family life, and social reform with rigorous Hadith criticism.",
                "برصغیر اور عالمِ اسلام میں اردو زبان کی سب سے عظیم اور جامع علمی کتابِ سیرت۔ اس کی ابتدائی دو جلدیں علامہ شبلی نعمانیؒ نے تحریر فرمائیں اور بقیہ پانچ جلدیں ان کے جلیل القدر شاگرد علامہ سید سلیمان ندویؒ نے بیس سال کی شبانہ روز تحقیق سے مکمل کیں۔ یہ سات جلدیں صرف تاریخی واقعات نہیں بلکہ معجزات، عقائد، عبادات، اخلاق، معاشرت اور حقوقِ انسانی پر مکمل تحقیقی دائرۃ المعارف ہیں۔",
                "أعظم موسوعة في السيرة النبوية بالأردية، بدأها العلامة شبلي النعماني وأتمها تلميذه العلامة سليمان الندوي في سبعة مجلدات، تجمع بين التحقيق التاريخي ونقد الروايات وبيان الهدي النبوي في العقيدة والعبادة والأخلاق والمعاملات.",
                "उर्दू भाषा में सीरत-उन-नबी का सबसे विशाल और प्रामाणिक सात-खंडीय शोध ग्रंथ, जिसमें ऐतिहासिक घटनाओं के साथ-साथ आस्था, इबादत, नैतिकता, शासन और मानवाधिकारों का गहन अध्ययन है।"
            ),
            methodologyAndAuthenticity = localized4(
                "Establishes a pioneering principle of historical verification: Quran first, followed by Sahih Hadith (Riwayah and Dirayah criticism), then earliest Seerah historians (Ibn Ishaq, Ibn Sa'd, Tabari) weighed strictly against reason and authentic chains. Refutes orientalist distortions using primary Arabic manuscripts.",
                "اس کتاب کا بنیادی اصولِ تحقیق یہ ہے کہ سب سے پہلے قرآنِ مجید، پھر صحیح احادیث (روایت اور درایت کے اصولوں پر پرکھ کر)، اور اس کے بعد قدیم کتبِ سیرت و تاریخ (ابن اسحاق، ابن سعد، طبری) سے استدلال کیا گیا ہے۔ مستشرقین کے اعتراضات کے مدلل علمی جوابات قدیم عربی مخطوطات سے دیے گئے ہیں۔",
                "تعتمد منهجاً نقدياً صارماً يقدم القرآن ثم الصحيح من السنة وفق قواعد الرواية والدراية، وتناقش شبهات المستشرقين بالوثائق الأصلية.",
                "इसकी शोध पद्धति क़ुरआन और सहीह हदीसों को सर्वोच्च प्राथमिकता देती है तथा ऐतिहासिक कथाओं को कड़ी आलोचनात्मक कसौटी पर परखती है।"
            ),
            coveredEras = SeerahEra.entries,
            chapters = listOf(
                SeerahBookChapter(
                    number = 1,
                    title = localized4(
                        "Volume 1: Science of Seerah, Birth, Makkah Period & Hijrah to Madinah",
                        "جلد اول: فنِ سیرت کی تاریخ، ولادت، مکی دور اور ہجرتِ مدینہ",
                        "المجلد الأول: تاريخ فن السيرة والعهد المكي والهجرة إلى المدينة",
                        "खंड 1: सीरत का इतिहास, मक्का का दौर और मदीना हिजरत"
                    ),
                    volumeOrRef = localized4(
                        "Vol. 1 (by Allama Shibli Nomani) • Pre-Prophethood through 5 AH",
                        "جلد 1 (علامہ شبلی نعمانیؒ) • اصولِ سیرت، ولادت، بعثت، ہجرت تا غزوہ احزاب",
                        "المجلد ١ • من المولد والبعثة إلى الهجرة وغزوة الأحزاب",
                        "खंड 1 • जन्म, नुबुव्वत, हिजरत और प्रारंभिक ग़ज़वात"
                    ),
                    content = localized4(
                        "Opens with a masterly scholarly introduction explaining how Seerah writing evolved from the Companions (Urwah ibn az-Zubayr, Aban ibn Uthman) to Ibn Ishaq, Ibn Hisham, Waqidi, Ibn Sa'd, and Tabari, and how Hadith scholars applied strict Isnad verification. Shibli then traces the Prophet's ﷺ early life in Makkah, the spiritual preparation before revelation, the moral transformation of the early believers, the persecution in Makkah, the Hijrah, the civic transformation of Madinah, and a thorough critical study of Badr, Uhud, and the Confederates—distinguishing verified military ethics from exaggerated wartime reports.",
                        "جلد اول کا آغاز ایک شاندار علمی مقدمے سے ہوتا ہے جس میں فنِ سیرت نگاری کی ابتدا (عروہ بن زبیر، ابن شہاب زہری، ابن اسحاق، ابن ہشام، ابن سعد اور طبری) اور محدثین کے اصولِ روایت و درایت کی وضاحت کی گئی ہے۔ اس کے بعد علامہ شبلیؒ مکہ مکرمہ میں ولادت، بچپن، نبوت، مکی دور کی آزمائشوں، ہجرتِ مدینہ، اسلامی ریاست کے قیام اور بدر، احد و احزاب کے غزوات کا عالمانہ اور غیر جانبدارانہ تاریخی تجزیہ پیش کرتے ہیں۔",
                        "يستهل المجلد بمقدمة علمية بديعة حول نشأة علم السيرة ومناهج المحدثين والمؤرخين، ثم يعرض العهد المكي والهجرة وبناء الدولة والغزوات الأولى بتحقيق رصين.",
                        "खंड 1 की शुरुआत सीरत लेखन के इतिहास और हदीस-आलोचना के सिद्धांतों से होती है, जिसके बाद मक्का का दौर, हिजरत और शुरुआती युद्धों का विस्तृत विश्लेषण है।"
                    ),
                    keyReferences = listOf(
                        "Seerat-un-Nabi Vol. 1 (Introduction on Ilm as-Seerah)",
                        "Sahih al-Bukhari & Sahih Muslim Cross-Checks"
                    ),
                    relatedEras = listOf(
                        SeerahEra.BEFORE_PROPHETHOOD,
                        SeerahEra.BEGINNING_OF_REVELATION,
                        SeerahEra.EARLY_MAKKAH,
                        SeerahEra.IMPORTANT_MAKKAH_EVENTS,
                        SeerahEra.HIJRAH_TO_MADINAH
                    )
                ),
                SeerahBookChapter(
                    number = 2,
                    title = localized4(
                        "Volume 2: Hudaybiyyah, Conquest of Makkah, Final Days, Household & Administration",
                        "جلد دوم: صلحِ حدیبیہ، فتحِ مکہ، وصالِ مبارک، نظم و نسق اور ازواجِ مطہرات",
                        "المجلد الثاني: من الحديبية إلى فتح مكة والوفاة والنظام الإداري والبيت النبوي",
                        "खंड 2: हुदैबिया, मक्का विजय, वफ़ात, प्रशासन और पारिवारिक जीवन"
                    ),
                    volumeOrRef = localized4(
                        "Vol. 2 (Shibli Nomani & Syed Sulaiman Nadvi) • 6 AH to 11 AH + Statecraft & Family",
                        "جلد 2 • صلح حدیبیہ تا 11ھ وصالِ نبوی ﷺ، ملکی انتظام، عدلیہ، معیشت اور خانگی زندگی",
                        "المجلد ٢ • الأحداث من السنة ٦ إلى ١١ هـ، الإدارة والقضاء والأسرة النبوية",
                        "खंड 2 • 6 से 11 हिजरी की घटनाएँ, न्याय व्यवस्था और पारिवारिक जीवन"
                    ),
                    content = localized4(
                        "Covers the pivotal final six years in Madinah—Hudaybiyyah, letters to world emperors, Khaybar, Conquest of Makkah, Hunayn, Tabuk, the Year of Delegations, the Farewell Pilgrimage, and the Prophet's ﷺ passing—followed by an unmatched institutional study of the Prophetic state: how governors and judges were appointed, how Zakat and public treasury (Bayt al-Mal) served the poor, how treaties with non-Muslim communities were honored, and the wisdom and nobility of the Prophet's ﷺ household and wives (Mothers of the Believers).",
                        "جلد دوم میں صلحِ حدیبیہ، سلاطین کو دعوتی خطوط، خیبر، فتحِ مکہ، حنین، تبوک، عام الوفود، حجۃ الوداع اور وصالِ نبوی ﷺ کے بعد ریاستِ مدینہ کے پورے نظام کا عالمانہ جائزہ لیا گیا ہے: گورنروں اور قاضیوں کا تقرر، بیت المال و زکوٰۃ کا عادلانہ نظام، غیر مسلم شہریوں کے ساتھ معاہدوں کی پاسداری، اور امہات المؤمنین کے ساتھ آپ ﷺ کی گھریلو زندگی اور حکمتوں کی مفصل وضاحت کی گئی ہے۔",
                        "يغطي السنوات الست الأخيرة من الحديبية حتى الوفاة، ثم يدرس بالتفصيل النظام الإداري والقضائي والمالي في عهد النبوة، وعهود غير المسلمين، وحكمة تعدد أمهات المؤمنين.",
                        "खंड 2 में हुदैबिया से लेकर वफ़ात तक के अंतिम छह वर्ष, मदीना राज्य की प्रशासनिक व न्यायिक प्रणाली तथा नबी ﷺ के पारिवारिक जीवन का गहन अध्ययन है।"
                    ),
                    keyReferences = listOf(
                        "Seerat-un-Nabi Vol. 2 (Statecraft & Judiciary)",
                        "Sahih al-Bukhari & Abu Dawud (Governance Chapters)"
                    ),
                    relatedEras = listOf(
                        SeerahEra.MADINAH_PERIOD,
                        SeerahEra.BATTLES_EXPEDITIONS,
                        SeerahEra.TREATIES_EVENTS
                    )
                ),
                SeerahBookChapter(
                    number = 3,
                    title = localized4(
                        "Volume 3: Proofs & Evidences of Prophethood (Dala'il an-Nubuwwah)",
                        "جلد سوم: دلائلِ نبوت اور معجزاتِ نبوی ﷺ کی علمی تحقیق",
                        "المجلد الثالث: دلائل النبوة والمعجزات المحققة",
                        "खंड 3: नुबुव्वत के प्रमाण और मोजिज़ात का वैज्ञानिक व हदीस अध्ययन"
                    ),
                    volumeOrRef = localized4(
                        "Vol. 3 (by Allama Syed Sulaiman Nadvi) • Quran as the Eternal Miracle & Authenticated Prophetic Signs",
                        "جلد 3 (سید سلیمان ندویؒ) • قرآن بطور ابدی معجزہ اور صحیح احادیث سے ثابت معجزات",
                        "المجلد ٣ • الإعجاز القرآني ودلائل النبوة الثابتة بالصحيح",
                        "खंड 3 • क़ुरआन का चमत्कार और प्रामाणिक दलाइल-उन-नुबुव्वत"
                    ),
                    content = localized4(
                        "A groundbreaking scholarly treatise examining the reality of miracles in light of the Quran and authentic Hadith. Syed Sulaiman Nadvi explains why the Noble Quran—its unmatched linguistic perfection, spiritual transformation of humanity, and preservation—stands as the supreme permanent proof of Prophethood, while carefully distinguishing firmly authenticated physical signs (such as Isra & Mi'raj, splitting of the moon, and blessings of water and food witnessed by hundreds of Companions) from unverified popular folklore.",
                        "علامہ سید سلیمان ندویؒ کی یہ جلد معجزات اور دلائلِ نبوت پر بے مثال علمی تحقیق ہے۔ اس میں واضح کیا گیا ہے کہ قرآنِ مجید کا علمی، فکری، لسانی اور انقلابی اعجاز سب سے بڑا اور ابدی معجزہ ہے۔ اس کے ساتھ صحیح احادیث و متواتر روایات سے ثابت شدہ معجزات (جیسے اسراء و معراج، شقِ قمر، اور سیکڑوں صحابہ کے سامنے پانی و طعام میں برکت) کو غیر مستند قصوں سے الگ کر کے محققانہ انداز میں بیان کیا گیا ہے۔",
                        "دراسة علمية رصينة لحقيقة المعجزة، تبرز إعجاز القرآن الخالد وتميز بين دلائل النبوة الثابتة بالأسانيد الصحيحة وبين الروايات الواهية.",
                        "इसमें क़ुरआन के शाश्वत चमत्कार और सहीह हदीसों से सिद्ध मोजिज़ात को लोककथाओं से अलग करके तर्कपूर्ण ढंग से प्रस्तुत किया गया है।"
                    ),
                    keyReferences = listOf(
                        "Quran 17:88 & 54:1",
                        "Sahih al-Bukhari 3571–3639 (Signs of Prophethood)"
                    ),
                    relatedEras = listOf(SeerahEra.BEGINNING_OF_REVELATION, SeerahEra.IMPORTANT_MAKKAH_EVENTS)
                ),
                SeerahBookChapter(
                    number = 4,
                    title = localized4(
                        "Volumes 4 & 5: Prophetic Creed, Worship, Spirituality & Daily Devotion",
                        "جلد چہارم و پنجم: عقائدِ اسلام، عبادات اور روحانی تربیت کا نبوی منہج",
                        "المجلدان الرابع والخامس: العقائد والعبادات والتربية الروحية",
                        "खंड 4 और 5: इस्लामी आस्था, इबादत और आध्यात्मिक प्रशिक्षण"
                    ),
                    volumeOrRef = localized4(
                        "Vols. 4 & 5 (Syed Sulaiman Nadvi) • Tawhid, Salah, Zakat, Sawm, Hajj & Dhikr in the Prophet's ﷺ Practice",
                        "جلد 4 اور 5 • توحید، رسالت، آخرت، نماز، روزہ، زکوٰۃ، حج اور نبوی ذکر و دعا کا تفصیلی بیان",
                        "المجلدان ٤–٥ • أصول الإيمان وهدي النبي ﷺ في الصلاة والزكاة والصيام والحج والذكر",
                        "खंड 4–5 • तौहीद, नमाज़, ज़कात, रोज़ा, हज और नबवी दुआएँ"
                    ),
                    content = localized4(
                        "Volume 4 systematically presents how the Prophet ﷺ taught Tawhid (pure monotheism), human accountability, Prophethood, and the Hereafter—freeing hearts from superstition and fear of creation. Volume 5 examines the inner spirit and outward form of Prophetic worship: his serenity in Salah and Tahajjud, his compassion in Zakat and charity, his devotion in Ramadan and I'tikaf, his humility in Hajj, and the authentic daily Adhkar that linked every mundane act to remembrance of Allah.",
                        "جلد چہارم میں رسول اللہ ﷺ کی تعلیماتِ عقائد—توحیدِ خالص، رسالت، ملائکہ، کتب اور آخرت—کو بیان کیا گیا ہے جنہوں نے انسان کو اوہام پرستی اور مخلوق کی غلامی سے آزاد کیا۔ جلد پنجم میں عبادات کی روح اور نبوی طریقۂ عبادت کی مکمل تفصیل ہے: نماز اور تہجد کا خشوع، زکوٰۃ و صدقات میں ہمدردی، رمضان و اعتکاف کی کیفیات، حج کی عاجزی اور روزمرہ کے مسنون اذکار و دعائیں۔",
                        "يفصل المجلد الرابع أصول العقيدة النبوية، بينما يستعرض المجلد الخامس روح العبادات وهديه ﷺ العملي في الصلاة والزكاة والصيام والحج والأذكار.",
                        "खंड 4 में तौहीद और आस्था के सिद्धांत, जबकि खंड 5 में नमाज़, रोज़ा, ज़कात, हज और दैनिक ज़िक्र के नबवी तरीक़े का गहन वर्णन है।"
                    ),
                    keyReferences = listOf(
                        "Seerat-un-Nabi Vols. 4 & 5",
                        "Sahih al-Bukhari & Sahih Muslim (Books of Iman & Worship)"
                    ),
                    relatedEras = listOf(SeerahEra.CHARACTER_PERSONAL_LIFE, SeerahEra.MADINAH_PERIOD)
                ),
                SeerahBookChapter(
                    number = 5,
                    title = localized4(
                        "Volumes 6 & 7: Noble Character (Akhlaq), Social Reform & Rights of Humanity",
                        "جلد ششم و ہفتم: اخلاقِ نبوی ﷺ، معاشرتی اصلاح اور حقوقِ انسانی",
                        "المجلدان السادس والسابع: الأخلاق النبوية والمعاملات وحقوق الإنسان",
                        "खंड 6 और 7: नबी ﷺ का चरित्र, सामाजिक सुधार और मानवाधिकार"
                    ),
                    volumeOrRef = localized4(
                        "Vols. 6 & 7 (Syed Sulaiman Nadvi) • Truthfulness, Mercy, Family Rights, Economic Ethics & Peace",
                        "جلد 6 اور 7 • صدق، امانت، رحمت، عفو و درگزر، خواتین و کمزوروں کے حقوق اور عادلانہ معاشرت",
                        "المجلدان ٦–٧ • مكارم الأخلاق، حقوق المرأة والضعفاء، والعدل الاجتماعي",
                        "खंड 6–7 • सत्यता, दया, क्षमा, महिलाओं व कमज़ोरों के अधिकार"
                    ),
                    content = localized4(
                        "Volumes 6 and 7 are an encyclopedia of Prophetic character and social ethics. Drawing on hundreds of authenticated narrations, Syed Sulaiman Nadvi explores every moral virtue modeled by the Prophet ﷺ—truthfulness, courage, modesty, forgiveness of enemies, generosity to the poor, tenderness toward wives and children, dignity of laborers and orphans, fair commercial transactions, environmental stewardship, and peaceful coexistence with neighbors of all faiths.",
                        "جلد ششم اور ہفتم اخلاقِ نبوی ﷺ اور اسلامی معاشرت کا عظیم الشان ذخیرہ ہیں۔ سیکڑوں صحیح احادیث کی روشنی میں مصنف نے آپ ﷺ کی سچائی، شجاعت، حیا، دشمنوں سے عفو و درگزر، فقراء و یتامیٰ سے شفقت، ازواج و اولاد سے حسنِ سلوک، مزدوروں کی عزت، تجارتی دیانت، ماحولیاتی تحفظ اور تمام مذاہب کے پڑوسیوں کے ساتھ رواداری کے روشن نمونے پیش کیے ہیں۔",
                        "موسوعة شاملة لمكارم الأخلاق النبوية والآداب الاجتماعية، تتناول الصدق والعفو والرحمة وحقوق الأسرة والعمال واليتامى والتعامل العادل مع الجيران وغير المسلمين.",
                        "खंड 6 और 7 में सैकड़ों सहीह हदीसों के आधार पर नबी ﷺ के नैतिक गुण, परिवार व पड़ोसियों के अधिकार, व्यापारिक ईमानदारी और सामाजिक न्याय का विस्तृत चित्रण है।"
                    ),
                    keyReferences = listOf(
                        "Quran 68:4 & 33:21",
                        "Sahih al-Bukhari Book of Adab (Book 78)",
                        "Seerat-un-Nabi Vols. 6 & 7"
                    ),
                    relatedEras = listOf(SeerahEra.CHARACTER_PERSONAL_LIFE)
                )
            ),
            externalLinks = listOf(
                SeerahBookExternalLink(
                    label = localized4(
                        "Browse Seerat-un-Nabi (Urdu Volumes) on Rekhta E-Books",
                        "سیرت النبی ﷺ (اردو جلدیں) ریختہ ای بکس پر دیکھیں",
                        "تصفح مجلدات سيرة النبي بالأردية على مكتبة ريختا",
                        "रेख़्ता ई-बुक्स पर सीरत-उन-नबी (उर्दू खंड) देखें"
                    ),
                    platform = "Rekhta Library",
                    url = "https://www.rekhta.org/ebooks/?q=Seerat-un-Nabi+Shibli+Nomani",
                    linkType = SeerahLinkType.DIGITAL_LIBRARY_RECORD
                ),
                SeerahBookExternalLink(
                    label = localized4(
                        "Browse All 7 Volumes (Urdu & English) on Internet Archive",
                        "تمام 7 جلدیں (اردو اور انگریزی) انٹرنیٹ آرکائیو پر دیکھیں",
                        "تصفح المجلدات السبعة على أرشيف الإنترنت",
                        "इंटरनेट आर्काइव पर सभी 7 खंड देखें"
                    ),
                    platform = "Internet Archive",
                    url = "https://archive.org/search?query=Seerat+un+Nabi+Shibli+Nomani",
                    linkType = SeerahLinkType.DIGITAL_LIBRARY_RECORD
                )
            ),
            languagesAvailable = localized4(
                "Urdu (Original 7 Vols.), English & Hindi Editions",
                "اردو (اصل 7 جلدیں)، انگریزی اور ہندی تراجم",
                "الأردية (الأصل في ٧ مجلدات) والإنجليزية والهندية",
                "उर्दू (मूल 7 खंड), अंग्रेज़ी व हिंदी अनुवाद"
            ),
            publisherOrLibrary = localized4(
                "Darul Musannefin Shibli Academy, Azamgarh",
                "دارالمصنفین شبلی اکیڈمی، اعظم گڑھ",
                "دار المصنفين شبلي أكاديمي، أعظم كره",
                "दारुल मुसन्निफ़ीन शिबली अकादमी, आज़मगढ़"
            )
        ),

        // BOOK 3: Ash-Shama'il al-Muhammadiyyah — Imam al-Tirmidhi
        SeerahReferenceBook(
            id = "book_shamail_tirmidhi",
            orderIndex = 3,
            title = localized4(
                "Ash-Shama'il al-Muhammadiyyah (Shama'il at-Tirmidhi)",
                "شمائلِ ترمذی (الشمائل المحمدیہ — حلیہ و اخلاقِ نبوی ﷺ)",
                "الشمائل المحمدية للإمام الترمذي",
                "अश-शमाइल अल-मुहम्मदिया (शमाइल-ए-तिर्मिज़ी)"
            ),
            originalTitle = "الشمائل المحمدية والخصائل المصطفوية",
            author = localized4(
                "Imam Abu Isa Muhammad ibn Isa al-Tirmidhi (209–279 AH)",
                "امام ابو عیسیٰ محمد بن عیسیٰ ترمذی رحمہ اللہ (209–279ھ)",
                "الإمام الحافظ أبو عيسى محمد بن عيسى الترمذي (ت ٢٧٩ هـ)",
                "इमाम अबू ईसा मुहम्मद बिन ईसा अल-तिर्मिज़ी (209–279 हि.)"
            ),
            eraAndYear = localized4(
                "3rd Century AH (~890 CE) • Primary Classical Hadith Collection on Prophetic Character",
                "تیسری صدی ہجری • نبی کریم ﷺ کے حلیہ مبارک، عادات اور شب و روز پر بنیادی کتابِ حدیث",
                "القرن الثالث الهجري • أصح وأشهر كتاب حديثي في صفات النبي ﷺ",
                "तीसरी सदी हिजरी • नबी ﷺ के स्वरूप और दैनिक जीवन का मूल हदीस संग्रह"
            ),
            volumesInfo = localized4(
                "56 Topical Chapters • ~400 Chains of Narration (Complete on Sunnah.com)",
                "56 جامع ابواب • تقریباً 400 مستند روایات (سنہ ڈاٹ کام پر مکمل دستیاب)",
                "٥٦ باباً • نحو ٤٠٠ حديث مسند في وصفه وأخلاقه ﷺ",
                "56 विषयगत अध्याय • लगभग 400 प्रामाणिक हदीसें (Sunnah.com पर संपूर्ण)"
            ),
            tier = SourceCredibilityTier.TIER_1_QURAN_HADITH,
            summary = localized4(
                "The most cherished classical Hadith compilation dedicated exclusively to the intimate portrait of Prophet Muhammad ﷺ—his physical features, smile, walk, clothing, eating habits, manner of speaking, worship at night, humility with children and servants, final illness, and spiritual legacy, narrated directly by eyewitness Companions such as Ali, Anas, Aishah, Jabir, and Hind ibn Abi Halah (RA).",
                "رسول اللہ ﷺ کے ظاہری حلیہ مبارک، مسکراہٹ، چال ڈھال، لباس، کھانے پینے، گفتگو، رات کی عبادت، بچوں و خادموں سے شفقت، مرضِ وفات اور روزمرہ معمولات پر سب سے مستند اور مقبول کتابِ حدیث۔ تمام روایات عینی شاہد صحابہ کرام (حضرت علی، انس، عائشہ، جابر اور ہند بن ابی ہالہ رضی اللہ عنہم) سے باسند نقل کی گئی ہیں۔",
                "أشهر وأوثق مصنف حديثي مخصص لوصف النبي ﷺ خَلقاً وخُلقاً: صورته ولباسه وطعامه وكلامه ومزاحه وعبادته وتواضعه، مروياً بالأسانيد عن كبار الصحابة.",
                "पैगंबर मुहम्मद ﷺ के रूप-रंग, मुस्कान, पहनावे, भोजन, बोलचाल, रात की इबादत, विनम्रता और दैनिक आदतों पर प्रत्यक्षदर्शी सहाबा से वर्णित सबसे प्रामाणिक हदीस संग्रह।"
            ),
            methodologyAndAuthenticity = localized4(
                "Compiled by Imam al-Tirmidhi, author of Jami' at-Tirmidhi (one of the Six Canonical Hadith Books). Every chapter cites complete Isnad chains going back to the Companions. Scholars such as Shaykh al-Mubarakpuri, Shaykh Zakariyya Kandhlawi (Khasa'il-e-Nabawi), and Mulla Ali al-Qari wrote celebrated commentaries authenticating its narrations.",
                "صحاحِ ستہ کے مصنف امام ترمذی رحمہ اللہ کی تالیف ہے جس میں ہر روایت مکمل سند کے ساتھ صحابہ کرام تک پہنچتی ہے۔ ملا علی قاری، مولانا محمد زکریا کاندھلویؒ (خصائلِ نبوی) اور دیگر کبار محدثین نے اس کی مستند شروحات لکھی ہیں۔",
                "ألفه صاحب السنن الإمام الترمذي بالأسانيد المتصلة، وتلقته الأمة بالقبول وشرحه كبار العلماء كالملا علي القاري والبيجوري والمناوي.",
                "सिहाह-ए-सित्ता के संकलनकर्ता इमाम तिर्मिज़ी द्वारा संकलित, जिसमें हर हदीस पूरी सनद के साथ दर्ज है और प्रमुख मुहद्दिसीन ने इसकी व्याख्याएँ लिखी हैं।"
            ),
            coveredEras = listOf(SeerahEra.CHARACTER_PERSONAL_LIFE, SeerahEra.MADINAH_PERIOD),
            chapters = listOf(
                SeerahBookChapter(
                    number = 1,
                    title = localized4(
                        "The Noble Physical Appearance & Seal of Prophethood",
                        "حلیہ مبارک اور مہرِ نبوت کا عینی شاہدین کی زبانی بیان",
                        "خلق رسول الله ﷺ وخاتم النبوة كما وصفه الصحابة",
                        "नबी ﷺ का पावन स्वरूप और मोहर-ए-नुबुव्वत"
                    ),
                    volumeOrRef = localized4(
                        "Shama'il Chapters 1–3 • Narrations of Anas, Ali, al-Bara' & Jabir ibn Samurah (RA)",
                        "شمائلِ ترمذی ابواب 1 تا 3 • حضرت انس، علی، براء بن عازب اور جابر بن سمرہؓ کی روایات",
                        "الأبواب ١–٣ • وصف أنس وعلي والبراء وجابر بن سمرة رضي الله عنهم",
                        "शमाइल अध्याय 1–3 • हज़रत अनस, अली और जाबिर के प्रत्यक्ष वर्णन"
                    ),
                    content = localized4(
                        "Eyewitness Companions describe the Prophet ﷺ with vivid precision: medium-tall stature, broad shoulders, luminous complexion, deep dark eyes with long lashes, neat black hair reaching his earlobes or shoulders, a full beard with fewer than twenty white strands at his passing, and the Seal of Prophethood between his shoulder blades. Jabir ibn Samurah (RA) looked at the full moon on a clear night and then at the Prophet ﷺ in a red-striped cloak and declared: 'He was more radiant and handsome to me than the full moon.' Ali (RA) summarized: 'Whoever saw him suddenly stood in awe, and whoever kept his company loved him deeply.'",
                        "عینی شاہد صحابہ کرام آپ ﷺ کا حلیہ مبارک نہایت دقت سے بیان کرتے ہیں: میانہ قد، کشادہ سینہ، چمکتا ہوا نورانی چہرہ، بڑی سرمگیں آنکھیں، گھنی داڑھی جس میں وصال کے وقت بیس سے بھی کم سفید بال تھے، اور دونوں شانوں کے درمیان مہرِ نبوت۔ حضرت جابر بن سمرہؓ فرماتے ہیں کہ چودھویں کی رات میں نے چاند کو دیکھا اور پھر رسول اللہ ﷺ کے چہرہ انور کو دیکھا تو آپ ﷺ مجھے چاند سے بھی زیادہ حسین لگے۔ حضرت علیؓ فرماتے ہیں: جو آپ کو اچانک دیکھتا مرعوب ہو جاتا اور جو آپ کی صحبت میں رہتا وہ آپ سے بے پناہ محبت کرنے لگتا۔",
                        "يصف الصحابة صورته ﷺ بدقة: ربعة ليس بالطويل البائن ولا بالقصير، أزهر اللون، واسع العينين، وبين كتفيه خاتم النبوة. قال جابر بن سمرة: نظرت إليه وإلى القمر فإذا هو أحسن عندي من القمر. وقال علي: من رآه بديهة هابه، ومن خالطه معرفة أحبه.",
                        "प्रत्यक्षदर्शी सहाबा बताते हैं कि नबी ﷺ का कद मध्यम, चेहरा चाँद से अधिक प्रकाशमान और दोनों कंधों के बीच मोहर-ए-नुबुव्वत थी। हज़रत अली फ़रमाते हैं कि जो उन्हें अचानक देखता प्रभावित हो जाता और जो उनके साथ रहता उनसे गहरा प्रेम करने लगता।"
                    ),
                    keyReferences = listOf(
                        "Shama'il al-Muhammadiyyah 1–23",
                        "Sahih al-Bukhari 3547–3556"
                    ),
                    relatedEras = listOf(SeerahEra.CHARACTER_PERSONAL_LIFE)
                ),
                SeerahBookChapter(
                    number = 2,
                    title = localized4(
                        "Simplicity in Clothing, Food, Living & Hospitality",
                        "لباس، خوراک، سادہ طرزِ زندگی اور مہمان نوازی",
                        "تواضع النبي ﷺ في لباسه وطعامه ومعيشته",
                        "पहनावे, भोजन और जीवनशैली में सादगी व अतिथि-सत्कार"
                    ),
                    volumeOrRef = localized4(
                        "Shama'il Chapters 8–32 • Clothing, Sandals, Eating Etiquette, Simplicity of Home",
                        "شمائلِ ترمذی ابواب 8 تا 32 • سادہ لباس، کھانے کے آداب، گھر کی سادگی اور فقرِ اختیاری",
                        "الأبواب ٨–٣٢ • لباسه، نعله، آدابه في الطعام والشراب، عيشه ﷺ",
                        "शमाइल अध्याय 8–32 • कपड़े, भोजन के आदाब और सादा जीवन"
                    ),
                    content = localized4(
                        "Documents the Prophet's ﷺ extraordinary humility despite leading all of Arabia. He wore clean, modest cotton or Yemeni garments, mended his own sandals, sat humbly on the floor to eat without reclining proudly, never criticized any food (eating what he liked and politely leaving what he did not), shared meals with the poor and servants, and passed weeks at a time with only dates and water in his household while giving away entire valleys of wealth in charity.",
                        "ان ابواب میں بیان ہے کہ پورے جزیرۂ عرب کے حکمران ہونے کے باوجود آپ ﷺ کی زندگی کس قدر سادہ تھی۔ صاف ستھرا سادہ لباس زیب تن فرماتے، اپنے جوتے خود مرمت فرما لیتے، زمین پر تواضع کے ساتھ بیٹھ کر کھانا تناول فرماتے، کبھی کسی کھانے میں عیب نہ نکالتے، غلاموں اور غریبوں کے ساتھ بیٹھ کر کھاتے، اور کئی کئی ہفتے گھر میں صرف کھجور اور پانی پر گزر بسر فرماتے جبکہ لوگوں میں بے حساب صدقہ تقسیم کر دیتے۔",
                        "يوثق زهده ﷺ وتواضعه مع قيادته للأمة: يلبس البسيط النظيف، يخصف نعله، لا يأكل متكئاً، ما عاب طعاماً قط، ويؤثر الفقراء والضيوف على نفسه وأهله.",
                        "इसमें दर्शाया गया है कि पूरे अरब के नेता होते हुए भी नबी ﷺ अत्यंत सादा जीवन जीते थे, अपने जूते स्वयं सिल लेते, कभी भोजन की बुराई न करते और गरीबों व मेहमानों के साथ मिल-बैठकर खाते थे।"
                    ),
                    keyReferences = listOf(
                        "Shama'il al-Muhammadiyyah 56–215",
                        "Sahih al-Bukhari 5409 & 6459"
                    ),
                    relatedEras = listOf(SeerahEra.CHARACTER_PERSONAL_LIFE)
                ),
                SeerahBookChapter(
                    number = 3,
                    title = localized4(
                        "Manner of Speech, Gentle Smile, Truthful Humor & Humility",
                        "اندازِ گفتگو، تبسم، سچی خوش طبعی اور بے مثال تواضع",
                        "كلامه وتبسمه ومزاحه بالحق وتواضعه ﷺ",
                        "बातचीत का ढंग, मुस्कान, सच्चा हास्य और विनम्रता"
                    ),
                    volumeOrRef = localized4(
                        "Shama'il Chapters 34–48 • Speech Clarity, Smiling, Truthful Wit, Humility & Modesty",
                        "شمائلِ ترمذی ابواب 34 تا 48 • ٹھہر ٹھہر کر گفتگو، مسکراہٹ، خوش طبعی، حیا اور عاجزی",
                        "الأبواب ٣٤–٤٨ • صفة كلامه وضحكه ومزاحه وتواضعه وحيائه ﷺ",
                        "शमाइल अध्याय 34–48 • स्पष्ट वाणी, मुस्कान, विनम्रता और शालीनता"
                    ),
                    content = localized4(
                        "Aishah (RA) narrates that the Prophet ﷺ never spoke hurriedly; his words were clear and measured so every listener could remember them. Abdullah ibn al-Harith (RA) remarked: 'I never saw anyone who smiled more often than the Messenger of Allah ﷺ.' Even when he shared lighthearted warmth with Companions, children, or elderly women, he spoke nothing but the truth. Anas (RA), who served him for ten years, testified that the Prophet ﷺ never once scolded him or said 'Uff', never struck a wife or servant, and was more modest than a veiled maiden.",
                        "سیدہ عائشہؓ فرماتی ہیں کہ رسول اللہ ﷺ جلدی جلدی گفتگو نہیں فرماتے تھے بلکہ ایک ایک لفظ اس قدر واضح اور ٹھہر کر ادا فرماتے کہ سننے والا یاد کر لے۔ حضرت عبداللہ بن حارثؓ فرماتے ہیں کہ میں نے رسول اللہ ﷺ سے زیادہ مسکرانے والا کوئی نہیں دیکھا۔ صحابہ، بچوں اور بزرگوں سے خوش طبعی میں بھی کبھی سچ کے سوا کوئی بات نہ فرماتے۔ دس سال خدمت کرنے والے حضرت انسؓ کی گواہی ہے کہ آپ ﷺ نے کبھی انہیں جھڑکا تک نہیں، کبھی کسی خادم یا بیوی پر ہاتھ نہیں اٹھایا، اور آپ کی حیا پردہ نشین کنواری دوشیزہ سے بھی زیادہ تھی۔",
                        "تروي عائشة رضي الله عنها أن كلامه ﷺ كان فصلاً يفهمه كل من سمعه، وقال عبد الله بن الحارث: ما رأيت أحداً أكثر تبسماً منه ﷺ، وكان يمازح أصحابه ولا يقول إلا حقاً، وخدمه أنس عشر سنين فلم يقل له أف قط.",
                        "हज़रत आयशा बताती हैं कि नबी ﷺ स्पष्ट और ठहरकर बोलते थे। वे सबसे अधिक मुस्कुराते थे, मज़ाक में भी केवल सत्य कहते और दस वर्ष सेवा करने वाले हज़रत अनस को कभी डाँटा तक नहीं।"
                    ),
                    keyReferences = listOf(
                        "Shama'il al-Muhammadiyyah 223–354",
                        "Sahih al-Bukhari 6038 & 6102"
                    ),
                    relatedEras = listOf(SeerahEra.CHARACTER_PERSONAL_LIFE)
                ),
                SeerahBookChapter(
                    number = 4,
                    title = localized4(
                        "Night Worship, Weeping in Devotion, Final Days & Spiritual Legacy",
                        "تہجد و عبادت، خشیتِ الٰہی، مرضِ وفات اور نبوی ترکہ",
                        "عبادته وبكاؤه ووفاته وميراثه ﷺ",
                        "रात की इबादत, ईश्वर-भय, अंतिम दिन और आध्यात्मिक विरासत"
                    ),
                    volumeOrRef = localized4(
                        "Shama'il Chapters 40–56 • Tahajjud, Quran Recitation, Tears of Compassion, Passing & Mirath",
                        "شمائلِ ترمذی ابواب 40 تا 56 • شب بیداری، تلاوت، رقتِ قلب، وصالِ مبارک اور ترکہ نبوی ﷺ",
                        "الأبواب ٤٠–٥٦ • صلاته بالليل، قراءته، بكاؤه، وفاته، وما تركه ﷺ من الميراث",
                        "शमाइल अध्याय 40–56 • तहज्जुद, क़ुरआन पाठ, वफ़ात और विरासत"
                    ),
                    content = localized4(
                        "Records how the Prophet ﷺ stood in night prayer (Tahajjud) until his blessed feet swelled—explaining to Aishah (RA): 'Should I not be a grateful servant?'—how he wept softly out of reverence for Allah and compassion for his Ummah, and how he left behind no gold dinars, silver dirhams, or palaces when he departed this world, bequeathing instead the Quran, the Sunnah, and living mercy for all generations.",
                        "ان ابواب میں بیان ہے کہ رسول اللہ ﷺ رات کو تہجد میں اس قدر طویل قیام فرماتے کہ قدم مبارک متورم ہو جاتے، اور جب سیدہ عائشہؓ سبب پوچھتیں تو فرماتے: 'کیا میں اللہ کا شکر گزار بندہ نہ بنوں؟' آپ اللہ کے خوف اور امت کی شفقت میں خاموشی سے روتے تھے۔ اور جب دنیا سے پردہ فرمایا تو ترکے میں کوئی سونا، چاندی یا محل نہیں چھوڑا، بلکہ امت کے لیے قرآن، سنت اور ابدی ہدایت کا ورثہ چھوڑا۔",
                        "يوثق قيامه الليل حتى تتفطر قدماه شكراً لله، وبكاءه رحمة وخشية، ووفاته ﷺ دون أن يترك ديناراً ولا درهماً بل ترك كتاب الله وسنته ميراثاً للأمة.",
                        "इसमें तहज्जुद की नमाज़ में उनके पाँव सूज जाने, अल्लाह के प्रति कृतज्ञता और इस संसार से विदा होते समय सोना-चाँदी के बजाय क़ुरआन व सुन्नत की विरासत छोड़ने का प्रामाणिक वर्णन है।"
                    ),
                    keyReferences = listOf(
                        "Shama'il al-Muhammadiyyah 259–415",
                        "Sahih al-Bukhari 4837 (Grateful Servant)"
                    ),
                    relatedEras = listOf(SeerahEra.CHARACTER_PERSONAL_LIFE, SeerahEra.TREATIES_EVENTS)
                )
            ),
            externalLinks = listOf(
                SeerahBookExternalLink(
                    label = localized4(
                        "Read Complete Ash-Shama'il al-Muhammadiyyah on Sunnah.com (Arabic & English)",
                        "مکمل شمائلِ ترمذی سنہ ڈاٹ کام پر پڑھیں (عربی اور انگریزی)",
                        "قراءة الشمائل المحمدية كاملة على موقع Sunnah.com",
                        "Sunnah.com पर संपूर्ण शमाइल-ए-तिर्मिज़ी पढ़ें"
                    ),
                    platform = "Sunnah.com",
                    url = "https://sunnah.com/shamail",
                    linkType = SeerahLinkType.FULL_TEXT_ONLINE
                ),
                SeerahBookExternalLink(
                    label = localized4(
                        "Browse Khasa'il-e-Nabawi (Urdu Commentary) on Internet Archive",
                        "خصائلِ نبوی (شمائلِ ترمذی کی اردو تشریح) انٹرنیٹ آرکائیو پر دیکھیں",
                        "تصفح شرح الشمائل بالأردية على أرشيف الإنترنت",
                        "इंटरनेट आर्काइव पर शमाइल-ए-तिर्मिज़ी (उर्दू व्याख्या) देखें"
                    ),
                    platform = "Internet Archive",
                    url = "https://archive.org/search?query=Shamail+Tirmidhi+Urdu+Khasail+e+Nabawi",
                    linkType = SeerahLinkType.DIGITAL_LIBRARY_RECORD
                )
            ),
            languagesAvailable = localized4(
                "Arabic (Original), English, Urdu (Khasa'il-e-Nabawi) & Hindi",
                "عربی (اصل)، اردو (خصائلِ نبوی)، انگریزی اور ہندی",
                "العربية (الأصل) والإنجليزية والأردية والهندية",
                "अरबी (मूल), अंग्रेज़ी, उर्दू और हिंदी"
            ),
            publisherOrLibrary = localized4(
                "Sunnah.com Hadith Archive & Classical Hadith Publishers",
                "سنہ ڈاٹ کام اور مستند کتبِ حدیث ناشرین",
                "موسوعة Sunnah.com ودور نشر الحديث المعتمدة",
                "Sunnah.com हदीस आर्काइव"
            )
        )
    )
}
