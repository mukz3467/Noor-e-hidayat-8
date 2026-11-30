package com.example.ui.screens

import com.example.data.model.AppLanguage

/**
 * Multilingual UI strings for the sensor-free, Google Maps-connected Qibla Finder
 * supporting English, Urdu (RTL), Arabic (RTL), and Hindi.
 */
internal object QiblaStrings {

    fun loc(lang: AppLanguage, en: String, ur: String, ar: String, hi: String): String = when (lang) {
        AppLanguage.URDU -> ur
        AppLanguage.ARABIC -> ar
        AppLanguage.HINDI -> hi
        AppLanguage.ENGLISH -> en
    }

    fun headerTitle(lang: AppLanguage) = loc(
        lang,
        en = "Qibla Finder",
        ur = "قبلہ تلاش کریں",
        ar = "تحديد القبلة",
        hi = "क़िबला खोजें"
    )

    fun refreshLocation(lang: AppLanguage) = loc(
        lang,
        en = "Refresh Location",
        ur = "مقام تازہ کریں",
        ar = "تحديث الموقع",
        hi = "लोकेशन रीफ़्रेश करें"
    )

    fun locatingStatus(lang: AppLanguage) = loc(
        lang,
        en = "Getting your current GPS location...",
        ur = "آپ کا موجودہ GPS مقام حاصل کیا جا رہا ہے...",
        ar = "جارٍ تحديد موقعك الحالي عبر GPS...",
        hi = "आपकी वर्तमान GPS लोकेशन प्राप्त की जा रही है..."
    )

    fun preciseLocationBadge(lang: AppLanguage) = loc(
        lang,
        en = "Precise GPS Location",
        ur = "درست GPS مقام",
        ar = "موقع GPS دقيق",
        hi = "सटीक GPS लोकेशन"
    )

    fun approximateLocationBadge(lang: AppLanguage) = loc(
        lang,
        en = "Approximate Location",
        ur = "اندازاً مقام",
        ar = "موقع تقريبي",
        hi = "अनुमानित लोकेशन"
    )

    fun locationUsedLabel(lang: AppLanguage) = loc(
        lang,
        en = "Location Used for Calculation",
        ur = "حساب کے لیے استعمال ہونے والا مقام",
        ar = "الموقع المستخدم للحساب",
        hi = "गणना के लिए उपयोग किया गया स्थान"
    )

    fun accuracyFormat(lang: AppLanguage, meters: Int) = loc(
        lang,
        en = "GPS Accuracy: ±$meters m",
        ur = "GPS درستگی: ±$meters میٹر",
        ar = "دقة GPS: ±$meters م",
        hi = "GPS सटीकता: ±$meters मी."
    )

    fun poorAccuracyWarning(lang: AppLanguage, meters: Int) = loc(
        lang,
        en = "GPS accuracy is currently poor (±$meters m). For a more reliable reading, step outdoors or near a window and refresh your location.",
        ur = "اس وقت GPS کی درستگی کم ہے (±$meters میٹر)۔ بہتر نتیجے کے لیے کھلی جگہ یا کھڑکی کے قریب جا کر مقام تازہ کریں۔",
        ar = "دقة GPS منخفضة حالياً (±$meters م). للحصول على نتيجة أدق، انتقل إلى مكان مفتوح ثم حدّث الموقع.",
        hi = "इस समय GPS सटीकता कम है (±$meters मी.)। बेहतर परिणाम के लिए खुले स्थान पर जाएँ और लोकेशन रीफ़्रेश करें।"
    )

    fun approximatePermissionNotice(lang: AppLanguage) = loc(
        lang,
        en = "Approximate location is enabled. You can grant Precise Location in settings for tighter coordinates.",
        ur = "اندازاً مقام (Approximate Location) فعال ہے۔ مزید درستگی کے لیے درست GPS اجازت دیں۔",
        ar = "الموقع التقريبي مُفعّل. يمكنك تفعيل الموقع الدقيق لمزيد من الدقة.",
        hi = "अनुमानित लोकेशन सक्षम है। अधिक सटीकता के लिए सटीक लोकेशन की अनुमति दें।"
    )

    fun offlineNotice(lang: AppLanguage) = loc(
        lang,
        en = "No internet connection. Qibla direction is still calculated locally using GPS, but opening Google Maps requires internet.",
        ur = "انٹرنیٹ دستیاب نہیں ہے۔ قبلہ کی سمت GPS کے ذریعے آف لائن معلوم کی جا رہی ہے، لیکن گوگل میپس کھولنے کے لیے انٹرنیٹ درکار ہے۔",
        ar = "لا يوجد اتصال بالإنترنت. يتم حساب اتجاه القبلة محلياً عبر GPS، ولكن فتح خرائط جوجل يتطلب اتصالاً بالإنترنت.",
        hi = "इंटरनेट उपलब्ध नहीं है। क़िबला की दिशा GPS द्वारा ऑफ़लाइन निकाली जा रही है, लेकिन Google Maps खोलने के लिए इंटरनेट आवश्यक है।"
    )

    fun qiblaDirectionLabel(lang: AppLanguage) = loc(
        lang,
        en = "Qibla Direction (True North)",
        ur = "قبلہ کی سمت (حقیقی شمال کے مطابق)",
        ar = "اتجاه القبلة (بالنسبة للشمال الحقيقي)",
        hi = "क़िबला दिशा (ट्रू नॉर्थ से)"
    )

    fun distanceToKaaba(lang: AppLanguage, kmFormatted: String) = loc(
        lang,
        en = "$kmFormatted km to the Holy Kaaba",
        ur = "خانہ کعبہ سے فاصلہ: $kmFormatted کلومیٹر",
        ar = "المسافة إلى الكعبة المشرفة: $kmFormatted كم",
        hi = "पवित्र काबा की दूरी: $kmFormatted किमी"
    )

    fun atKaabaNotice(lang: AppLanguage) = loc(
        lang,
        en = "You are at or right beside the Holy Kaaba.",
        ur = "آپ اس وقت خانہ کعبہ کے عین قریب موجود ہیں۔",
        ar = "أنت الآن عند الكعبة المشرفة مباشرةً.",
        hi = "आप इस समय पवित्र काबा के ठीक पास हैं।"
    )

    fun calculationExplanation(lang: AppLanguage) = loc(
        lang,
        en = "This direction is calculated from your current location toward the Kaaba.",
        ur = "یہ سمت آپ کے موجودہ مقام سے خانہ کعبہ کی طرف حساب کر کے نکالی گئی ہے۔",
        ar = "تم حساب هذا الاتجاه من موقعك الحالي نحو الكعبة المشرفة.",
        hi = "यह दिशा आपकी वर्तमान लोकेशन से काबा की ओर गणना करके निकाली गई है।"
    )

    fun staticDisplayBadge(lang: AppLanguage) = loc(
        lang,
        en = "Static True-North Display • Not a Live Compass",
        ur = "جامد حقیقی شمال نقشہ • لائیو کمپاس نہیں",
        ar = "عرض ثابت للشمال الحقيقي • ليس بوصلة حية",
        hi = "स्थिर ट्रू-नॉर्थ आरेख • लाइव कंपास नहीं"
    )

    fun staticNorthGuidance(lang: AppLanguage) = loc(
        lang,
        en = "This arrow is referenced to true north (N) and does not automatically account for your phone's physical rotation. Face true north first, then turn clockwise to the shown degree angle.",
        ur = "یہ تیر حقیقی شمال (N) کے مطابق ہے اور فون گھمانے سے خودکار حرکت نہیں کرتا۔ پہلے حقیقی شمال کی پہچان کریں، پھر دکھائے گئے زاویے کے مطابق قبلہ رخ ہوں۔",
        ar = "يشير هذا السهم بالنسبة للشمال الحقيقي (N) ولا يدور تلقائياً مع حركة الهاتف. حدّد الشمال الحقيقي أولاً ثم اتجه نحو الدرجة الموضحة.",
        hi = "यह तीर वास्तविक उत्तर (N) के संदर्भ में है और फ़ोन घुमाने पर अपने आप नहीं घूमता। पहले वास्तविक उत्तर पहचानें, फिर दिखाए गए कोण की ओर मुड़ें।"
    )

    fun viewKaabaOnGoogleMaps(lang: AppLanguage) = loc(
        lang,
        en = "View Kaaba on Google Maps",
        ur = "خانہ کعبہ گوگل میپس پر دیکھیں",
        ar = "عرض الكعبة على خرائط جوجل",
        hi = "Google Maps पर काबा देखें"
    )

    fun openRoadRouteButton(lang: AppLanguage) = loc(
        lang,
        en = "Road / Walking Route to Kaaba (Google Maps)",
        ur = "خانہ کعبہ کا سڑک / پیدل راستہ (گوگل میپس)",
        ar = "مسار الطريق / المشي إلى الكعبة (خرائط جوجل)",
        hi = "काबा तक सड़क / पैदल मार्ग (Google Maps)"
    )

    fun roadRouteDisclaimer(lang: AppLanguage) = loc(
        lang,
        en = "Travel route only — road or walking directions are NOT the actual Qibla direction. Always use the calculated great-circle bearing above for prayer.",
        ur = "صرف سفر کا راستہ — سڑک یا پیدل راستہ اصل قبلہ کی سمت نہیں ہوتا۔ نماز کے لیے ہمیشہ اوپر دیا گیا حسابی زاویہ استعمال کریں۔",
        ar = "للسفر فقط — مسارات الطرق أو المشي ليست اتجاه القبلة الفعلي. استخدم دائماً زاوية القبلة المحسوبة أعلاه للصلاة.",
        hi = "केवल यात्रा मार्ग — सड़क या पैदल रास्ता वास्तविक क़िबला दिशा नहीं है। नमाज़ के लिए हमेशा ऊपर दिया गया गणना कोण उपयोग करें।"
    )

    fun permissionTitle(lang: AppLanguage) = loc(
        lang,
        en = "Location Permission Required",
        ur = "مقام کی اجازت درکار ہے",
        ar = "إذن الموقع مطلوب",
        hi = "लोकेशन की अनुमति आवश्यक है"
    )

    fun permissionBody(lang: AppLanguage, denied: Boolean) = if (denied) {
        loc(
            lang,
            en = "Location permission was denied. Qibla direction cannot be calculated without your real location. Please allow location access to continue.",
            ur = "مقام کی اجازت مسترد کر دی گئی ہے۔ آپ کے حقیقی مقام کے بغیر قبلہ کی سمت معلوم نہیں کی جا سکتی۔ براہ کرم مقام کی اجازت دیں۔",
            ar = "تم رفض إذن الموقع. لا يمكن حساب اتجاه القبلة بدون موقعك الفعلي. يرجى السماح بالوصول إلى الموقع.",
            hi = "लोकेशन की अनुमति अस्वीकार कर दी गई है। आपकी वास्तविक लोकेशन के बिना क़िबला दिशा नहीं निकाली जा सकती। कृपया अनुमति दें।"
        )
    } else {
        loc(
            lang,
            en = "Allow location access so we can calculate the exact Qibla bearing from your current GPS coordinates.",
            ur = "اپنے موجودہ GPS مقام سے قبلہ کی درست سمت معلوم کرنے کے لیے مقام کی اجازت دیں۔",
            ar = "اسمح بالوصول إلى الموقع لحساب اتجاه القبلة بدقة من إحداثيات GPS الحالية.",
            hi = "अपने वर्तमान GPS निर्देशांकों से सटीक क़िबला कोण निकालने के लिए लोकेशन की अनुमति दें।"
        )
    }

    fun allowLocationButton(lang: AppLanguage) = loc(
        lang,
        en = "Allow Location",
        ur = "اجازت دیں",
        ar = "السماح بالموقع",
        hi = "अनुमति दें"
    )

    fun gpsOffTitle(lang: AppLanguage) = loc(
        lang,
        en = "GPS / Location Service Is Off",
        ur = "GPS / لوکیشن سروس بند ہے",
        ar = "خدمة GPS / الموقع متوقفة",
        hi = "GPS / लोकेशन सेवा बंद है"
    )

    fun gpsOffBody(lang: AppLanguage) = loc(
        lang,
        en = "Please turn on device Location (GPS) to obtain your current coordinates and calculate the Qibla direction.",
        ur = "اپنے موجودہ مقام سے قبلہ کی سمت معلوم کرنے کے لیے موبائل کی لوکیشن (GPS) آن کریں۔",
        ar = "يرجى تشغيل خدمة الموقع (GPS) على جهازك للحصول على إحداثياتك وحساب اتجاه القبلة.",
        hi = "अपनी वर्तमान लोकेशन प्राप्त करने और क़िबला दिशा निकालने के लिए डिवाइस का GPS चालू करें।"
    )

    fun turnOnGpsButton(lang: AppLanguage) = loc(
        lang,
        en = "Turn On GPS",
        ur = "GPS آن کریں",
        ar = "تشغيل GPS",
        hi = "GPS चालू करें"
    )

    fun errorTimeoutTitle(lang: AppLanguage) = loc(
        lang,
        en = "Location Request Timed Out",
        ur = "مقام حاصل کرنے کا وقت ختم ہو گیا",
        ar = "انتهت مهلة تحديد الموقع",
        hi = "लोकेशन अनुरोध का समय समाप्त हो गया"
    )

    fun errorTimeoutBody(lang: AppLanguage) = loc(
        lang,
        en = "Unable to receive a GPS fix in time. Move closer to a window or step outdoors, then tap Refresh Location.",
        ur = "مقررہ وقت میں GPS سگنل حاصل نہیں ہو سکا۔ کھڑکی کے قریب یا کھلی جگہ جا کر دوبارہ کوشش کریں۔",
        ar = "تعذر الحصول على إشارة GPS في الوقت المحدد. اقترب من نافذة أو اخرج لمكان مفتوح ثم أعد المحاولة.",
        hi = "समय पर GPS सिग्नल नहीं मिल सका। खिड़की के पास या खुले स्थान पर जाकर पुनः प्रयास करें।"
    )

    fun errorUnavailableTitle(lang: AppLanguage) = loc(
        lang,
        en = "Current Location Unavailable",
        ur = "موجودہ مقام دستیاب نہیں",
        ar = "الموقع الحالي غير متاح",
        hi = "वर्तमान लोकेशन उपलब्ध नहीं है"
    )

    fun errorUnavailableBody(lang: AppLanguage) = loc(
        lang,
        en = "No valid GPS coordinates could be obtained. Ensure location services are active and tap Refresh Location.",
        ur = "درست GPS مقام حاصل نہیں ہو سکا۔ براہ کرم لوکیشن سروس چیک کریں اور دوبارہ کوشش کریں۔",
        ar = "تعذر الحصول على إحداثيات صالحة. تأكد من تفعيل الموقع ثم أعد المحاولة.",
        hi = "मान्य GPS निर्देशांक प्राप्त नहीं हो सके। लोकेशन सेवा जांचें और पुनः प्रयास करें।"
    )

    fun tryAgainButton(lang: AppLanguage) = loc(
        lang,
        en = "Try Again",
        ur = "دوبارہ کوشش کریں",
        ar = "إعادة المحاولة",
        hi = "पुनः प्रयास करें"
    )

    fun noBrowserOrMapsToast(lang: AppLanguage) = loc(
        lang,
        en = "No Maps app or web browser is installed to open Google Maps.",
        ur = "گوگل میپس کھولنے کے لیے کوئی میپس ایپ یا براؤزر دستیاب نہیں ہے۔",
        ar = "لا يوجد تطبيق خرائط أو متصفح لفتح خرائط جوجل.",
        hi = "Google Maps खोलने के लिए कोई मैप्स ऐप या ब्राउज़र उपलब्ध नहीं है।"
    )

    fun diagramContentDescription(lang: AppLanguage, bearingFormatted: String, sector: String) = loc(
        lang,
        en = "Static true-north direction diagram showing Qibla at $bearingFormatted $sector clockwise from North",
        ur = "جامد حقیقی شمال نقشہ جس میں قبلہ شمال سے $bearingFormatted $sector کی سمت دکھایا گیا ہے",
        ar = "مخطط اتجاه ثابت بالنسبة للشمال الحقيقي يُظهر القبلة عند $bearingFormatted $sector",
        hi = "स्थिर ट्रू-नॉर्थ आरेख जो उत्तर से $bearingFormatted $sector पर क़िबला दिखाता है"
    )
}
