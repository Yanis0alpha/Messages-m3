package com.anindra.messages.ui

import com.anindra.messages.data.BackdropBlurEngine
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BlurEngineWiringTest {
    private val main = generateSequence(File("").absoluteFile) { it.parentFile }
        .map { File(it, "app/src/main") }
        .firstOrNull { it.isDirectory }
        ?: error("app/src/main not found")

    private fun source(path: String) = File(main, path).readText()

    @Test
    fun unknownOrMissingStorageKeepsTheValidatedTextureDefault() {
        assertEquals(BackdropBlurEngine.TEXTURE, BackdropBlurEngine.fromStorage(null))
        assertEquals(BackdropBlurEngine.TEXTURE, BackdropBlurEngine.fromStorage("unknown"))
        BackdropBlurEngine.entries.forEach { engine ->
            assertEquals(engine, BackdropBlurEngine.fromStorage(engine.storageValue))
        }
    }

    @Test
    fun onePreferenceDrivesTheSharedBackdropPipeline() {
        val store = source("java/com/anindra/messages/data/SettingsStore.kt")
        val activity = source("java/com/anindra/messages/MainActivity.kt")
        val blur = source("java/com/anindra/messages/ui/DynamicBackdropBlur.kt")

        assertTrue(store.contains("KEY_BACKDROP_BLUR_ENGINE"))
        assertTrue(store.contains("var backdropBlurEngine: BackdropBlurEngine"))
        assertTrue(activity.contains("vm.settings.backdropBlurEngine"))
        assertTrue(
            Regex("LocalBackdropBlurEngine provides backdropBlurEngine")
                .findAll(activity).count() == 2
        )
        assertTrue(blur.contains("BackdropBlurEngine.TEXTURE -> textureBlurEffect("))
        assertTrue(blur.contains("BackdropBlurEngine.PLATFORM -> platformBlurEffect"))
        assertTrue(blur.contains("AndroidRenderEffect.createBlurEffect("))
        assertTrue(blur.contains("Shader.TileMode.CLAMP"))
        assertTrue(blur.contains("this.hazeSource("))
        assertTrue(blur.contains("inputSharing = HazeInputSharing.Auto"))
        assertTrue(blur.contains("HazeSourceSelection.All.where"))
        assertTrue(blur.contains("BackdropBlurEngine.HAZE_BLUR ->"))
        assertTrue(blur.contains("this.hazeBlur("))
        assertTrue(blur.contains("blurEnabled(true)"))
        assertTrue(blur.contains("BackdropBlurEngine.LIQUID_GLASS ->"))
        assertTrue(blur.contains("this.hazeGlass("))
        assertTrue(blur.contains("performanceMode = HazePerformanceMode.Performance"))
        assertTrue(blur.contains("style = HazeSourceCopyStyle"))
        assertTrue(
            Regex("DynamicBackdropHost\\(engineKey = backdropBlurEngine\\)")
                .findAll(activity).count() == 2
        )
    }

    @Test
    fun hazeCoreBlurAndGlassStayOnOneCatalogVersion() {
        val repository = main.parentFile.parentFile.parentFile
        val catalog = File(repository, "gradle/libs.versions.toml").readText()
        val build = File(repository, "app/build.gradle.kts").readText()

        assertTrue(catalog.contains("haze = \"2.1.0\""))
        listOf("haze-core", "haze-blur", "haze-glass").forEach { alias ->
            assertTrue("$alias must share the Haze version", catalog.contains("$alias ="))
        }
        listOf("core", "blur", "glass").forEach { module ->
            assertTrue("Haze $module must be packaged", build.contains("libs.haze.$module"))
        }
    }

    @Test
    fun everySettingsTranslationNamesBothHazeEngines() {
        val resourceDirectories = File(main, "res").listFiles()
            .orEmpty()
            .filter { it.isDirectory && it.name.startsWith("values") }
        resourceDirectories.forEach { directory ->
            val strings = File(directory, "strings_settings.xml")
            if (!strings.isFile) return@forEach
            val text = strings.readText()
            assertTrue("${directory.name} misses Haze Blur", text.contains("settings_blur_engine_haze_blur"))
            assertTrue(
                "${directory.name} misses Liquid Glass",
                text.contains("settings_blur_engine_liquid_glass")
            )
        }
    }

    @Test
    fun bothSettingsSurfacesExposeTheEngineChooser() {
        val modern = source("java/com/anindra/messages/ui/SettingsScreen.kt")
        val legacy = source("java/com/anindra/messages/ui/legacy/LegacySettingsScreen.kt")
        val sheet = source("java/com/anindra/messages/ui/BlurEngineActionSheet.kt")

        listOf(modern, legacy).forEach { settings ->
            assertTrue(settings.contains("R.string.settings_blur_engine_title"))
            assertTrue(settings.contains("BlurEngineActionSheet("))
            assertTrue(settings.contains("vm.settings.backdropBlurEngine = engine"))
        }
        assertTrue(sheet.contains("ExpressiveSettingsActionSheet("))
        assertTrue(sheet.contains("BackdropBlurEngine.entries"))
        assertTrue(sheet.contains("BackdropBlurEngine.HAZE_BLUR"))
        assertTrue(sheet.contains("BackdropBlurEngine.LIQUID_GLASS"))
        assertTrue(sheet.contains("GroupedRowCard(position = RowPosition.SINGLE)"))
    }
}
