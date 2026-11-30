package com.example.data.hajj

import android.content.Context
import com.example.data.model.AppLanguage
import com.example.data.repository.QuranData
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * Offline loader and validator for the 8-Stage Hajj & Umrah Guidance Academy:
 * - Stages 1–4, 7–8 structured lessons across 4 languages (EN, UR, AR, HI)
 * - Stage 5 comparative 4-Madhhab Fiqh database (9-point scholarly breakdown)
 * - Stage 6 authentic Dua Academy (23 occasions across 5 authenticity classifications)
 * - Verified International & Classical Reference Library
 * - Separated Time-Sensitive Official Saudi Government Guides (haj.gov.sa / nusuk.sa)
 * Resolves Quranic Arabic text verbatim from bundled QuranData without modification.
 */
object HajjAcademyDataLoader {

    private const val ASSET_REFERENCES_OFFICIAL = "hajj/hajj_references_and_official.json"
    private const val ASSET_STAGE1 = "hajj/hajj_stage1_foundations.json"
    private const val ASSET_STAGE2 = "hajj/hajj_stage2_ihram.json"
    private const val ASSET_STAGE3 = "hajj/hajj_stage3_umrah.json"
    private const val ASSET_STAGE4 = "hajj/hajj_stage4_hajj.json"
    private const val ASSET_STAGE5_FIQH = "hajj/hajj_stage5_madhhab_fiqh.json"
    private const val ASSET_STAGE6_DUAS = "hajj/hajj_stage6_duas.json"
    private const val ASSET_STAGE7_8 = "hajj/hajj_stage7_8_special_fidyah.json"

    @Volatile private var cachedStages: List<HajjAcademyStageMeta>? = null
    @Volatile private var cachedFiqhIssues: List<HajjComparativeFiqhIssue>? = null
    @Volatile private var cachedDuas: List<HajjAcademyDuaEntry>? = null
    @Volatile private var cachedReferenceBooks: List<HajjReferenceBook>? = null
    @Volatile private var cachedOfficialNotices: List<OfficialGovernmentNotice>? = null
    private val quranCitationCache = ConcurrentHashMap<String, HajjResolvedQuranCitation>()

    fun clearCacheForTest() {
        cachedStages = null
        cachedFiqhIssues = null
        cachedDuas = null
        cachedReferenceBooks = null
        cachedOfficialNotices = null
        quranCitationCache.clear()
    }

    fun loadAllStages(context: Context?): List<HajjAcademyStageMeta> {
        cachedStages?.let { return it }
        synchronized(this) {
            cachedStages?.let { return it }
            val result = mutableListOf<HajjAcademyStageMeta>()
            parseStageFile(context, ASSET_STAGE1)?.let { result.add(it) }
            parseStageFile(context, ASSET_STAGE2)?.let { result.add(it) }
            parseStageFile(context, ASSET_STAGE3)?.let { result.add(it) }
            parseStageFile(context, ASSET_STAGE4)?.let { result.add(it) }

            // Stage 5 & Stage 6 metadata shells (their deep content lives in loadComparativeFiqhIssues / loadAcademyDuas)
            result.add(
                HajjAcademyStageMeta(
                    stageNumber = 5,
                    id = "stage_5_madhhab_fiqh",
                    title = LocalizedText(
                        en = "Stage 5: Four-Madhhab Comparative Fiqh Academy",
                        ur = "مرحلہ 5: چاروں مسالک کا تقابلی فقہی مطالعہ",
                        ar = "المرحلة ٥: الفقه المقارن بين المذاهب الأربعة",
                        hi = "चरण 5: चारों मज़हबों का तुलनात्मक फ़िक़्ह"
                    ),
                    subtitle = LocalizedText(
                        en = "Hanafi, Maliki, Shafi'i & Hanbali positions, evidence, causes of disagreement & practical impact",
                        ur = "حنفی، مالکی، شافعی اور حنبلی مؤقف، دلائل، اسبابِ اختلاف اور عملی اثرات",
                        ar = "مقارنة دقيقة بالأدلة وأسباب الخلاف والآثار العملية للحاج والمعتمر",
                        hi = "हनफ़ी, मालिकी, शाफ़ेई व हंबली मत, प्रमाण, मतभेद के कारण और व्यावहारिक प्रभाव"
                    ),
                    lessons = emptyList()
                )
            )
            result.add(
                HajjAcademyStageMeta(
                    stageNumber = 6,
                    id = "stage_6_dua_academy",
                    title = LocalizedText(
                        en = "Stage 6: Complete Hajj & Umrah Dua Academy",
                        ur = "مرحلہ 6: حج و عمرہ کی مستند دعاؤں کی اکیڈمی",
                        ar = "المرحلة ٦: أكاديمية الأدعية والأذكار المأثورة",
                        hi = "चरण 6: संपूर्ण हज व उमराह दुआ अकादमी"
                    ),
                    subtitle = LocalizedText(
                        en = "23 pilgrimage occasions clearly distinguishing Quranic, authentic Prophetic, general dhikr & unestablished attributions",
                        ur = "23 مواقع کی دعائیں — قرآنی، مسنون، عام اذکار اور غیر ثابت روایات کی واضح تمیز کے ساتھ",
                        ar = "٢٣ موضعاً مع التمييز العلمي بين الأدعية القرآنية والنبوية الصحيحة والأذكار العامة",
                        hi = "23 अवसरों की दुआएँ — क़ुरआनी, प्रामाणिक नबवी, सामान्य ज़िक्र व अप्रमाणित बातों के स्पष्ट अंतर सहित"
                    ),
                    lessons = emptyList()
                )
            )

            parseMultiStageFile(context, ASSET_STAGE7_8).forEach { result.add(it) }
            result.sortBy { it.stageNumber }
            cachedStages = result
            return result
        }
    }

    fun getAllLessons(context: Context?): List<HajjAcademyLesson> =
        loadAllStages(context).flatMap { it.lessons }

    fun getLessonById(context: Context?, lessonId: String): HajjAcademyLesson? =
        getAllLessons(context).firstOrNull { it.id == lessonId }

    fun getStageByNumber(context: Context?, stageNumber: Int): HajjAcademyStageMeta? =
        loadAllStages(context).firstOrNull { it.stageNumber == stageNumber }

    fun loadComparativeFiqhIssues(context: Context?): List<HajjComparativeFiqhIssue> {
        cachedFiqhIssues?.let { return it }
        synchronized(this) {
            cachedFiqhIssues?.let { return it }
            val raw = readAssetTextOrNull(context, ASSET_STAGE5_FIQH) ?: return emptyList()
            val arr = JSONObject(raw).optJSONArray("issues") ?: JSONArray()
            val out = ArrayList<HajjComparativeFiqhIssue>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                out.add(
                    HajjComparativeFiqhIssue(
                        id = o.getString("id"),
                        category = parseLocalized(o.optJSONObject("category")),
                        issue = parseLocalized(o.optJSONObject("issue")),
                        hanafi = parseLocalized(o.optJSONObject("hanafi")),
                        maliki = parseLocalized(o.optJSONObject("maliki")),
                        shafii = parseLocalized(o.optJSONObject("shafii")),
                        hanbali = parseLocalized(o.optJSONObject("hanbali")),
                        evidenceSummary = parseLocalized(o.optJSONObject("evidenceSummary")),
                        causeOfDisagreement = parseLocalized(o.optJSONObject("causeOfDisagreement")),
                        reference = o.optString("reference", ""),
                        practicalConsequence = parseLocalized(o.optJSONObject("practicalConsequence")),
                        consultScholarNote = parseLocalized(o.optJSONObject("consultScholarNote"))
                    )
                )
            }
            cachedFiqhIssues = out
            return out
        }
    }

    fun loadAcademyDuas(context: Context?): List<HajjAcademyDuaEntry> {
        cachedDuas?.let { return it }
        synchronized(this) {
            cachedDuas?.let { return it }
            val raw = readAssetTextOrNull(context, ASSET_STAGE6_DUAS) ?: return emptyList()
            val arr = JSONObject(raw).optJSONArray("duas") ?: JSONArray()
            val out = ArrayList<HajjAcademyDuaEntry>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                out.add(
                    HajjAcademyDuaEntry(
                        id = o.getString("id"),
                        orderIndex = o.optInt("orderIndex", i + 1),
                        category = HajjDuaCategory.fromId(o.optString("category")),
                        occasion = parseLocalized(o.optJSONObject("occasion")),
                        arabic = o.optString("arabic", ""),
                        transliteration = o.optString("transliteration", ""),
                        translationEn = o.optString("translationEn", ""),
                        translationUr = o.optString("translationUr", ""),
                        arabicExplanation = o.optString("arabicExplanation", ""),
                        translationHi = o.optString("translationHi", ""),
                        source = o.optString("source", ""),
                        grading = o.optString("grading", ""),
                        sourceUrl = o.optString("sourceUrl", ""),
                        linkedDuaDataId = o.optString("linkedDuaDataId").ifBlank { null },
                        scholarlyClarityNote = parseLocalized(o.optJSONObject("scholarlyClarityNote"))
                    )
                )
            }
            out.sortBy { it.orderIndex }
            cachedDuas = out
            return out
        }
    }

    fun loadReferenceBooks(context: Context?): List<HajjReferenceBook> {
        cachedReferenceBooks?.let { return it }
        loadReferencesAndOfficialInternal(context)
        return cachedReferenceBooks ?: emptyList()
    }

    fun loadOfficialNotices(context: Context?): List<OfficialGovernmentNotice> {
        cachedOfficialNotices?.let { return it }
        loadReferencesAndOfficialInternal(context)
        return cachedOfficialNotices ?: emptyList()
    }

    private fun loadReferencesAndOfficialInternal(context: Context?) {
        synchronized(this) {
            if (cachedReferenceBooks != null && cachedOfficialNotices != null) return
            val raw = readAssetTextOrNull(context, ASSET_REFERENCES_OFFICIAL) ?: return
            val root = JSONObject(raw)

            val booksArr = root.optJSONArray("referenceBooks") ?: JSONArray()
            val books = ArrayList<HajjReferenceBook>(booksArr.length())
            for (i in 0 until booksArr.length()) {
                val o = booksArr.getJSONObject(i)
                books.add(
                    HajjReferenceBook(
                        id = o.getString("id"),
                        category = o.optString("category", ""),
                        title = o.optString("title", ""),
                        author = o.optString("author", ""),
                        publisherOrInstitution = o.optString("publisherOrInstitution", ""),
                        editionAndAccessNote = parseLocalized(o.optJSONObject("editionAndAccessNote")),
                        scholarlyRole = parseLocalized(o.optJSONObject("scholarlyRole")),
                        url = o.optString("url", "")
                    )
                )
            }
            cachedReferenceBooks = books

            val officialArr = root.optJSONArray("officialGovernmentNotices") ?: JSONArray()
            val notices = ArrayList<OfficialGovernmentNotice>(officialArr.length())
            for (i in 0 until officialArr.length()) {
                val o = officialArr.getJSONObject(i)
                notices.add(
                    OfficialGovernmentNotice(
                        id = o.getString("id"),
                        authority = parseLocalized(o.optJSONObject("authority")),
                        title = parseLocalized(o.optJSONObject("title")),
                        summary = parseLocalized(o.optJSONObject("summary")),
                        sourceUrl = o.optString("sourceUrl", ""),
                        lastVerifiedDate = o.optString("lastVerifiedDate", ""),
                        applicableSeason = o.optString("applicableSeason", ""),
                        scopeOrEligibilityNote = parseLocalized(o.optJSONObject("scopeOrEligibilityNote")),
                        confirmationNotice = parseLocalized(o.optJSONObject("confirmationNotice"))
                    )
                )
            }
            cachedOfficialNotices = notices
        }
    }

    /**
     * Resolves verbatim Quranic Arabic text and bundled translations directly from assets/quran/surah_*.json.
     */
    fun resolveQuranCitations(
        context: Context?,
        specs: List<HajjQuranRefSpec>
    ): List<HajjResolvedQuranCitation> {
        if (specs.isEmpty()) return emptyList()
        return specs.map { spec ->
            val cacheKey = "${spec.surahNumber}:${spec.startAyah}-${spec.endAyah}"
            quranCitationCache[cacheKey]?.copy(relevanceNote = spec.relevanceNote)?.also { return@map it }

            val ayahs = QuranData.getAyahsForSurah(context, spec.surahNumber)
                .filter { it.ayahNumber in spec.startAyah..spec.endAyah }
            val arabicText = ayahs.joinToString(" ") { "(${it.ayahNumber}) ${it.textArabic}" }.trim()
            val enText = ayahs.joinToString(" ") { ayah ->
                val tr = ayah.translations.firstOrNull { it.language == AppLanguage.ENGLISH }?.translationText.orEmpty()
                if (tr.isNotBlank()) "(${ayah.ayahNumber}) $tr" else ""
            }.trim()
            val urText = ayahs.joinToString(" ") { ayah ->
                val tr = ayah.translations.firstOrNull { it.language == AppLanguage.URDU }?.translationText.orEmpty()
                if (tr.isNotBlank()) "(${ayah.ayahNumber}) $tr" else ""
            }.trim()
            val hiText = ayahs.joinToString(" ") { ayah ->
                val tr = ayah.translations.firstOrNull { it.language == AppLanguage.HINDI }?.translationText.orEmpty()
                if (tr.isNotBlank()) "(${ayah.ayahNumber}) $tr" else ""
            }.trim()

            val surahLabel = QuranData.surahs.firstOrNull { it.number == spec.surahNumber }?.nameEnglish
                ?: "Surah ${spec.surahNumber}"
            val rangeSuffix = if (spec.endAyah > spec.startAyah) "${spec.startAyah}-${spec.endAyah}" else "${spec.startAyah}"
            val resolved = HajjResolvedQuranCitation(
                surahNumber = spec.surahNumber,
                startAyah = spec.startAyah,
                endAyah = spec.endAyah,
                referenceLabel = "Surah $surahLabel (${spec.surahNumber}:$rangeSuffix)",
                arabicText = arabicText,
                translationEn = enText,
                translationUr = urText,
                translationHi = hiText,
                relevanceNote = spec.relevanceNote
            )
            if (arabicText.isNotBlank()) {
                quranCitationCache[cacheKey] = resolved
            }
            resolved
        }
    }

    fun searchAcademy(
        context: Context?,
        query: String,
        language: AppLanguage
    ): List<HajjAcademySearchResult> {
        val needle = query.trim().lowercase()
        if (needle.isEmpty()) return emptyList()
        val hits = mutableListOf<HajjAcademySearchResult>()

        getAllLessons(context).forEach { lesson ->
            val title = lesson.title.get(language)
            val body = "${lesson.summary.get(language)} ${lesson.detailedExplanation.get(language)} ${lesson.practicalGuidance.get(language)} ${lesson.commonMistakes.get(language)}"
            val allLangTitles = "${lesson.title.en} ${lesson.title.ur} ${lesson.title.ar} ${lesson.title.hi}"
            if (title.lowercase().contains(needle) || body.lowercase().contains(needle) || allLangTitles.lowercase().contains(needle)) {
                hits.add(
                    HajjAcademySearchResult(
                        kind = "LESSON",
                        id = lesson.id,
                        stageNumber = lesson.stageNumber,
                        title = title,
                        snippet = lesson.summary.get(language)
                    )
                )
            }
        }

        loadComparativeFiqhIssues(context).forEach { issue ->
            val title = issue.issue.get(language)
            val combined = "$title ${issue.hanafi.get(language)} ${issue.maliki.get(language)} ${issue.shafii.get(language)} ${issue.hanbali.get(language)} ${issue.issue.en}"
            if (combined.lowercase().contains(needle)) {
                hits.add(
                    HajjAcademySearchResult(
                        kind = "FIQH",
                        id = issue.id,
                        stageNumber = 5,
                        title = title,
                        snippet = issue.practicalConsequence.get(language)
                    )
                )
            }
        }

        loadAcademyDuas(context).forEach { dua ->
            val title = dua.occasion.get(language)
            val combined = "$title ${dua.arabic} ${dua.transliteration} ${dua.meaningFor(language)} ${dua.occasion.en}"
            if (combined.lowercase().contains(needle)) {
                hits.add(
                    HajjAcademySearchResult(
                        kind = "DUA",
                        id = dua.id,
                        stageNumber = 6,
                        title = title,
                        snippet = dua.meaningFor(language)
                    )
                )
            }
        }
        return hits
    }

    fun validateAcademyCatalog(context: Context?): HajjAcademyQualityReport {
        val errors = mutableListOf<String>()
        val stages = loadAllStages(context)
        val lessons = stages.flatMap { it.lessons }
        val fiqhIssues = loadComparativeFiqhIssues(context)
        val duas = loadAcademyDuas(context)
        val books = loadReferenceBooks(context)
        val notices = loadOfficialNotices(context)

        if (stages.size != 8) errors.add("Expected 8 stages, found ${stages.size}")
        if (books.size < 10) errors.add("Expected at least 10 reference books, found ${books.size}")
        if (notices.size < 6) errors.add("Expected at least 6 official government notices, found ${notices.size}")
        if (fiqhIssues.size < 20) errors.add("Expected at least 20 4-madhhab comparative Fiqh issues, found ${fiqhIssues.size}")
        if (duas.size < 20) errors.add("Expected at least 20 Dua Academy occasions, found ${duas.size}")

        val seenLessonIds = mutableSetOf<String>()
        lessons.forEach { l ->
            if (!seenLessonIds.add(l.id)) errors.add("Duplicate lesson id ${l.id}")
            if (l.title.en.isBlank() || l.title.ur.isBlank() || l.title.ar.isBlank() || l.title.hi.isBlank()) {
                errors.add("${l.id}: incomplete 4-language title")
            }
            if (l.detailedExplanation.en.isBlank() || l.detailedExplanation.ur.isBlank() ||
                l.detailedExplanation.ar.isBlank() || l.detailedExplanation.hi.isBlank()
            ) {
                errors.add("${l.id}: incomplete 4-language detailed explanation")
            }
            if (!containsArabicOrUrdu(l.detailedExplanation.ur)) errors.add("${l.id}: Urdu missing Urdu script")
            if (!containsArabicOrUrdu(l.detailedExplanation.ar)) errors.add("${l.id}: Arabic missing Arabic script")
            if (!containsDevanagari(l.detailedExplanation.hi)) errors.add("${l.id}: Hindi missing Devanagari script")
            if (l.bookReferences.isEmpty()) errors.add("${l.id}: missing book references")
        }

        fiqhIssues.forEach { f ->
            if (f.hanafi.en.isBlank() || f.maliki.en.isBlank() || f.shafii.en.isBlank() || f.hanbali.en.isBlank()) {
                errors.add("Fiqh ${f.id}: missing school ruling")
            }
            if (f.reference.isBlank()) errors.add("Fiqh ${f.id}: missing reference")
            if (!containsArabicOrUrdu(f.issue.ur) || !containsDevanagari(f.issue.hi)) {
                errors.add("Fiqh ${f.id}: missing Urdu or Devanagari script")
            }
        }

        duas.forEach { d ->
            if (d.occasion.en.isBlank() || d.translationEn.isBlank() || d.translationUr.isBlank() ||
                d.arabicExplanation.isBlank() || d.translationHi.isBlank()
            ) {
                errors.add("Dua ${d.id}: incomplete 4-language fields")
            }
            if (d.source.isBlank()) errors.add("Dua ${d.id}: missing source")
        }

        notices.forEach { n ->
            if (!n.sourceUrl.startsWith("https://")) errors.add("Official notice ${n.id}: invalid URL")
            if (n.lastVerifiedDate.isBlank() || n.applicableSeason.isBlank()) {
                errors.add("Official notice ${n.id}: missing verification date or season")
            }
        }

        return HajjAcademyQualityReport(
            isValid = errors.isEmpty(),
            totalLessons = lessons.size,
            totalFiqhIssues = fiqhIssues.size,
            totalDuas = duas.size,
            totalReferenceBooks = books.size,
            totalOfficialNotices = notices.size,
            errors = errors
        )
    }

    private fun parseStageFile(context: Context?, assetPath: String): HajjAcademyStageMeta? {
        val raw = readAssetTextOrNull(context, assetPath) ?: return null
        return parseStageObject(JSONObject(raw))
    }

    private fun parseMultiStageFile(context: Context?, assetPath: String): List<HajjAcademyStageMeta> {
        val raw = readAssetTextOrNull(context, assetPath) ?: return emptyList()
        val arr = JSONObject(raw).optJSONArray("stages") ?: JSONArray()
        val out = ArrayList<HajjAcademyStageMeta>(arr.length())
        for (i in 0 until arr.length()) {
            out.add(parseStageObject(arr.getJSONObject(i)))
        }
        return out
    }

    private fun parseStageObject(root: JSONObject): HajjAcademyStageMeta {
        val stageNum = root.getInt("stageNumber")
        val lessonsArr = root.optJSONArray("lessons") ?: JSONArray()
        val lessons = ArrayList<HajjAcademyLesson>(lessonsArr.length())
        for (i in 0 until lessonsArr.length()) {
            lessons.add(parseLesson(lessonsArr.getJSONObject(i), stageNum))
        }
        return HajjAcademyStageMeta(
            stageNumber = stageNum,
            id = root.optString("id", "stage_$stageNum"),
            title = parseLocalized(root.optJSONObject("title")),
            subtitle = parseLocalized(root.optJSONObject("subtitle")),
            lessons = lessons
        )
    }

    private fun parseLesson(o: JSONObject, defaultStage: Int): HajjAcademyLesson =
        HajjAcademyLesson(
            id = o.getString("id"),
            stageNumber = o.optInt("stageNumber", defaultStage),
            moduleId = o.optString("moduleId", "mod_1"),
            moduleTitle = parseLocalized(o.optJSONObject("moduleTitle")),
            lessonNumber = o.optInt("lessonNumber", 1),
            title = parseLocalized(o.optJSONObject("title")),
            summary = parseLocalized(o.optJSONObject("summary")),
            detailedExplanation = parseLocalized(o.optJSONObject("detailedExplanation")),
            practicalGuidance = parseLocalized(o.optJSONObject("practicalGuidance")),
            commonMistakes = parseLocalized(o.optJSONObject("commonMistakes")),
            specialCircumstances = parseLocalized(o.optJSONObject("specialCircumstances")),
            quranRefs = parseQuranRefs(o.optJSONArray("quranRefs")),
            hadithRefs = parseHadithRefs(o.optJSONArray("hadithRefs")),
            madhhabNotes = parseMadhhabNotes(o.optJSONArray("madhhabNotes")),
            bookReferences = jsonStrings(o.optJSONArray("bookReferences")),
            requiresScholarConsultation = o.optBoolean("requiresScholarConsultation", false)
        )

    private fun parseQuranRefs(arr: JSONArray?): List<HajjQuranRefSpec> {
        if (arr == null) return emptyList()
        val out = ArrayList<HajjQuranRefSpec>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out.add(
                HajjQuranRefSpec(
                    surahNumber = o.getInt("surahNumber"),
                    startAyah = o.getInt("startAyah"),
                    endAyah = o.optInt("endAyah", o.getInt("startAyah")),
                    relevanceNote = parseLocalized(o.optJSONObject("relevanceNote"))
                )
            )
        }
        return out
    }

    private fun parseHadithRefs(arr: JSONArray?): List<HajjHadithRef> {
        if (arr == null) return emptyList()
        val out = ArrayList<HajjHadithRef>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out.add(
                HajjHadithRef(
                    collection = o.optString("collection", ""),
                    number = o.optString("number", ""),
                    grade = o.optString("grade", ""),
                    arabicText = o.optString("arabicText", ""),
                    translation = parseLocalized(o.optJSONObject("translation")),
                    relevance = parseLocalized(o.optJSONObject("relevance")),
                    sourceUrl = o.optString("sourceUrl", "")
                )
            )
        }
        return out
    }

    private fun parseMadhhabNotes(arr: JSONArray?): List<HajjLessonMadhhabSummary> {
        if (arr == null) return emptyList()
        val out = ArrayList<HajjLessonMadhhabSummary>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out.add(
                HajjLessonMadhhabSummary(
                    topic = parseLocalized(o.optJSONObject("topic")),
                    hanafi = parseLocalized(o.optJSONObject("hanafi")),
                    maliki = parseLocalized(o.optJSONObject("maliki")),
                    shafii = parseLocalized(o.optJSONObject("shafii")),
                    hanbali = parseLocalized(o.optJSONObject("hanbali")),
                    evidenceAndCause = parseLocalized(o.optJSONObject("evidenceAndCause")),
                    reference = o.optString("reference", "")
                )
            )
        }
        return out
    }

    private fun parseLocalized(o: JSONObject?): LocalizedText {
        if (o == null) return LocalizedText("", "", "", "")
        return LocalizedText(
            en = o.optString("en", ""),
            ur = o.optString("ur", ""),
            ar = o.optString("ar", ""),
            hi = o.optString("hi", "")
        )
    }

    private fun jsonStrings(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val out = ArrayList<String>(arr.length())
        for (i in 0 until arr.length()) {
            arr.optString(i).takeIf { it.isNotBlank() }?.let { out.add(it) }
        }
        return out
    }

    private fun containsArabicOrUrdu(text: String): Boolean =
        text.any { it in '\u0600'..'\u06FF' || it in '\u0750'..'\u077F' }

    private fun containsDevanagari(text: String): Boolean =
        text.any { it in '\u0900'..'\u097F' }

    private fun readAssetTextOrNull(context: Context?, assetPath: String): String? {
        if (context != null) {
            try {
                context.assets.open(assetPath).bufferedReader(Charsets.UTF_8).use {
                    return it.readText()
                }
            } catch (_: Exception) {
                // Fall back to filesystem lookup in JVM/Robolectric tests
            }
        }
        val candidates = listOf(
            File("app/src/main/assets/$assetPath"),
            File("src/main/assets/$assetPath")
        )
        for (file in candidates) {
            if (file.exists()) return file.readText(Charsets.UTF_8)
        }
        return null
    }
}
