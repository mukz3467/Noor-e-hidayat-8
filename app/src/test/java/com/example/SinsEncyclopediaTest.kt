package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AppLanguage
import com.example.data.model.AppTheme
import com.example.data.repository.QuranData
import com.example.data.sins.SinCategory
import com.example.data.sins.SinsContentLoader
import com.example.ui.screens.MoreHubScreen
import com.example.ui.theme.NooreHidayatTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SinsEncyclopediaTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var appContext: Application

    @Before
    fun setUp() {
        appContext = ApplicationProvider.getApplicationContext()
        QuranData.init(appContext)
    }

    @Test
    fun all144EntriesAcross12Categories_validateIntegrityQuranHadithAndCrossLinks() {
        val entries = SinsContentLoader.loadAllEntriesForValidation(appContext)
        val hadithCatalog = SinsContentLoader.loadHadithCatalog(appContext)
        val repentanceTopics = SinsContentLoader.loadRepentanceTopics(appContext)

        assertEquals("Expected exactly 144 verified entries across 12 categories", 144, entries.size)
        assertTrue("Hadith catalog must be non-empty", hadithCatalog.isNotEmpty())
        assertTrue("Repentance library topics must be non-empty", repentanceTopics.isNotEmpty())

        // Zero duplicate IDs
        val idSet = entries.map { it.id }.toSet()
        assertEquals("Duplicate sin entry IDs detected", entries.size, idSet.size)

        // All 12 categories populated with 12 entries each
        SinCategory.entries.forEach { cat ->
            val catEntries = entries.filter { it.categoryId == cat.id }
            assertEquals("Category ${cat.id} should contain 12 entries", 12, catEntries.size)
        }

        // Validate every catalog Hadith entry
        hadithCatalog.values.forEach { h ->
            assertTrue("Hadith ${h.id} missing collection", h.collection.isNotBlank())
            assertTrue("Hadith ${h.id} missing arabicText", h.arabicText.isNotBlank())
            assertTrue("Hadith ${h.id} missing urduTranslation", h.urduTranslation.isNotBlank())
            assertTrue("Hadith ${h.id} missing englishTranslation", h.englishTranslation.isNotBlank())
            assertTrue("Hadith ${h.id} missing authenticityGrade", h.authenticityGrade.isNotBlank())
            assertTrue(
                "Hadith ${h.id} sourceUrl must be https: ${h.sourceUrl}",
                h.sourceUrl.startsWith("https://")
            )
        }

        // Validate every single one of the 144 Sin entries
        entries.forEach { entry ->
            assertTrue("${entry.id} missing arabicName", entry.arabicName.isNotBlank())
            assertTrue("${entry.id} missing urduName", entry.urduName.isNotBlank())
            assertTrue("${entry.id} missing englishName", entry.englishName.isNotBlank())
            assertTrue("${entry.id} missing hindiName", entry.hindiName.isNotBlank())
            assertTrue("${entry.id} missing Urdu definition", entry.definition.ur.isNotBlank())
            assertTrue("${entry.id} missing English definition", entry.definition.en.isNotBlank())
            assertTrue("${entry.id} missing Urdu explanation", entry.explanation.ur.isNotBlank())
            assertTrue("${entry.id} missing English explanation", entry.explanation.en.isNotBlank())
            assertTrue("${entry.id} missing repentanceSteps (ur)", entry.repentanceSteps.ur.isNotEmpty())
            assertTrue("${entry.id} missing repentanceSteps (en)", entry.repentanceSteps.en.isNotEmpty())
            assertTrue("${entry.id} must have at least 1 clickable sourceLink", entry.sourceLinks.isNotEmpty())

            entry.sourceLinks.forEach { link ->
                assertTrue(
                    "${entry.id} invalid source link URL: ${link.url}",
                    link.url.startsWith("https://")
                )
            }

            // Hadith references must exist in catalog
            entry.hadithIds.forEach { hid ->
                assertNotNull("${entry.id} references missing Hadith ID: $hid", hadithCatalog[hid])
            }

            // Cross-links must resolve to existing entries
            entry.relatedSinIds.forEach { rid ->
                assertTrue("${entry.id} references missing relatedSinId: $rid", rid in idSet)
            }

            // Verification status flags must accurately match evidence
            assertEquals(
                "${entry.id} verifiedAgainstQuran mismatch",
                entry.quranRefSpecs.isNotEmpty(),
                entry.verificationStatus.verifiedAgainstQuran
            )
            assertEquals(
                "${entry.id} verifiedAgainstHadith mismatch",
                entry.hadithIds.isNotEmpty(),
                entry.verificationStatus.verifiedAgainstHadith
            )
            assertTrue("${entry.id} must be readyForPublication", entry.verificationStatus.readyForPublication)

            // Resolve every Quran citation verbatim from bundled surah_*.json
            if (entry.quranRefSpecs.isNotEmpty()) {
                val resolved = SinsContentLoader.resolveQuranCitations(appContext, entry.quranRefSpecs)
                assertEquals(entry.quranRefSpecs.size, resolved.size)
                resolved.forEach { cite ->
                    assertTrue(
                        "${entry.id} failed to resolve Arabic for ${cite.surahNumber}:${cite.startAyah}-${cite.endAyah}",
                        cite.arabicText.isNotBlank()
                    )
                    assertTrue(
                        "${entry.id} failed to resolve Urdu for ${cite.surahNumber}:${cite.startAyah}",
                        cite.urduTranslation.isNotBlank()
                    )
                    assertTrue(
                        "${entry.id} failed to resolve English for ${cite.surahNumber}:${cite.startAyah}",
                        cite.englishTranslation.isNotBlank()
                    )
                    assertTrue(
                        "${entry.id} invalid quran.com URL: ${cite.sourceUrl}",
                        cite.sourceUrl.startsWith("https://quran.com/")
                    )
                }
            }
        }

        // Validate summaries index & on-demand entry loading
        val summaries = SinsContentLoader.loadSummaries(appContext)
        assertEquals(144, summaries.size)
        val shirk = SinsContentLoader.loadEntryById(appContext, summaries.first().id)
        assertNotNull("loadEntryById failed for first summary", shirk)
        assertFalse(shirk!!.urduName.isBlank())

        // Validate Repentance Library Quran & Hadith references
        repentanceTopics.forEach { topic ->
            assertTrue("${topic.id} missing Urdu title", topic.title.ur.isNotBlank())
            assertTrue("${topic.id} missing English title", topic.title.en.isNotBlank())
            topic.hadithIds.forEach { hid ->
                assertNotNull("${topic.id} references missing Hadith: $hid", hadithCatalog[hid])
            }
            val qCites = SinsContentLoader.resolveQuranCitations(appContext, topic.quranRefSpecs)
            qCites.forEach { c ->
                assertTrue("${topic.id} failed to resolve Quran ${c.surahNumber}:${c.startAyah}", c.arabicText.isNotBlank())
            }
        }
    }

    @Test
    fun moreHub_exposesGunahonSeAgaahiEntryAndNavigates() {
        var navigatedTarget: String? = null

        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                MoreHubScreen(
                    language = AppLanguage.URDU,
                    onBack = {},
                    onNavigate = { target -> navigatedTarget = target }
                )
            }
        }

        composeRule.onNodeWithTag("hub_item_sins_encyclopedia")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()

        assertEquals("sins_encyclopedia", navigatedTarget)
    }
}
