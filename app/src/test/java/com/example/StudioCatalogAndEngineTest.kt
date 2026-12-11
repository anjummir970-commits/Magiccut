package com.example

import com.example.catalog.CharacterCatalogRepository
import com.example.catalog.EngineTier
import com.example.catalog.StudioCatalogRepository
import com.example.data.ProjectJsonSerializer
import com.example.engine.BackgroundLibrary
import com.example.engine.GoogleMediaImporter
import com.example.engine.KeyframeEvaluator
import com.example.engine.VideoExportEngine
import com.example.model.ActorLayerConfig
import com.example.model.AspectRatioPreset
import com.example.model.ClipFilterPreset
import com.example.model.ClipTransitionType
import com.example.model.InterpolationCurve
import com.example.model.KeyframePoint
import com.example.model.KeyframeProperty
import com.example.model.StudioProject
import com.example.model.TextAnimStyle
import com.example.model.TextStickerOverlay
import com.example.model.TimelineClip
import com.example.model.TrackType
import com.example.model.WorkspaceTab
import com.example.ui.components.formatTimecode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudioCatalogAndEngineTest {

    @Test
    fun catalogHasExactly100DepartmentsAnd10000UniqueFeatures() {
        val depts = StudioCatalogRepository.departments
        assertEquals(100, depts.size)
        assertEquals((1..100).toList(), depts.map { it.id })

        depts.forEach { dept ->
            assertEquals("Dept ${dept.id} must have 100 features", 100, dept.features.size)
        }

        val allFeatures = StudioCatalogRepository.allFeatures
        assertEquals(10_000, allFeatures.size)

        val uniqueIds = allFeatures.map { it.id }.toSet()
        assertEquals(10_000, uniqueIds.size)

        val uniqueNames = allFeatures.map { "${it.departmentId}:${it.name}" }.toSet()
        assertEquals(10_000, uniqueNames.size)

        val tierSum = StudioCatalogRepository.countByTier().values.sum()
        assertEquals(10_000, tierSum)
    }

    @Test
    fun characterCatalogHasAtLeast1200UniquePresetsAcrossAllCategories() {
        val chars = CharacterCatalogRepository.allCharacters
        assertEquals(1200, CharacterCatalogRepository.totalCharacters)
        assertEquals(1200, chars.size)
        assertEquals(1200, chars.map { it.id }.toSet().size)

        val scifi = CharacterCatalogRepository.searchCharacters("Android", limit = 40)
        assertTrue(scifi.isNotEmpty())
    }

    @Test
    fun catalogSearchCoversAllWorkspacesIncludingHeightAndSpecificDepartments() {
        WorkspaceTab.entries.forEach { ws ->
            val wsDepts = StudioCatalogRepository.departmentsForWorkspace(ws)
            assertTrue("Workspace $ws must have departments", wsDepts.isNotEmpty())
        }

        val cloneSearch = StudioCatalogRepository.searchFeatures("Clone", limit = 50)
        assertTrue(cloneSearch.isNotEmpty())
        assertTrue(cloneSearch.any { it.departmentId == 33 || it.departmentId == 34 })

        val lightningSearch = StudioCatalogRepository.searchFeatures("Lightning", limit = 50)
        assertTrue(lightningSearch.any { it.departmentId == 13 })

        val proOnly = StudioCatalogRepository.searchFeatures("", tierFilter = EngineTier.ADVANCED_HARDWARE_ENGINE, limit = 50)
        assertTrue(proOnly.isNotEmpty())
    }

    @Test
    fun keyframeEvaluatorInterpolatesAcrossAllCurves() {
        val kfs = listOf(
            KeyframePoint("k1", KeyframeProperty.POS_X, 0L, 0.2f, InterpolationCurve.LINEAR),
            KeyframePoint("k2", KeyframeProperty.POS_X, 1000L, 0.8f, InterpolationCurve.LINEAR)
        )
        assertEquals(0.2f, KeyframeEvaluator.evaluate(kfs, KeyframeProperty.POS_X, 0L, 0.5f), 0.001f)
        assertEquals(0.5f, KeyframeEvaluator.evaluate(kfs, KeyframeProperty.POS_X, 500L, 0.5f), 0.001f)
        assertEquals(0.8f, KeyframeEvaluator.evaluate(kfs, KeyframeProperty.POS_X, 1000L, 0.5f), 0.001f)

        InterpolationCurve.entries.forEach { curve ->
            assertEquals(0f, KeyframeEvaluator.applyCurve(0f, curve), 0.01f)
            assertEquals(1f, KeyframeEvaluator.applyCurve(1f, curve), 0.01f)
        }
    }

    @Test
    fun aspectRatioDimensionSolverProduces16AlignedDimensions() {
        val (w169, h169) = VideoExportEngine.resolveDimensionsForAspect(1920, 1080, AspectRatioPreset.RATIO_16_9.ratioFloat)
        assertEquals(0, w169 % 16)
        assertEquals(0, h169 % 16)
        assertTrue(w169 > h169)

        val (w916, h916) = VideoExportEngine.resolveDimensionsForAspect(1920, 1080, AspectRatioPreset.RATIO_9_16.ratioFloat)
        assertEquals(0, w916 % 16)
        assertEquals(0, h916 % 16)
        assertTrue(h916 > w916)
    }

    @Test
    fun backgroundLibraryAndTimecodeWorkCorrectly() {
        assertEquals(16, BackgroundLibrary.presets.size)
        assertEquals("00:02:15", formatTimecode(2500L, 30))
    }

    @Test
    fun googleImageUrlUnwrapperExtractsDirectImageLinks() {
        val wrapped = "https://www.google.com/imgres?imgurl=https%3A%2F%2Fexample.com%2Fsunset.jpg&imgrefurl=https%3A%2F%2Fexample.com"
        assertEquals("https://example.com/sunset.jpg", GoogleMediaImporter.unwrapGoogleImageUrl(wrapped))

        val direct = "  https://lh3.googleusercontent.com/photo/abc123.jpg  "
        assertEquals("https://lh3.googleusercontent.com/photo/abc123.jpg", GoogleMediaImporter.unwrapGoogleImageUrl(direct))
    }

    @Test
    fun supportedImageAndVideoMimeValidationCoversCommonFormats() {
        assertTrue(GoogleMediaImporter.isSupportedImageMime("image/jpeg"))
        assertTrue(GoogleMediaImporter.isSupportedImageMime("image/jpg"))
        assertTrue(GoogleMediaImporter.isSupportedImageMime("image/png"))
        assertTrue(GoogleMediaImporter.isSupportedImageMime("image/webp"))
        assertTrue(GoogleMediaImporter.isSupportedImageMime("image/heic"))
        assertTrue(GoogleMediaImporter.isSupportedImageMime(null))
        assertFalse(GoogleMediaImporter.isSupportedImageMime("application/pdf"))
        assertFalse(GoogleMediaImporter.isSupportedImageMime("image/svg+xml"))

        assertTrue(GoogleMediaImporter.isSupportedVideoMime("video/mp4"))
        assertTrue(GoogleMediaImporter.isSupportedVideoMime("video/quicktime"))
        assertTrue(GoogleMediaImporter.isSupportedVideoMime("video/webm"))
        assertFalse(GoogleMediaImporter.isSupportedVideoMime("image/jpeg"))
        assertTrue(GoogleMediaImporter.isSupportedMediaMime("video/mp4"))
        assertTrue(GoogleMediaImporter.isSupportedMediaMime("image/png"))
    }
}
