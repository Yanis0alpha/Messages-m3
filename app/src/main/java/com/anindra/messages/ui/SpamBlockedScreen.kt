package com.anindra.messages.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anindra.messages.AppViewModel
import com.anindra.messages.R
import com.anindra.messages.data.BlockedMessage
import com.anindra.messages.data.Conversation
import kotlinx.coroutines.launch

/** Google-Messages-style "Spam & blocked" folder. Two tabs: blocked
 *  conversations (blocked numbers) and blocked messages (keyword blocks). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpamBlockedScreen(
    vm: AppViewModel,
    onBack: () -> Unit,
    onOpenConversation: (Long) -> Unit = {},
    conversationListState: LazyListState = rememberLazyListState(),
    messageListState: LazyListState = rememberLazyListState()
) {
    BackHandler(onBack = onBack)
    val conversations by vm.conversations.collectAsState(initial = emptyList())
    val blockedConversations = remember(conversations) { conversations.filter { it.blocked } }
    val blockedMessages by vm.blockedMessages().collectAsState(initial = emptyList())
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val blockedKeywords = remember(vm.settings.revision) { vm.settings.blockedKeywords }
    val scope = rememberCoroutineScope()
    var showEmptyDialog by remember { mutableStateOf(false) }
    var spamDays by remember(vm.settings.revision) { mutableStateOf(vm.settings.retentionSpamDays) }

    // Same stale-anchor hazard as Trash: emptying a folder must not leave the
    // hoisted state pointing past the end, or a later row is off screen.
    ClampToItemCount(conversationListState, tab == 0, blockedConversations.size)
    ClampToItemCount(messageListState, tab == 1, blockedMessages.size)


    ExpressiveSettingsScaffold(
        title = stringResource(R.string.conversations_spam_blocked),
        onBack = onBack,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        actions = {
            AutoDeleteDurationAction(
                days = spamDays,
                active = vm.settings.retentionEnabled &&
                    (vm.settings.retentionKeywordMessages || vm.settings.retentionBlockedSenders),
                onPick = { vm.settings.retentionSpamDays = it; spamDays = it }
            )
            val canEmpty = if (tab == 0) {
                blockedConversations.isNotEmpty()
            } else {
                blockedMessages.isNotEmpty()
            }
            if (canEmpty) {
                // Icon only, so the label has to live on the icon itself or
                // TalkBack has nothing to announce. Left at its natural size to
                // match the auto-delete clock beside it.
                ExpressiveSettingsHeaderIconButton(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = stringResource(R.string.spam_empty),
                    onClick = { showEmptyDialog = true },
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    ) { padding ->
        DynamicBackdropMotionTracker {
            if (tab == 0) {
                conversationListState.firstVisibleItemIndex to conversationListState.firstVisibleItemScrollOffset
            } else {
                messageListState.firstVisibleItemIndex to messageListState.firstVisibleItemScrollOffset
            }
        }

        val tabRow: @Composable () -> Unit = {
            ExpressiveTabs(
                tabs = listOf(
                    ExpressiveTab(R.string.spam_tab_conversations, Icons.Rounded.Block),
                    ExpressiveTab(R.string.spam_tab_messages, Icons.Rounded.ChatBubble)
                ),
                selected = tab,
                onSelect = { tab = it }
            )
        }
        val activeItemsEmpty = if (tab == 0) {
            blockedConversations.isEmpty()
        } else {
            blockedMessages.isEmpty()
        }
        if (activeItemsEmpty) {
            Column(Modifier.fillMaxSize().padding(padding)) {
                tabRow()
                EmptyFolder(
                    icon = if (tab == 0) Icons.Rounded.Block else Icons.Rounded.ChatBubble,
                    text = stringResource(
                        if (tab == 0) R.string.conversations_spam_blocked_empty
                        else R.string.spam_blocked_messages_empty
                    )
                )
            }
        } else if (tab == 0) {
            ConversationsTab(
                blocked = blockedConversations,
                listState = conversationListState,
                contentPadding = padding,
                header = tabRow,
                onOpenConversation = onOpenConversation,
                onUnblock = { convo ->
                    vm.unblockNumber(convo.address)
                    Toast.makeText(context, context.getString(R.string.chat_number_unblocked), Toast.LENGTH_SHORT).show()
                },
                onDelete = { convo ->
                    vm.deleteBlockedConversation(convo.id, convo.address)
                    Toast.makeText(context, context.getString(R.string.spam_conversation_deleted), Toast.LENGTH_SHORT).show()
                }
            )
        } else {
            MessagesTab(
                messages = blockedMessages,
                listState = messageListState,
                contentPadding = padding,
                header = tabRow,
                restorable = { msg ->
                    SpamRestore.canReturnToChat(msg.body, blockedKeywords)
                },
                onDelete = { msg ->
                    vm.deleteBlockedMessage(msg.id)
                    scope.launch {
                        val result = snackbarHostState.showSnackbar(
                            message = context.getString(R.string.spam_message_deleted),
                            actionLabel = context.getString(R.string.action_undo),
                            duration = SnackbarDuration.Long
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            vm.restoreBlockedMessage(
                                msg.conversationId, msg.body, msg.timestamp, msg.blockedReason
                            )
                        }
                    }
                },
                onRestore = { msg -> vm.returnBlockedMessageToChat(msg.id) }
            )
        }
    }

    if (showEmptyDialog) {
        val count = if (tab == 0) blockedConversations.size else blockedMessages.size
        ExpressiveSettingsActionSheet(
            title = stringResource(R.string.spam_empty),
            supportingText = String.format(
                context.getString(R.string.spam_empty_confirm),
                count
            ),
            onDismissRequest = { showEmptyDialog = false },
            actions = listOf(
                cancelSheetAction { showEmptyDialog = false },
                ExpressiveSheetAction(
                    label = stringResource(R.string.spam_empty),
                    style = ExpressiveSheetActionStyle.DESTRUCTIVE,
                    onClick = {
                        if (tab == 0) {
                            vm.unblockAllNumbers()
                            Toast.makeText(
                                context,
                                context.getString(R.string.spam_conversations_cleared),
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            vm.deleteAllBlockedMessages()
                            Toast.makeText(
                                context,
                                context.getString(R.string.spam_messages_cleared),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        showEmptyDialog = false
                    }
                )
            )
        )
    }

}

@Composable
internal fun ConversationsTab(
    blocked: List<Conversation>,
    listState: LazyListState,
    onOpenConversation: (Long) -> Unit,
    onUnblock: (Conversation) -> Unit,
    onDelete: (Conversation) -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    header: @Composable () -> Unit = {}
) {
    if (blocked.isEmpty()) {
        EmptyFolder(Icons.Rounded.Block, stringResource(R.string.conversations_spam_blocked_empty))
        return
    }
    val context = LocalContext.current
    val now = LocalNowTick.current
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding
    ) {
        item { header() }
        items(blocked, key = { it.id }) { convo ->
            val sender = if (convo.name == convo.address) BidiText.ltr(convo.display) else convo.name
            val blockedLabel = stringResource(R.string.access_blocked)
            ExpressiveSettingsCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        contentDescription = A11y.describe(
                            sender, blockedLabel, formatListTime(convo.timestamp, now, context)
                        )
                        role = Role.Button
                        onClick(label = context.getString(R.string.access_open_conversation)) {
                            onOpenConversation(convo.id)
                            true
                        }
                    }
                    .clickable { onOpenConversation(convo.id) }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PersonAvatar(convo.address)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = sender,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = formatListTime(convo.timestamp, now, context),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                // Same two ideas as everywhere else: undo puts the conversation
                // back in the inbox, X removes it for good.
                IconButton(onClick = { onUnblock(convo) }) {
                    Icon(
                        Icons.Rounded.Undo,
                        contentDescription = stringResource(R.string.chat_unblock),
                        modifier = Modifier.size(22.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = { onDelete(convo) }) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.common_delete),
                        modifier = Modifier.size(22.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
            }
        }
    }
}

@Composable
internal fun MessagesTab(
    messages: List<BlockedMessage>,
    listState: LazyListState,
    restorable: (BlockedMessage) -> Boolean,
    onDelete: (BlockedMessage) -> Unit,
    onRestore: (BlockedMessage) -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    header: @Composable () -> Unit = {}
) {
    if (messages.isEmpty()) {
        EmptyFolder(Icons.Rounded.ChatBubble, stringResource(R.string.spam_blocked_messages_empty))
        return
    }
    val context = LocalContext.current
    val now = LocalNowTick.current
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding
    ) {
        item { header() }
        items(messages, key = { it.id }) { msg ->
            val sender = if (msg.name == msg.address) BidiText.ltr(formatPhoneNumber(msg.address)) else msg.name
            ExpressiveSettingsCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PersonAvatar(msg.address)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = sender,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = msg.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics(mergeDescendants = true) {
                            contentDescription = A11y.describe(sender, msg.body)
                        }
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = formatListTime(msg.timestamp, now, context),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                // X removes the message for good. The undo arrow puts it back in its
                // conversation, which only makes sense once the keyword that caught
                // it is off the block list - otherwise it would just be caught again,
                // so the control stays disabled until then.
                val canRestore = restorable(msg)
                IconButton(onClick = { onRestore(msg) }, enabled = canRestore) {
                    Icon(
                        Icons.Rounded.Undo,
                        contentDescription = stringResource(R.string.action_undo),
                        modifier = Modifier.size(22.dp),
                        tint = if (canRestore) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            IconTint.disabled(
                                MaterialTheme.colorScheme.onSurfaceVariant,
                                isSystemInDarkTheme()
                            )
                        }
                    )
                }
                IconButton(onClick = { onDelete(msg) }) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.common_delete),
                        modifier = Modifier.size(22.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
            }
        }
    }
}

@Composable
internal fun EmptyFolder(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    ExpressiveSettingsEmptyState(
        icon = icon,
        title = text,
        modifier = Modifier.fillMaxSize()
    )
}
