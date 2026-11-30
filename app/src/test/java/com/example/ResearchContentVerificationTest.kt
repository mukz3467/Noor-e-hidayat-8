package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.business.BusinessContentLoader
import com.example.data.huqooq.HuqooqContentLoader
import com.example.data.model.IslamicReference
import com.example.data.repository.QuranData
import com.example.data.repository.QuranLearningRepository
import com.example.data.research.ResearchChapterLoader
import com.example.ui.components.resolveIslamicReferenceUrl
import com.example.ui.components.resolveQuranComUrl
import com.example.ui.components.resolveSunnahComUrl
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ResearchContentVerificationTest {

    private lateinit var appContext: Application

    @Before
    fun setUp() {
        appContext = ApplicationProvider.getApplicationContext()
        QuranData.init(appContext)
    }

    @Test
    fun allResearchBatches_deserializeCleanlyMatchRealLessonIdsAndHaveVerifiedUrls() = runBlocking {
        val researchDir = listOf(
            File("app/src/main/assets/research"),
            File("src/main/assets/research")
        ).firstOrNull { it.exists() && it.isDirectory }
        assertNotNull("Research assets directory must exist", researchDir)

        val batches = ResearchChapterLoader.loadAllBatchesFromDirectory(researchDir!!)
        assertEquals("Expected 3 research batch files (Quran, Business, Huqooq)", 3, batches.size)

        val allChapters = batches.flatMap { it.chapters }
        assertEquals("Expected 20 verified deep research chapters across Batch 1", 20, allChapters.size)

        // Zero duplicate lessonIds across all research batches
        val chapterIds = allChapters.map { it.lessonId }
        assertEquals("Duplicate lessonId detected in research batches", chapterIds.size, chapterIds.toSet().size)

        // Build complete set of real lesson IDs from all 3 academies
        val quranIds = QuranLearningRepository.allStages.flatMap { it.lessons }.map { it.id }.toSet()
        val bizReady = BusinessContentLoader.loadAll(appContext)
        val bizIds = (
            bizReady.lessons.map { it.id } +
                bizReady.contracts.map { it.id } +
                bizReady.sectors.map { it.id } +
                bizReady.specializedTopics.map { it.id }
            ).toSet()
        val huqooqReady = HuqooqContentLoader.loadAll(appContext)
        val huqooqIds = huqooqReady.lessons.map { it.id }.toSet()

        assertEquals(47, quranIds.size)
        assertEquals(91, bizIds.size)
        assertEquals(146, huqooqIds.size)

        val allValidAcademyIds = quranIds + bizIds + huqooqIds

        allChapters.forEach { chapter ->
            assertTrue(
                "Research chapter lessonId '${chapter.lessonId}' does not match any existing lesson",
                chapter.lessonId in allValidAcademyIds
            )
            assertTrue("${chapter.lessonId} missing Urdu title", chapter.title.ur.isNotBlank())
            assertTrue("${chapter.lessonId} missing English title", chapter.title.en.isNotBlank())
            assertTrue(
                "${chapter.lessonId} must have at least 4 structured sections (found ${chapter.sections.size})",
                chapter.sections.size >= 4
            )
            assertTrue(
                "${chapter.lessonId} must have at least 2 self-assessment questions (found ${chapter.assessmentQuestions.size})",
                chapter.assessmentQuestions.size >= 2
            )
            assertTrue(
                "${chapter.lessonId} must have at least 2 clickable verified sources (found ${chapter.sources.size})",
                chapter.sources.size >= 2
            )
            assertTrue(
                "${chapter.lessonId} urduWordCount metadata must be substantial (>= 550), got ${chapter.urduWordCount}",
                chapter.urduWordCount >= 550
            )

            chapter.sections.forEach { sec ->
                assertTrue("${chapter.lessonId} section ${sec.number} missing Urdu heading", sec.heading.ur.isNotBlank())
                assertTrue("${chapter.lessonId} section ${sec.number} missing Urdu body", sec.body.ur.isNotBlank())
                assertTrue("${chapter.lessonId} section ${sec.number} missing English heading", sec.heading.en.isNotBlank())
                assertTrue("${chapter.lessonId} section ${sec.number} missing English body", sec.body.en.isNotBlank())
            }

            chapter.sources.forEach { src ->
                assertTrue("${chapter.lessonId} source missing title", src.title.isNotBlank())
                assertTrue("${chapter.lessonId} source missing publisher", src.publisher.isNotBlank())
                assertTrue(
                    "${chapter.lessonId} source URL must use https:// -> ${src.url}",
                    src.url.startsWith("https://")
                )
            }

            // Also verify Android AssetManager loading path
            val loadedViaContext = ResearchChapterLoader.getChapterForLesson(appContext, chapter.lessonId)
            assertNotNull("AssetManager loader returned null for ${chapter.lessonId}", loadedViaContext)
            assertEquals(chapter.lessonId, loadedViaContext!!.lessonId)
        }
    }

    @Test
    fun expansionInventoryJson_accuratelyReflectsAll284AcademyLessonsAnd144Sins() {
        val raw = appContext.assets.open("research/expansion_inventory.json")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        val root = JSONObject(raw)
        val summary = root.getJSONObject("summary")

        assertEquals(47, summary.getInt("quranLearningTotal"))
        assertEquals(7, summary.getInt("quranLearningDeepExpanded"))
        assertEquals(91, summary.getInt("businessAcademyTotal"))
        assertEquals(7, summary.getInt("businessAcademyDeepExpanded"))
        assertEquals(146, summary.getInt("huqooqUlIbadTotal"))
        assertEquals(6, summary.getInt("huqooqUlIbadDeepExpanded"))
        assertEquals(144, summary.getInt("sinsEncyclopediaTotal"))
        assertEquals(144, summary.getInt("sinsEncyclopediaVerified"))
        assertEquals(284, summary.getInt("totalAcademyLessons"))
        assertEquals(20, summary.getInt("totalDeepResearchChapters"))

        val sections = root.getJSONObject("sections")
        assertEquals(47, sections.getJSONArray("quran_learning").length())
        assertEquals(91, sections.getJSONArray("business_academy").length())
        assertEquals(146, sections.getJSONArray("huqooq_ul_ibad").length())
        assertEquals(144, sections.getJSONArray("sins_encyclopedia").length())
    }

    @Test
    fun urlResolvers_generateValidClickableQuranAndSunnahLinks() {
        assertEquals("https://quran.com/2/275", resolveQuranComUrl(2, 275))
        assertEquals("https://quran.com/2/278-279", resolveQuranComUrl(2, 278, 279))
        assertEquals("https://sunnah.com/bukhari:2079", resolveSunnahComUrl("Sahih al-Bukhari", "2079"))
        assertEquals("https://sunnah.com/muslim:1532", resolveSunnahComUrl("Sahih Muslim", "1532a"))
        assertEquals("https://sunnah.com/ibnmajah:2443", resolveSunnahComUrl("Sunan Ibn Majah", "2443"))

        val qRef = IslamicReference(
            sourceName = "Holy Quran",
            citation = "Surah Al-Muzzammil 73:4",
            gradeOrNoteEn = "Recite the Quran with measured recitation"
        )
        assertEquals("https://quran.com/73/4", resolveIslamicReferenceUrl(qRef))

        val hRef = IslamicReference(
            sourceName = "Sahih al-Bukhari",
            citation = "Hadith 5027",
            gradeOrNoteEn = "The best among you are those who learn the Quran and teach it"
        )
        assertEquals("https://sunnah.com/bukhari:5027", resolveIslamicReferenceUrl(hRef))
    }
}
