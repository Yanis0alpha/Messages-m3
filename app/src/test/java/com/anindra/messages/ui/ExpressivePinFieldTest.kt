package com.anindra.messages.ui

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpressivePinFieldTest {
    private val main = generateSequence(File("").absoluteFile) { it.parentFile }
        .map { File(it, "app/src/main") }
        .firstOrNull { it.isDirectory }
        ?: error("app/src/main not found")

    private fun source(path: String) = File(main, path).readText()

    @Test
    fun visiblePinMarkersAreColoredMaterialShapes() {
        val field = source("java/com/anindra/messages/ui/ExpressivePinField.kt")

        assertTrue(field.contains("BasicTextField("))
        assertTrue(field.contains("MaterialShapes.Cookie7Sided"))
        assertTrue(field.contains("MaterialShapes.Sunny"))
        assertTrue(field.contains("MaterialShapes.Clover8Leaf"))
        assertTrue(field.contains(".toShape()"))
        assertTrue(field.contains("MaterialTheme.colorScheme.primary"))
        assertTrue(field.contains("MaterialTheme.colorScheme.secondary"))
        assertTrue(field.contains("MaterialTheme.colorScheme.tertiary"))
        assertTrue(field.contains("Color.Transparent"))
        assertFalse(field.contains("MaterialShapes.Gem"))
    }

    @Test
    fun typedShapesPopInAndRespectReducedMotion() {
        val field = source("java/com/anindra/messages/ui/ExpressivePinField.kt")

        assertTrue(field.contains("AnimatedVisibility("))
        assertTrue(field.contains("scaleIn("))
        assertTrue(field.contains("slideInVertically("))
        assertTrue(field.contains("scaleOut("))
        assertTrue(field.contains("LocalReduceMotion.current"))
        assertTrue(field.contains("motionSpring<Float>("))
        assertTrue(field.contains("Spring.DampingRatioMediumBouncy"))
        assertTrue(field.contains("filled = index < enteredCount"))
        assertTrue(field.contains("visible = filled"))
        assertTrue(field.contains("if (!filled)"))
        assertTrue(field.contains("modifier = Modifier.matchParentSize()"))
        assertTrue(field.contains("modifier = Modifier.fillMaxSize()"))
        assertTrue(field.contains("repeat(MAX_PIN_MARKERS)"))
    }

    @Test
    fun everyBackupPinEntryUsesTheSharedExpressiveField() {
        val backup = source("java/com/anindra/messages/ui/BackupMessagesBottomSheet.kt")
        val modern = source("java/com/anindra/messages/ui/SettingsScreen.kt")
        val legacy = source("java/com/anindra/messages/ui/legacy/LegacySettingsScreen.kt")

        assertTrue(
            Regex("ExpressivePinField\\(").findAll(backup).count() == 2
        )
        assertTrue(modern.contains("ExpressivePinField("))
        assertTrue(legacy.contains("ExpressivePinField("))
        listOf(backup, modern).forEach { caller ->
            assertFalse(caller.contains("PasswordVisualTransformation("))
        }
    }

    @Test
    fun closingEitherSettingsPinFlowClearsItsMarkerPreview() {
        val modern = source("java/com/anindra/messages/ui/SettingsScreen.kt")
        val legacy = source("java/com/anindra/messages/ui/legacy/LegacySettingsScreen.kt")

        listOf(modern, legacy).forEach { screen ->
            val dismiss = screen.substringAfter("fun dismissPinFlow()")
                .substringBefore("fun submitPin(")
            assertTrue(dismiss.contains("pinInput = \"\""))
            assertTrue(dismiss.contains("pinConfirm = \"\""))
            assertTrue(dismiss.contains("pinError = null"))
            assertTrue(dismiss.indexOf("pinInput = \"\"") < dismiss.indexOf("pinMode = null"))

            val submit = screen.substringAfter("fun submitPin(")
                .substringBefore("pinMode?.let")
            assertTrue(submit.split("dismissPinFlow()").size - 1 >= 3)
        }
    }
}
