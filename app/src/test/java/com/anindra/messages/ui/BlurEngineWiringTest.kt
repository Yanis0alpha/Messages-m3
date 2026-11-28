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
        assertEquals(
            BackdropBlurEngine.PLATFORM,
            BackdropBlurEngine.fromStorage(BackdropBlurEngine.PLATFORM.storageValue)
        )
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
        assertTrue(sheet.contains("GroupedRowCard(position = RowPosition.SINGLE)"))
    }
}
