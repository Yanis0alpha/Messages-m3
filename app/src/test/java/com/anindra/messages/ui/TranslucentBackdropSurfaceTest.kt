package com.anindra.messages.ui

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TranslucentBackdropSurfaceTest {
    private val main = generateSequence(File("").absoluteFile) { it.parentFile }
        .map { File(it, "app/src/main") }
        .firstOrNull { it.isDirectory }
        ?: error("app/src/main not found")

    private fun source(path: String) = File(main, path).readText()

    @Test
    fun sharedSurfaceClipsAConfigurableTintOverBackdropBlur() {
        val surface = source("java/com/anindra/messages/ui/TranslucentBackdropSurface.kt")

        assertTrue(surface.contains(".clip(shape)"))
        assertFalse(surface.contains(".dynamicBackdropSource(backdropLayer)"))
        assertTrue(surface.contains(".dynamicBackdropEffect(blurRadius, backdropLayer, followMotion)"))
        assertTrue(surface.contains("if (blurEnabled)"))
        assertTrue(surface.contains("val surfaceAlpha = tintAlpha ?:"))
        assertTrue(surface.contains("tint.copy(alpha = surfaceAlpha)"))
    }

    @Test
    fun settingsFloatingActionsUseExpressiveBottomSheets() {
        val sheet = source("java/com/anindra/messages/ui/ExpressiveSettingsActionSheet.kt")
        val settings = source("java/com/anindra/messages/ui/SettingsScreen.kt")

        assertTrue(sheet.contains("ExpressiveSettingsBottomSheet("))
        assertTrue(sheet.contains("textAlign = TextAlign.Center"))
        assertTrue(sheet.contains("ExpressiveSheetActionGroup("))
        assertTrue(sheet.contains("actions = actions"))
        assertTrue(sheet.contains("ConnectedButtonGroupLayout.GAP"))
        assertTrue(sheet.contains("expressiveButtonGroupItem("))
        assertTrue(sheet.contains("OutlinedButton("))
        assertTrue(sheet.contains("Button("))
        assertTrue(settings.contains("ExpressiveSettingsActionSheet("))
        assertFalse(settings.contains("ExpressiveSettingsDialog("))
        assertFalse(settings.contains("AlertDialog("))
        assertTrue(settings.contains("expressiveShapeAlpha(colors.surfaceContainer, 0.50f, 0.34f)"))
    }

    @Test
    fun settingsRoutesDoNotFallBackToFloatingDialogs() {
        val routes = listOf(
            "java/com/anindra/messages/ui/AboutScreen.kt",
            "java/com/anindra/messages/ui/AccessibilityScreen.kt",
            "java/com/anindra/messages/ui/AdvancedSettingsScreen.kt",
            "java/com/anindra/messages/ui/AdvancedSubScreens.kt",
            "java/com/anindra/messages/ui/BlockedKeywordsDialog.kt",
            "java/com/anindra/messages/ui/BlockedNumbersDialog.kt",
            "java/com/anindra/messages/ui/CalendarPickerDialog.kt",
            "java/com/anindra/messages/ui/InboxSettingsScreen.kt",
            "java/com/anindra/messages/ui/RetentionControls.kt",
            "java/com/anindra/messages/ui/ScheduledMessagesScreen.kt",
            "java/com/anindra/messages/ui/SettingsScreen.kt",
            "java/com/anindra/messages/ui/SpamBlockedScreen.kt",
            "java/com/anindra/messages/ui/TrashScreen.kt",
            "java/com/anindra/messages/ui/legacy/LegacyAccessibilityScreen.kt",
            "java/com/anindra/messages/ui/legacy/LegacyAdvancedSettingsScreen.kt",
            "java/com/anindra/messages/ui/legacy/LegacySettingsScreen.kt",
            "java/com/anindra/messages/diagnostics/DiagnosticsDialog.kt"
        )

        routes.forEach { path ->
            val route = source(path)
            assertFalse("$path still uses AlertDialog", route.contains("AlertDialog("))
            assertFalse(
                "$path still builds a floating Dialog",
                route.contains("Dialog(onDismissRequest")
            )
        }
    }

    @Test
    fun backupUsesAStructuredExpressiveSheetAndModernSwitchesUseStateIcons() {
        val settings = source("java/com/anindra/messages/ui/SettingsScreen.kt")
        val backupSheet = source("java/com/anindra/messages/ui/BackupMessagesBottomSheet.kt")
        val expressiveSwitch = source("java/com/anindra/messages/ui/ExpressiveSwitch.kt")
        val contacts = source("java/com/anindra/messages/ui/ContactDetailsScreen.kt")
        val advanced = source("java/com/anindra/messages/ui/AdvancedSubScreens.kt")

        assertTrue(settings.contains("rememberModalBottomSheetState(skipPartiallyExpanded = true)"))
        assertTrue(settings.contains("if (mode == PinDialogMode.SET)"))
        assertTrue(settings.contains("BackupMessagesBottomSheet("))
        assertTrue(backupSheet.contains("ExpressiveSettingsBottomSheet("))
        assertTrue(backupSheet.contains("textAlign = TextAlign.Center"))
        assertTrue(backupSheet.contains("SettingsGroup"))
        assertTrue(backupSheet.contains("GroupedRowCard(position = RowPosition.FIRST)"))
        assertTrue(backupSheet.contains("GroupedRowCard(position = RowPosition.MIDDLE)"))
        assertTrue(backupSheet.contains("GroupedRowCard(position = RowPosition.LAST)"))
        assertTrue(backupSheet.contains("ExpressivePinField("))
        assertTrue(backupSheet.contains("ExpressiveSwitch("))
        assertTrue(backupSheet.contains("ExpressiveSheetActionGroup("))
        assertTrue(backupSheet.contains("cancelSheetAction(onDismissRequest)"))
        assertTrue(expressiveSwitch.contains("thumbContent ="))
        assertTrue(expressiveSwitch.contains("Icons.Rounded.Check"))
        assertTrue(expressiveSwitch.contains("Icons.Rounded.Close"))
        assertTrue(settings.contains("ExpressiveSwitch("))
        assertTrue(contacts.contains("ExpressiveSwitch("))
        assertTrue(advanced.contains("ExpressiveSwitch("))
    }

    @Test
    fun conversationContactsStartChatAndSettingsUseTheGlassSurface() {
        val conversations = source("java/com/anindra/messages/ui/ConversationsScreen.kt")
        val newChat = source("java/com/anindra/messages/ui/NewChatScreen.kt")
        val settings = source("java/com/anindra/messages/ui/SettingsScreen.kt")
        val conversationRow = conversations.substringAfter("internal fun ConversationRow(")
            .substringBefore("private enum class ConversationAction")
        val startChat = conversations.substringAfter("internal fun StartChatFab(")
            .substringBefore("private class UndoEntry")

        assertTrue(conversationRow.contains("TranslucentBackdropSurface("))
        assertTrue(conversationRow.contains("tint = pinnedTint"))
        assertTrue(conversationRow.contains("MaterialTheme.colorScheme.secondaryContainer"))
        assertTrue(conversationRow.contains("MaterialTheme.colorScheme.primaryContainer"))
        assertTrue(conversationRow.contains("MaterialTheme.colorScheme.tertiaryContainer"))
        assertTrue(startChat.contains("TranslucentBackdropSurface("))
        assertTrue(startChat.contains("tint = cs.startChatContainer"))
        assertTrue(newChat.contains("TranslucentBackdropSurface("))
        assertTrue(newChat.contains("tint = MaterialTheme.colorScheme.surfaceContainerLow"))

        val settingsRow = settings.substringAfter("fun SettingsRow(")
            .substringBefore("fun SettingsFooter(")
        assertTrue(settingsRow.contains("TranslucentBackdropSurface("))
        assertTrue(settingsRow.contains("val cardTint = settingsCardTint()"))
        assertTrue(settingsRow.contains("tint = cardTint"))
        assertTrue(settingsRow.contains("blurEnabled = cardBlurEnabled"))
        assertTrue(settingsRow.contains("tintAlpha = cardAlpha"))
        val tintHelper = settings.substringAfter("internal fun settingsCardTint()")
            .substringBefore("/** \"#RRGGBB\"")
        assertTrue(tintHelper.contains("colors.primaryContainer"))
        assertFalse(tintHelper.contains("colors.secondaryContainer"))
        assertFalse(tintHelper.contains("colors.tertiaryContainer"))
        assertTrue(
            tintHelper.contains(
                "lerp(colors.primaryContainer, colors.surfaceContainerLow, 0.18f)"
            )
        )
        assertTrue(settings.contains("fun SettingsCategoryHeader(title: String)"))
        assertTrue(settings.contains("R.string.settings_category_appearance"))
        assertTrue(settings.contains("R.string.settings_category_organization"))
        assertTrue(settings.contains("R.string.settings_category_privacy_security"))
        assertTrue(settings.contains("R.string.settings_category_data"))
        assertTrue(settings.contains("icon: ImageVector? = null"))
        assertTrue(settings.contains("MaterialShapes.Cookie6Sided.toShape()"))
        assertTrue(settings.contains("icon = Icons.Rounded.Palette"))
        assertTrue(settings.contains("icon = Icons.Rounded.Tune"))
        assertTrue(settings.contains("internal fun SettingsExpressiveBackdrop("))
        assertTrue(settings.contains("SettingsExpressiveBackdrop()"))
        assertTrue(settings.contains("SettingsBlurredBackdropSource()"))
        assertTrue(settings.contains("DynamicBackdropLayer.SETTINGS_BLURRED_BACKGROUND"))
        assertTrue(settings.contains("DynamicBackdropLayer.SETTINGS_CARD"))
        assertTrue(settings.contains("blurRadius = 0.dp"))
        val groupedCards = settings.substringAfter("fun GroupedRowCard(")
            .substringBefore("/** Android's own notification prefs")
        assertTrue(groupedCards.contains("tint = settingsCardTint()"))
        assertTrue(groupedCards.contains("blurEnabled = LocalSettingsCardBlurEnabled.current"))
        assertTrue(groupedCards.contains("tintAlpha = LocalSettingsCardAlpha.current"))
        assertFalse(groupedCards.contains("tint = MaterialTheme.colorScheme.surfaceContainerLow"))
        assertTrue(settings.contains("MaterialShapes.Cookie12Sided.toShape()"))
        assertTrue(settings.contains("MaterialShapes.Clover8Leaf.toShape()"))
        assertTrue(settings.contains("MaterialShapes.Sunny.toShape()"))
        assertTrue(settings.contains("MaterialShapes.Gem.toShape()"))
        assertTrue(settings.contains("MaterialShapes.Cookie9Sided.toShape()"))
    }

    @Test
    fun settingsSubPagesShareExpressiveGlassChromeAndCachedCardBlur() {
        val chrome = source("java/com/anindra/messages/ui/ExpressiveSettingsChrome.kt")
        val trash = source("java/com/anindra/messages/ui/TrashScreen.kt")
        val spam = source("java/com/anindra/messages/ui/SpamBlockedScreen.kt")
        val inbox = source("java/com/anindra/messages/ui/InboxSettingsScreen.kt")
        val advanced = source("java/com/anindra/messages/ui/AdvancedSettingsScreen.kt")
        val advancedSubs = source("java/com/anindra/messages/ui/AdvancedSubScreens.kt")
        val accessibility = source("java/com/anindra/messages/ui/AccessibilityScreen.kt")
        val about = source("java/com/anindra/messages/ui/AboutScreen.kt")
        val transfer = source("java/com/anindra/messages/ui/TransferLogScreen.kt")
        val scheduled = source("java/com/anindra/messages/ui/ScheduledMessagesScreen.kt")

        assertTrue(chrome.contains("internal fun ExpressiveSettingsScaffold("))
        assertTrue(chrome.contains("CenterAlignedTopAppBar("))
        assertTrue(chrome.contains("titleContentColor = MaterialTheme.colorScheme.primary"))
        assertTrue(chrome.contains("internal fun ExpressiveSettingsHeaderIconButton("))
        assertTrue(chrome.contains("MaterialShapes.Cookie6Sided.toShape()"))
        assertTrue(chrome.contains("internal fun ExpressiveSettingsEmptyState("))
        assertTrue(chrome.contains("MaterialShapes.Cookie7Sided.toShape()"))
        assertTrue(chrome.contains("val reduceMotion = LocalReduceMotion.current"))
        assertTrue(chrome.contains("SettingsExpressiveBackdrop()"))
        assertTrue(chrome.contains("SettingsBlurredBackdropSource()"))
        assertTrue(chrome.contains("SettingsExpressiveBackdrop(registerAsSource = false)"))
        assertTrue(chrome.contains("DynamicBackdropHost(engineKey = blurEngine)"))
        assertTrue(chrome.contains(".fillMaxSize()\n                        .expressiveSettingsContentSource()"))
        assertTrue(chrome.contains("dynamicBackdropEffect(\n                25.dp,\n                DynamicBackdropLayer.HEADER"))
        assertTrue(chrome.contains("tint = settingsCardTint()"))
        assertTrue(chrome.contains("blurRadius = 0.dp"))
        assertTrue(chrome.contains("backdropLayer = DynamicBackdropLayer.SETTINGS_CARD"))
        assertTrue(chrome.contains("blurEnabled = LocalSettingsCardBlurEnabled.current"))
        assertTrue(chrome.contains("tintAlpha = LocalSettingsCardAlpha.current"))

        listOf(trash, spam, inbox, advanced, advancedSubs, accessibility, about, transfer, scheduled)
            .forEach { screen ->
                assertTrue(screen.contains("ExpressiveSettingsScaffold("))
                assertTrue(
                    screen.contains(") { padding ->\n        DynamicBackdropMotionTracker")
                )
            }
        // Scaffold insets belong to the scroll content, not its viewport: current-page rows must
        // actually travel under the header so its backdrop samples them rather than an empty strip.
        listOf(about, accessibility, advanced, advancedSubs, inbox).forEach { screen ->
            val scrollChain = screen.substringAfter(".fillMaxSize()")
            assertTrue(scrollChain.indexOf(".verticalScroll(") in 0 until scrollChain.indexOf(".padding(padding)"))
        }
        listOf(trash, spam, transfer, scheduled).forEach { screen ->
            assertTrue(screen.contains("contentPadding = padding"))
        }
        assertTrue(trash.contains("ExpressiveSettingsCard("))
        assertTrue(spam.contains("ExpressiveSettingsCard("))
        assertTrue(scheduled.contains("ExpressiveSettingsCard("))
        assertTrue(trash.contains("Icons.Rounded.Delete"))
        assertTrue(trash.contains("Icons.Rounded.ChatBubble"))
        assertTrue(spam.contains("Icons.Rounded.Block"))
        assertTrue(spam.contains("Icons.Rounded.ChatBubble"))
        assertTrue(trash.contains("ExpressiveSettingsEmptyState("))
        assertTrue(spam.contains("ExpressiveSettingsEmptyState("))
        assertTrue(scheduled.contains("ExpressiveSettingsEmptyState("))
        assertTrue(transfer.contains("ExpressiveSettingsEmptyState("))
        assertTrue(trash.contains("ExpressiveSettingsHeaderIconButton("))
        assertTrue(spam.contains("ExpressiveSettingsHeaderIconButton("))
        assertTrue(scheduled.contains("ExpressiveSettingsHeaderIconButton("))
        assertTrue(transfer.contains("ExpressiveSettingsHeaderIconButton("))
    }

    @Test
    fun modernModalSheetsUseTransparentSameFrameBlur() {
        val chrome = source("java/com/anindra/messages/ui/ExpressiveSettingsChrome.kt")
        val inbox = source("java/com/anindra/messages/ui/InboxSettingsScreen.kt")
        val conversations = source("java/com/anindra/messages/ui/ConversationsScreen.kt")
        val chatSheet = source("java/com/anindra/messages/ui/ConversationChatSheet.kt")
        val persistent = source("java/com/anindra/messages/ui/PersistentConversationSheet.kt")

        val sharedSheet = chrome.substringAfter("internal fun ExpressiveSettingsBottomSheet(")
        assertTrue(sharedSheet.contains("containerColor = Color.Transparent"))
        assertTrue(sharedSheet.contains("DynamicBackdropLayer.SHEET"))
        assertTrue(sharedSheet.contains("LocalTranslucentSurfaceAlpha.current"))
        assertTrue(inbox.contains("ExpressiveSettingsBottomSheet("))
        assertFalse(inbox.contains("ModalBottomSheet("))

        listOf(conversations, chatSheet, persistent).forEach { sheetOwner ->
            assertTrue(sheetOwner.contains("DynamicBackdropLayer.SHEET"))
            assertTrue(sheetOwner.contains("Color.Transparent"))
        }
    }
}
