package com.anindra.messages.ui

import androidx.compose.ui.unit.dp
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InboxCategoryButtonGroupTest {
    private val main = generateSequence(File("").absoluteFile) { it.parentFile }
        .map { File(it, "app/src/main") }
        .firstOrNull { it.isDirectory }
        ?: error("app/src/main not found")

    private fun source(path: String) = File(main, path).readText()

    @Test
    fun connectedGroupUsesSmallGapsAndMorphsSelectionToAPill() {
        assertEquals(40.dp, ConnectedButtonGroupLayout.HEIGHT)
        assertEquals(48.dp, ConnectedButtonGroupLayout.MIN_WIDTH)
        assertEquals(2.dp, ConnectedButtonGroupLayout.GAP)
        assertEquals(20.dp, ConnectedButtonGroupLayout.startCorner(0, 4, false))
        assertEquals(8.dp, ConnectedButtonGroupLayout.endCorner(0, 4, false))
        assertEquals(8.dp, ConnectedButtonGroupLayout.startCorner(1, 4, false))
        assertEquals(20.dp, ConnectedButtonGroupLayout.startCorner(1, 4, true))
        assertEquals(20.dp, ConnectedButtonGroupLayout.endCorner(1, 4, true))
        assertEquals(4.dp, ConnectedButtonGroupLayout.startCorner(1, 4, false, pressed = true))
        assertEquals(20.dp, ConnectedButtonGroupLayout.startCorner(0, 4, false, pressed = true))

        val conversations = source("java/com/anindra/messages/ui/ConversationsScreen.kt")
        val group = conversations.substringAfter("internal fun InboxCategoryChips(")
            .substringBefore("internal val InboxCategory.labelRes")
        val button = conversations.substringAfter("internal fun InboxCategoryChip(")
            .substringBefore("internal fun SearchScopeChips(")
        val searchScopes = conversations.substringAfter("internal fun SearchScopeChips(")
            .substringBefore("internal fun StarredHitRow(")

        assertTrue(group.contains("Arrangement.spacedBy(ConnectedButtonGroupLayout.GAP)"))
        assertTrue(group.contains(".selectableGroup()"))
        assertTrue(group.contains("add(null to stringResource(R.string.inbox_category_all))"))
        assertTrue(group.contains("InboxCategory.entries.forEach"))
        assertTrue(group.contains("if (isSelected && category != null) null else category"))
        assertTrue(button.contains("animateDpAsState("))
        assertTrue(button.contains("Surface("))
        assertTrue(button.contains("selected = selected"))
        assertTrue(button.contains("Role.RadioButton"))
        assertTrue(button.contains("colors.secondaryContainer"))
        assertTrue(button.contains("colors.surfaceContainerLow"))
        assertFalse(button.contains("FilterChip("))
        assertFalse(button.contains("BorderStroke("))
        assertFalse(button.contains(".weight("))

        assertTrue(searchScopes.contains("Arrangement.spacedBy(ConnectedButtonGroupLayout.GAP)"))
        assertTrue(searchScopes.contains(".selectableGroup()"))
        assertTrue(searchScopes.contains("SearchScope.entries.forEachIndexed"))
        assertTrue(searchScopes.contains("InboxCategoryChip("))
        assertFalse(searchScopes.contains("FilterChip("))
    }

    @Test
    fun everyModernButtonGroupSharesThePressGrowthAndSiblingYieldMotion() {
        assertEquals(1f, ExpressiveButtonGroupMotion.horizontalScale(0, 2, -1), 0f)
        assertEquals(1.08f, ExpressiveButtonGroupMotion.horizontalScale(1, 2, 1), 0f)
        assertEquals(0.92f, ExpressiveButtonGroupMotion.horizontalScale(0, 2, 1), 0.0001f)
        assertEquals(0.96f, ExpressiveButtonGroupMotion.horizontalScale(0, 3, 1), 0.0001f)
        assertEquals(1f, ExpressiveButtonGroupMotion.pivotFraction(1, 2, 1), 0f)
        assertEquals(0f, ExpressiveButtonGroupMotion.pivotFraction(0, 2, 1), 0f)
        assertEquals(0f, ExpressiveButtonGroupMotion.pivotFraction(0, 2, 0), 0f)
        assertEquals(1f, ExpressiveButtonGroupMotion.pivotFraction(1, 2, 0), 0f)

        val shared = source("java/com/anindra/messages/ui/ConnectedButtonGroup.kt")
        val conversations = source("java/com/anindra/messages/ui/ConversationsScreen.kt")
        val chat = source("java/com/anindra/messages/ui/ChatScreen.kt")
        val persistent = source("java/com/anindra/messages/ui/PersistentConversationSheet.kt")
        val backup = source("java/com/anindra/messages/ui/BackupMessagesBottomSheet.kt")
        val sheetActions = source("java/com/anindra/messages/ui/ExpressiveSettingsActionSheet.kt")
        val inbox = source("java/com/anindra/messages/ui/InboxSettingsScreen.kt")
        val contacts = source("java/com/anindra/messages/ui/ContactDetailsScreen.kt")

        assertTrue(shared.contains("internal fun Modifier.expressiveButtonGroupItem("))
        assertTrue(shared.contains("animateFloatAsState("))
        assertTrue(shared.contains("motionSpring(reduceMotion)"))
        assertTrue(shared.contains("scaleX = horizontalScale"))
        assertTrue(shared.contains("transformOrigin = TransformOrigin("))
        assertTrue(shared.contains("fun pivotFraction("))
        listOf(conversations, chat, persistent, sheetActions, inbox, contacts).forEach { screen ->
            assertTrue(screen.contains("expressiveButtonGroupItem("))
        }
        assertTrue(backup.contains("ExpressiveSheetActionGroup("))
        assertTrue(chat.contains("leadingInteraction.collectIsPressedAsState()"))
        assertTrue(chat.contains("trailingInteraction.collectIsPressedAsState()"))
        assertTrue(inbox.contains("interactionSource = interactionSource"))
    }

    @Test
    fun emptyMessagesUsesAnAnimatedExpressiveMaterialState() {
        val conversations = source("java/com/anindra/messages/ui/ConversationsScreen.kt")
        assertTrue(conversations.contains("!showArchived && !searching && scoped.isEmpty()"))
        assertTrue(conversations.contains("MessagesEmptyState("))
        assertTrue(conversations.contains("MaterialShapes.Cookie9Sided.toShape()"))
        assertTrue(conversations.contains("Icons.Rounded.ChatBubble"))
        assertTrue(conversations.contains("R.string.conversations_messages_empty"))
        assertTrue(conversations.contains("val reduceMotion = LocalReduceMotion.current"))
        assertTrue(conversations.contains("if (reduceMotion)"))
    }

    @Test
    fun emptyArchiveUsesAnExpressiveMaterialState() {
        val conversations = source("java/com/anindra/messages/ui/ConversationsScreen.kt")
        assertTrue(conversations.contains("showArchived && !searching && scoped.isEmpty()"))
        assertTrue(conversations.contains("ArchivedEmptyState("))
        assertTrue(conversations.contains("MaterialShapes.Cookie7Sided.toShape()"))
        assertTrue(conversations.contains("Icons.Rounded.Archive"))
        assertTrue(conversations.contains("R.string.conversations_archived_empty"))
    }
}
