package com.example.data.sins

import android.content.Context
import android.util.LruCache
import com.example.data.model.AppLanguage
import com.example.data.repository.QuranData
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * Memory-conscious offline loader for the Islamic Sins Encyclopedia.
 * - Keeps only a lightweight summary index + verified Hadith catalog in memory.
 * - Loads full category files on demand inside a bounded LruCache (4GB RAM friendly).
 * - Resolves Quranic verses verbatim from bundled assets/quran/surah_*.json via QuranData.
 */
object SinsContentLoader {

    val categoryAssetFiles: Map<String, String> = linkedMapOf(
        SinCategory.MAJOR_SINS.id to "sins_cat_01_major.json",
        SinCategory.MINOR_SINS.id to "sins_cat_02_minor.json",
        SinCategory.TONGUE_SINS.id to "sins_cat_03_tongue.json",
        SinCategory.HEART_SINS.id to "sins_cat_04_heart.json",
        SinCategory.SENSES_BODY_SINS.id to "sins_cat_05_senses_body.json",
        SinCategory.SEXUAL_MORAL_SINS.id to "sins_cat_06_sexual_moral.json",
        SinCategory.FINANCIAL_BUSINESS_SINS.id to "sins_cat_07_financial.json",
        SinCategory.FAMILY_SOCIAL_RIGHTS.id to "sins_cat_08_family_social.json",
        SinCategory.WORSHIP_SINS.id to "sins_cat_09_worship.json",
        SinCategory.CREED_RELIGION_SINS.id to "sins_cat_10_creed.json",
        SinCategory.OPPRESSION_CRIMES.id to "sins_cat_11_oppression.json",
        SinCategory.OTHER_VERIFIED_SINS.id to "sins_cat_12_other.json"
    )

    @Volatile
    private var cachedSummaries: List<SinSummary>? = null

    @Volatile
    private var cachedCategoryIndexBySinId: Map<String, String>? = null

    @Volatile
    private var cachedHadithCatalog: Map<String, SinHadithCitation>? = null

    @Volatile
    private var cachedRepentanceTopics: List<RepentanceTopic>? = null

    // Bounded cache of parsed full category entries to keep RAM low on 4GB Android devices
    private val categoryEntriesCache = LruCache<String, List<SinEntry>>(4)
    private val quranCitationCache = ConcurrentHashMap<String, SinQuranCitation>()

    fun loadSummaries(context: Context?): List<SinSummary> {
        cachedSummaries?.let { return it }
        synchronized(this) {
            cachedSummaries?.let { return it }
            val summaries = mutableListOf<SinSummary>()
            val idToCategory = HashMap<String, String>(200)
            categoryAssetFiles.forEach { (catId, fileName) ->
                val entries = parseCategoryEntries(context, fileName)
                entries.forEach { entry ->
                    summaries.add(entry.toSummary())
                    idToCategory[entry.id] = catId
                }
            }
            cachedCategoryIndexBySinId = idToCategory
            cachedSummaries = summaries
            return summaries
        }
    }

    fun loadEntriesForCategory(context: Context?, categoryId: String): List<SinEntry> {
        categoryEntriesCache.get(categoryId)?.let { return it }
        val fileName = categoryAssetFiles[categoryId] ?: return emptyList()
        val parsed = parseCategoryEntries(context, fileName)
        categoryEntriesCache.put(categoryId, parsed)
        return parsed
    }

    fun loadEntryById(context: Context?, sinId: String): SinEntry? {
        if (cachedCategoryIndexBySinId == null) {
            loadSummaries(context)
        }
        val catId = cachedCategoryIndexBySinId?.get(sinId)
        if (catId != null) {
            loadEntriesForCategory(context, catId).firstOrNull { it.id == sinId }?.let { return it }
        }
        // Fallback scan if index wasn't hit
        for (cat in categoryAssetFiles.keys) {
            loadEntriesForCategory(context, cat).firstOrNull { it.id == sinId }?.let { return it }
        }
        return null
    }

    fun loadAllEntriesForValidation(context: Context?): List<SinEntry> {
        return categoryAssetFiles.values.flatMap { fileName ->
            parseCategoryEntries(context, fileName)
        }
    }

    fun loadHadithCatalog(context: Context?): Map<String, SinHadithCitation> {
        cachedHadithCatalog?.let { return it }
        synchronized(this) {
            cachedHadithCatalog?.let { return it }
            val root = JSONObject(readAssetText(context, "sins_hadith_catalog.json"))
            val arr = root.optJSONArray("hadiths") ?: JSONArray()
            val map = LinkedHashMap<String, SinHadithCitation>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val id = o.getString("id")
                map[id] = SinHadithCitation(
                    id = id,
                    collection = o.optString("collection", ""),
                    bookName = o.optString("bookName", ""),
                    hadithNumber = o.optString("hadithNumber", ""),
                    narrator = o.optString("narrator", ""),
                    authenticityGrade = o.optString("authenticityGrade", ""),
                    isDisputedOrWeak = o.optBoolean("isDisputedOrWeak", false),
                    arabicText = o.optString("arabicText", ""),
                    urduTranslation = o.optString("urduTranslation", ""),
                    englishTranslation = o.optString("englishTranslation", ""),
                    hindiTranslation = o.optString("hindiTranslation", ""),
                    sourceUrl = o.optString("sourceUrl", "")
                )
            }
            cachedHadithCatalog = map
            return map
        }
    }

    fun loadRepentanceTopics(context: Context?): List<RepentanceTopic> {
        cachedRepentanceTopics?.let { return it }
        synchronized(this) {
            cachedRepentanceTopics?.let { return it }
            val root = JSONObject(readAssetText(context, "sins_repentance_library.json"))
            val arr = root.optJSONArray("topics") ?: JSONArray()
            val list = ArrayList<RepentanceTopic>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    RepentanceTopic(
                        id = o.getString("id"),
                        order = o.optInt("order", i + 1),
                        title = parseLocalizedText(o.optJSONObject("title")),
                        summary = parseLocalizedText(o.optJSONObject("summary")),
                        detailedGuidance = parseLocalizedText(o.optJSONObject("detailedGuidance")),
                        actionSteps = parseLocalizedList(o.optJSONObject("actionSteps")),
                        quranRefSpecs = parseQuranSpecs(o.optJSONArray("quranReferences")),
                        hadithIds = jsonArrayToStrings(o.optJSONArray("hadithIds")),
                        sourceLinks = parseSourceLinks(o.optJSONArray("sourceLinks"))
                    )
                )
            }
            list.sortBy { it.order }
            cachedRepentanceTopics = list
            return list
        }
    }

    /**
     * Resolves original Quranic Arabic text and verified translations verbatim from bundled
     * assets/quran/surah_*.json via QuranData. Never alters Quranic Arabic text.
     */
    fun resolveQuranCitations(
        context: Context?,
        specs: List<SinQuranRefSpec>
    ): List<SinQuranCitation> {
        if (specs.isEmpty()) return emptyList()
        return specs.map { spec ->
            val key = "${spec.surahNumber}:${spec.startAyah}-${spec.endAyah}"
            quranCitationCache[key]?.let { cached ->
                return@map cached.copy(contextNote = spec.contextNote)
            }

            val surahMeta = QuranData.surahs.firstOrNull { it.number == spec.surahNumber }
            val ayahs = loadAyahsOfflineSafe(context, spec.surahNumber)
                .filter { it.ayahNumber in spec.startAyah..spec.endAyah }

            val arabicText = ayahs.joinToString(" ") { ayah ->
                "${ayah.textArabic} (${com.example.ui.theme.toArabicIndicDigits(ayah.ayahNumber)})"
            }.trim()

            val urText = ayahs.joinToString(" ") { ayah ->
                val tr = ayah.translations.firstOrNull { it.language == AppLanguage.URDU }?.translationText.orEmpty()
                if (tr.isNotBlank()) "(${ayah.ayahNumber}) $tr" else ""
            }.trim()

            val enText = ayahs.joinToString(" ") { ayah ->
                val tr = ayah.translations.firstOrNull { it.language == AppLanguage.ENGLISH }?.translationText.orEmpty()
                if (tr.isNotBlank()) "(${ayah.ayahNumber}) $tr" else ""
            }.trim()

            val hiText = ayahs.joinToString(" ") { ayah ->
                val tr = ayah.translations.firstOrNull { it.language == AppLanguage.HINDI }?.translationText.orEmpty()
                if (tr.isNotBlank()) "(${ayah.ayahNumber}) $tr" else ""
            }.trim()

            val rangeSuffix = if (spec.endAyah > spec.startAyah) "${spec.startAyah}-${spec.endAyah}" else "${spec.startAyah}"
            val citation = SinQuranCitation(
                surahNumber = spec.surahNumber,
                surahNameArabic = surahMeta?.nameArabic ?: "${spec.surahNumber}",
                surahNameUrdu = surahMeta?.nameUrdu ?: "${spec.surahNumber}",
                surahNameEnglish = surahMeta?.nameEnglish ?: "Surah ${spec.surahNumber}",
                surahNameHindi = surahMeta?.nameHindi ?: "${spec.surahNumber}",
                startAyah = spec.startAyah,
                endAyah = spec.endAyah,
                arabicText = arabicText,
                urduTranslation = urText,
                englishTranslation = enText,
                hindiTranslation = hiText,
                contextNote = spec.contextNote,
                sourceUrl = "https://quran.com/${spec.surahNumber}/$rangeSuffix"
            )
            if (arabicText.isNotBlank()) {
                quranCitationCache[key] = citation
            }
            citation
        }
    }

    private fun loadAyahsOfflineSafe(
        context: Context?,
        surahNumber: Int
    ): List<com.example.data.model.Ayah> {
        if (context != null) {
            val loaded = QuranData.getAyahsForSurah(context, surahNumber)
            if (loaded.isNotEmpty()) return loaded
        }
        // Pure JVM test disk fallback so unit tests validate real bundled surah_*.json files without Android Context
        val candidates = listOf(
            File("app/src/main/assets/quran/surah_$surahNumber.json"),
            File("src/main/assets/quran/surah_$surahNumber.json")
        )
        val file = candidates.firstOrNull { it.exists() } ?: return emptyList()
        val root = JSONObject(file.readText(Charsets.UTF_8))
        val dataArr = root.optJSONArray("data") ?: return emptyList()
        if (dataArr.length() == 0) return emptyList()

        val arabicAyahs = dataArr.getJSONObject(0).optJSONArray("ayahs") ?: return emptyList()
        val count = arabicAyahs.length()
        val result = ArrayList<com.example.data.model.Ayah>(count)
        for (i in 0 until count) {
            val arObj = arabicAyahs.getJSONObject(i)
            val ayahNum = arObj.optInt("numberInSurah", i + 1)
            val juzNum = arObj.optInt("juz", 1)
            val translations = mutableListOf<com.example.data.model.AyahTranslation>()
            for (edIdx in 1 until dataArr.length()) {
                val edObj = dataArr.getJSONObject(edIdx)
                val edMeta = edObj.optJSONObject("edition")
                val langCode = edMeta?.optString("language", "").orEmpty()
                val edName = edMeta?.optString("englishName", "Verified Translation").orEmpty()
                val edId = edMeta?.optString("identifier", "ed_$edIdx").orEmpty()
                val appLang = when (langCode) {
                    "ur" -> AppLanguage.URDU
                    "en" -> AppLanguage.ENGLISH
                    "hi" -> AppLanguage.HINDI
                    else -> null
                } ?: continue
                val edAyahs = edObj.optJSONArray("ayahs") ?: continue
                if (i < edAyahs.length()) {
                    val trText = edAyahs.getJSONObject(i).optString("text", "")
                    if (trText.isNotBlank()) {
                        translations.add(
                            com.example.data.model.AyahTranslation(
                                id = edId,
                                language = appLang,
                                translatorName = edName,
                                editionName = edId,
                                translationText = trText
                            )
                        )
                    }
                }
            }
            result.add(
                com.example.data.model.Ayah(
                    surahNumber = surahNumber,
                    ayahNumber = ayahNum,
                    textArabic = arObj.optString("text", ""),
                    paraNumber = juzNum,
                    translations = translations,
                    tafseers = emptyList()
                )
            )
        }
        return result
    }

    private fun parseCategoryEntries(context: Context?, fileName: String): List<SinEntry> {
        val root = JSONObject(readAssetText(context, fileName))
        val arr = root.optJSONArray("entries") ?: JSONArray()
        val list = ArrayList<SinEntry>(arr.length())
        for (i in 0 until arr.length()) {
            list.add(parseEntry(arr.getJSONObject(i)))
        }
        return list
    }

    private fun parseEntry(o: JSONObject): SinEntry {
        val ver = o.optJSONObject("verificationStatus")
        return SinEntry(
            id = o.getString("id"),
            arabicName = o.getString("arabicName"),
            urduName = o.getString("urduName"),
            englishName = o.getString("englishName"),
            hindiName = o.optString("hindiName", ""),
            categoryId = o.getString("categoryId"),
            subcategoryId = o.optString("subcategoryId", "general"),
            subcategoryLabel = parseLocalizedText(o.optJSONObject("subcategoryLabel")),
            definition = parseLocalizedText(o.optJSONObject("definition")),
            explanation = parseLocalizedText(o.optJSONObject("explanation")),
            examples = parseLocalizedList(o.optJSONObject("examples")),
            whyProhibited = parseLocalizedText(o.optJSONObject("whyProhibited")),
            classification = SinClassification.fromId(o.optString("classification", "disputed")),
            classificationEvidence = parseLocalizedText(o.optJSONObject("classificationEvidence")),
            quranRefSpecs = parseQuranSpecs(o.optJSONArray("quranReferences")),
            hadithIds = jsonArrayToStrings(o.optJSONArray("hadithIds")),
            worldlyConsequences = parseLocalizedText(o.optJSONObject("worldlyConsequences")),
            afterlifeWarnings = parseLocalizedText(o.optJSONObject("afterlifeWarnings")),
            impactOnIndividualFamilySociety = parseLocalizedText(o.optJSONObject("impactOnIndividualFamilySociety")),
            preventionSteps = parseLocalizedList(o.optJSONObject("preventionSteps")),
            repentanceSteps = parseLocalizedList(o.optJSONObject("repentanceSteps")),
            restitutionGuidance = parseLocalizedText(o.optJSONObject("restitutionGuidance")),
            scholarlyNotes = parseLocalizedText(o.optJSONObject("scholarlyNotes")),
            sourceLinks = parseSourceLinks(o.optJSONArray("sourceLinks")),
            relatedSinIds = jsonArrayToStrings(o.optJSONArray("relatedSinIds")),
            verificationStatus = SinVerificationStatus(
                verifiedAgainstQuran = ver?.optBoolean("verifiedAgainstQuran", false) ?: false,
                verifiedAgainstHadith = ver?.optBoolean("verifiedAgainstHadith", false) ?: false,
                scholarlyClassificationChecked = ver?.optBoolean("scholarlyClassificationChecked", true) ?: true,
                translationChecked = ver?.optBoolean("translationChecked", true) ?: true,
                readyForPublication = ver?.optBoolean("readyForPublication", true) ?: true,
                classificationDisputed = ver?.optBoolean("classificationDisputed", false) ?: false
            )
        )
    }

    private fun readAssetText(context: Context?, fileName: String): String {
        if (context != null) {
            try {
                context.assets.open("sins/$fileName").bufferedReader(Charsets.UTF_8).use {
                    return it.readText()
                }
            } catch (_: Exception) {
                // Fall through to JVM test path
            }
        }
        val candidates = listOf(
            File("app/src/main/assets/sins/$fileName"),
            File("src/main/assets/sins/$fileName")
        )
        for (file in candidates) {
            if (file.exists()) {
                return file.readText(Charsets.UTF_8)
            }
        }
        throw IllegalStateException("Sins Encyclopedia asset not found: sins/$fileName")
    }

    private fun parseLocalizedText(obj: JSONObject?): LocalizedSinText {
        if (obj == null) return LocalizedSinText(ur = "", en = "", ar = "", hi = "")
        return LocalizedSinText(
            ur = obj.optString("ur", ""),
            en = obj.optString("en", ""),
            ar = obj.optString("ar", ""),
            hi = obj.optString("hi", "")
        )
    }

    private fun parseLocalizedList(obj: JSONObject?): LocalizedSinList {
        if (obj == null) return LocalizedSinList(emptyList(), emptyList())
        return LocalizedSinList(
            ur = jsonArrayToStrings(obj.optJSONArray("ur")),
            en = jsonArrayToStrings(obj.optJSONArray("en")),
            ar = jsonArrayToStrings(obj.optJSONArray("ar")),
            hi = jsonArrayToStrings(obj.optJSONArray("hi"))
        )
    }

    private fun parseQuranSpecs(arr: JSONArray?): List<SinQuranRefSpec> {
        if (arr == null) return emptyList()
        val list = ArrayList<SinQuranRefSpec>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val start = o.getInt("startAyah")
            list.add(
                SinQuranRefSpec(
                    surahNumber = o.getInt("surahNumber"),
                    startAyah = start,
                    endAyah = o.optInt("endAyah", start),
                    contextNote = parseLocalizedText(o.optJSONObject("contextNote"))
                )
            )
        }
        return list
    }

    private fun parseSourceLinks(arr: JSONArray?): List<SinSourceLink> {
        if (arr == null) return emptyList()
        val list = ArrayList<SinSourceLink>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val url = o.optString("url", "")
            if (url.isNotBlank()) {
                list.add(SinSourceLink(title = o.optString("title", url), url = url))
            }
        }
        return list
    }

    private fun jsonArrayToStrings(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val list = ArrayList<String>(arr.length())
        for (i in 0 until arr.length()) {
            val s = arr.optString(i, "")
            if (s.isNotBlank()) list.add(s)
        }
        return list
    }
}
