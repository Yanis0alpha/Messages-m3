package com.anindra.messages.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.repeatOnLifecycle
import com.anindra.messages.ui.theme.LocalReduceMotion
import com.anindra.messages.ui.theme.Motion
import com.anindra.messages.ui.theme.motionSpring
import com.anindra.messages.ui.theme.motionTween
import com.anindra.messages.ui.theme.startChatContainer
import com.anindra.messages.ui.theme.startChatContent
import com.anindra.messages.AppViewModel
import com.anindra.messages.R
import com.anindra.messages.hideUrls
import com.anindra.messages.data.Conversation
import com.anindra.messages.data.InboxCategory
import com.anindra.messages.data.StarredMessage
import com.anindra.messages.data.ConversationList
import com.anindra.messages.data.SwipeAction
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlin.math.abs

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ConversationsScreen(
    vm: AppViewModel,
    onOpenConversation: (Long, String) -> Unit,
    onNewChat: () -> Unit,
    selectedDestination: TopLevelDestination,
    onDestinationSelected: (TopLevelDestination) -> Unit,
    settingsScrollState: ScrollState = rememberScrollState(),
    onOpenSettingsTrash: () -> Unit = {},
    onOpenSettingsAdvanced: () -> Unit = {},
    onOpenSettingsSpamBlocked: () -> Unit = {},
    onOpenSettingsInbox: () -> Unit = {},
    onOpenSettingsScheduled: () -> Unit = {},
    onOpenSettingsAbout: () -> Unit = {},
    showNavigationBar: Boolean = true,
    bottomControlsClearance: Dp = TopLevelNavigationBarClearance,
    applyNavigationBarsPadding: Boolean = true,
    /**
     * The list is composed behind the chat even while the chat is showing, so
     * its Back handler would otherwise answer a bubble's Back (and swallow it)
     * when the chat has handed that decision to the platform (#441).
     */
    backHandled: Boolean = true
) {
    val reduceMotion = LocalReduceMotion.current
    var displayedDestination by remember { mutableStateOf(selectedDestination) }
    val topLevelContentScale = remember { Animatable(1f) }
    LaunchedEffect(selectedDestination, reduceMotion) {
        if (selectedDestination == displayedDestination) {
            topLevelContentScale.snapTo(1f)
        } else if (reduceMotion) {
            displayedDestination = selectedDestination
            topLevelContentScale.snapTo(1f)
        } else {
            // Keep the Material backdrop visible while the current destination
            // zooms away. Swap at the smallest point, then grow the new page in.
            topLevelContentScale.animateTo(
                targetValue = TopLevelDestinationTransition.MIN_SCALE,
                animationSpec = tween(
                    durationMillis = TopLevelDestinationTransition.OUTGOING_DURATION_MS
                )
            )
            displayedDestination = selectedDestination
            topLevelContentScale.snapTo(TopLevelDestinationTransition.MIN_SCALE)
            topLevelContentScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = TopLevelDestinationTransition.INCOMING_DURATION_MS
                )
            )
        }
    }
    val conversations by remember(vm) { vm.conversations }.collectAsState(initial = emptyList())
    val scheduledAll by vm.scheduledMessages().collectAsState(initial = emptyList())
    val scheduledPreview = remember(scheduledAll) {
        scheduledAll
            .sortedBy { it.timestamp }
            .associate { it.conversationId to it.body }
    }
    val contacts by remember(vm) { vm.contacts }.collectAsState(initial = emptyList())
    val workNums = remember(contacts) {
        contacts.filter { it.workProfile }.map { phoneKey(it.number) }.toSet()
    }
    // Recreated on empty→loaded so the list opens at the top (no restored offset, no anchor jump).
    val listState = remember(conversations.isNotEmpty()) { LazyListState(0, 0) }
    DynamicBackdropMotionTracker { topLevelContentScale.value }
    DynamicBackdropMotionTracker {
        listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
    }
    // GM behavior: the stringResource(R.string.access_start_chat) pill collapses to an icon-only FAB as soon as
    // the list scrolls away from the top, and re-expands when it returns.
    val fabExpanded = remember(listState) {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
        }
    }.value
    // Past a screen or two of rows, a shortcut back to the top earns its place.
    val backToTop = remember(listState) {
        derivedStateOf { BackToTop.visible(listState.firstVisibleItemIndex) }
    }.value
    val scope = rememberCoroutineScope()
    var surfacedUnread by remember { mutableStateOf<Map<Long, Int>>(emptyMap()) }
    var userScrolledAway by remember { mutableStateOf(false) }
    var unreadSeeded by remember { mutableStateOf(false) }
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var searchScope by remember { mutableStateOf(SearchScope.All) }
    val showArchived = displayedDestination == TopLevelDestination.ARCHIVED
    val showSettings = displayedDestination == TopLevelDestination.SETTINGS
    val requestedArchived = selectedDestination == TopLevelDestination.ARCHIVED
    val requestedSettings = selectedDestination == TopLevelDestination.SETTINGS
    var settingsQuery by rememberSaveable { mutableStateOf("") }
    var settingsSearchFocused by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val translucentSurfaceAlpha = LocalTranslucentSurfaceAlpha.current
    val syncDone by vm.initialSyncDone.collectAsState()
    val syncProgress by vm.initialSyncProgress.collectAsState()
    // live SMS access state (re-checked on resume)
    var readSmsAllowed by remember {
        mutableStateOf(
            context.checkSelfPermission(Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED
        )
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ ->
            readSmsAllowed =
                context.checkSelfPermission(Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    // Relative list timestamps ("Now", "5 min") must age while the screen is
    // visible; tick every 30s (and immediately on resume) to recompose them.
    var nowTick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            nowTick = System.currentTimeMillis()
            while (true) {
                kotlinx.coroutines.delay(30_000L)
                nowTick = System.currentTimeMillis()
            }
        }
    }
    val readSmsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        readSmsAllowed = granted
        if (granted) vm.requeryFromSystem()
    }
    var minSkeletonShown by rememberSaveable {
        mutableStateOf(vm.hasLoadedOnce || vm.settings.firstImportDone)
    }
    // skeleton stays while importing; denied SMS access ends it (panel takes over)
    // "First import done" is persisted, so an update that re-imports (or a
    // migration that rewrites threads) still starts with it true: trusting the
    // flag alone skipped the skeleton and left a blank list on screen while the
    // work ran. A sync in flight keeps the skeleton and its progress bar.
    // The list shows the moment there is anything to show. The skeleton is for
    // an inbox that is still being filled for the first time — not for the
    // background re-sync every launch runs, which used to hold a full inbox
    // behind a skeleton for as long as the import took.
    val loaded = minSkeletonShown &&
        (conversations.isNotEmpty() || !readSmsAllowed || (syncDone && syncProgress == null))
    var sheetConvoId by remember { mutableLongStateOf(-1L) }
    val sheetConvo = conversations.find { it.id == sheetConvoId }
    // #340: long-press starts a multi-conversation selection so several threads
    // can be deleted in one go, like the message-level selection inside a chat.
    var selectedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    val selectionActive = ConversationSelection.isActive(selectedIds)
    var permanentDeleteTarget by remember { mutableStateOf<Conversation?>(null) }
    // Recompute row-level settings whenever any setting changes (SettingsStore is a
    // singleton, so keying on the object would freeze these at first composition).
    val settingsRevision by vm.settings.revision.collectAsState()
    val leftSwipe = vm.settings.swipeLeftAction != SwipeAction.OFF
    val rightSwipe = vm.settings.swipeRightAction != SwipeAction.OFF
    val rowSettings = remember(settingsRevision) {
        RowSettings(
            pinnedEnabled = vm.settings.pinnedEnabled,
            archivingEnabled = vm.settings.archivingEnabled,
            blockingEnabled = vm.settings.blockingEnabled,
            swipeEnabled = leftSwipe || rightSwipe,
            swipeLeftAction = vm.settings.swipeLeftAction,
            swipeRightAction = vm.settings.swipeRightAction,
            hideLinks = vm.settings.hideLinks
        )
    }

    LaunchedEffect(Unit) {
        if (!minSkeletonShown) {
            kotlinx.coroutines.delay(400)
            minSkeletonShown = true
        }
    }
    LaunchedEffect(loaded) {
        if (loaded && !vm.hasLoadedOnce) vm.hasLoadedOnce = true
    }
    // Only a real scroll gesture counts; idle anchor shifts must not flip this.
    LaunchedEffect(listState) {
        snapshotFlow {
            Triple(
                listState.isScrollInProgress,
                listState.firstVisibleItemIndex,
                listState.firstVisibleItemScrollOffset
            )
        }.collect { (scrolling, index, offset) ->
            if (scrolling) userScrolledAway = !(index == 0 && offset == 0)
        }
    }
    BackHandler(enabled = backHandled && (showSettings || requestedSettings)) {
        if (settingsSearchFocused || settingsQuery.isNotBlank()) {
            settingsQuery = ""
            settingsSearchFocused = false
            focusManager.clearFocus()
        } else {
            onDestinationSelected(TopLevelDestination.MESSAGES)
        }
    }
    val conversationBackEnabled = backHandled && !showSettings && !requestedSettings
    BackHandler(enabled = conversationBackEnabled && selectionActive) {
        selectedIds = emptySet()
    }
    BackHandler(enabled = conversationBackEnabled && !selectionActive && searching) {
        searching = false
        query = ""
        searchScope = SearchScope.All
        focusManager.clearFocus()
    }
    BackHandler(
        enabled = conversationBackEnabled && !selectionActive && !searching && showArchived
    ) {
        onDestinationSelected(TopLevelDestination.MESSAGES)
    }
    // One Back from the inbox closes the app: no "press again to exit", which
    // only ever made the first press look like it did nothing.
    BackHandler(
        enabled = conversationBackEnabled && !selectionActive && !searching && !showArchived
    ) {
        (context as? Activity)?.finish()
    }

    // #374: one snackbar, LIFO. Queuing showSnackbar per swipe showed the oldest
    // action's Undo and restored the wrong chat; only the newest entry is shown,
    // and closing the snackbar closes the whole undo window.
    val undoStack = remember { UndoStack<UndoEntry>() }
    val undoRequests = remember { Channel<Unit>(Channel.CONFLATED) }
    val undoLabel = context.getString(R.string.action_undo)
    LaunchedEffect(undoRequests) {
        var showing: Job? = null
        while (true) {
            undoRequests.receive()
            showing?.cancelAndJoin()
            val entry = undoStack.peek() ?: continue
            showing = launch {
                val result = snackbarHostState.showSnackbar(
                    message = entry.message,
                    actionLabel = undoLabel,
                    duration = SnackbarDuration.Long
                )
                if (result == SnackbarResult.ActionPerformed) {
                    undoStack.pop()
                    entry.undo()
                    // Reveal the next entry so repeated Undo keeps walking back.
                    undoRequests.trySend(Unit)
                } else {
                    undoStack.clear()
                }
            }
        }
    }

    fun showUndo(message: String, undo: () -> Unit) {
        undoStack.push(UndoEntry(message, undo))
        undoRequests.trySend(Unit)
    }

    fun moveToTrash(convo: Conversation) {
        if (vm.settings.permanentDeleteEnabled) {
            if (vm.settings.permanentDeleteWarn) {
                permanentDeleteTarget = convo
            } else {
                vm.deleteConversation(convo.id)
            }
            return
        }
        vm.deleteConversation(convo.id)
        showUndo(context.getString(R.string.convo_moved_to_trash)) { vm.restoreFromTrash(convo.id) }
    }

    fun archiveWithUndo(convo: Conversation) {
        vm.archiveConversation(convo.id)
        showUndo(context.getString(R.string.convo_archived)) { vm.unarchiveConversation(convo.id) }
    }

    fun markReadWithUndo(convo: Conversation) {
        val wasUnread = convo.unreadCount > 0
        if (wasUnread) vm.markRead(convo.id) else vm.markUnread(convo.id)
        showUndo(
            context.getString(if (wasUnread) R.string.convo_marked_read else R.string.convo_marked_unread)
        ) { vm.setRead(convo.id, !wasUnread) }
    }

    fun pinWithUndo(convo: Conversation) {
        val wasPinned = convo.pinned
        if (wasPinned) vm.unpin(convo.id) else vm.togglePin(convo.id)
        showUndo(
            context.getString(if (wasPinned) R.string.convo_unpinned else R.string.convo_pinned)
        ) { vm.setPinned(convo.id, !wasPinned) }
    }

    fun blockWithUndo(convo: Conversation) {
        vm.blockNumber(convo.address)
        showUndo(context.getString(R.string.convo_blocked)) { vm.unblockNumber(convo.address) }
    }

    val unreadAtTop = vm.settings.unreadAtTopEnabled

    val resolved = rememberSearchQueryFilters(query, vm.settings.calendarSystem)

    val starredHits by remember(resolved, rowSettings.hideLinks) {
        vm.starredMessages(resolved.text, rowSettings.hideLinks, resolved.messageFilters)
    }.collectAsState(initial = emptyList())

    val messageMatchIds = rememberMessageMatchIds(vm, resolved)

    val displayed = rememberSearchResults(
        conversations, showArchived, resolved, unreadAtTop, rowSettings.hideLinks, messageMatchIds
    )

    // A thread is classified once, when the list first sees it, and stored; the
    // tab only ever filters what is already there.
    LaunchedEffect(conversations) { vm.classifyInboxCategories(conversations) }
    val categorized = vm.inboxCategory?.let { tab -> displayed.filter { it.category == tab.key } }
        ?: displayed
    // The conversation-list scopes narrow `displayed`; Starred swaps the list
    // for message rows entirely (see the list branch below). Contacts looks at
    // who the chat is with, Messages at what was said. A `from:` filter has
    // already narrowed `displayed` itself, so the scopes only add their own
    // rule on top of it.
    val scoped = when {
        !searching -> categorized
        searchScope == SearchScope.Unread -> displayed.filter { it.unreadCount > 0 }
        searchScope == SearchScope.Contacts -> displayed.filter {
            it.name.contains(resolved.text, ignoreCase = true) ||
                it.address.contains(resolved.text, ignoreCase = true) ||
                it.display.contains(resolved.text, ignoreCase = true)
        }
        searchScope == SearchScope.Messages -> displayed.filter {
            val snippet = if (rowSettings.hideLinks) hideUrls(it.snippet) else it.snippet
            snippet.contains(resolved.text, ignoreCase = true) || it.id in messageMatchIds
        }
        else -> displayed
    }

    // Reveal a new unread only while the user is still at the top.
    LaunchedEffect(displayed) {
        if (showArchived || query.isNotBlank()) {
            surfacedUnread = displayed.associate { it.id to it.unreadCount }
            unreadSeeded = true
            return@LaunchedEffect
        }
        // Seed on the first real emission; the empty one is just the initial query.
        if (displayed.isEmpty()) return@LaunchedEffect
        val prev = surfacedUnread
        val increased = ConversationList.newlyUnread(displayed, prev)
        surfacedUnread = displayed.associate { it.id to it.unreadCount }
        if (unreadSeeded && increased != null && !userScrolledAway) {
            val idx = displayed.indexOfFirst { it.id == increased.id }
            if (idx >= 0) listState.scrollToItem(idx)
        }
        unreadSeeded = true
    }

    fun toggleSelection(convo: Conversation) {
        selectedIds = ConversationSelection.toggle(selectedIds, convo.id)
    }

    /** Bulk delete is always recoverable: it moves to Trash with one undo for
     *  the whole batch. Permanent deletion stays a per-conversation choice,
     *  because its confirmation dialog names the single thread it will erase. */
    fun trashSelection() {
        val ids = ConversationSelection.trashTargets(selectedIds, displayed.map { it.id })
        if (ids.isEmpty()) return
        selectedIds = emptySet()
        ids.forEach { vm.deleteConversation(it) }
        showUndo(context.getString(R.string.convo_moved_to_trash_count, ids.size)) {
            ids.forEach { vm.restoreFromTrash(it) }
        }
    }

    fun archiveSelection() {
        val ids = ConversationSelection.trashTargets(selectedIds, displayed.map { it.id })
        if (ids.isEmpty()) return
        selectedIds = emptySet()
        ids.forEach { vm.archiveConversation(it) }
        showUndo(context.getString(R.string.convo_archived_count, ids.size)) {
            ids.forEach { vm.unarchiveConversation(it) }
        }
    }

    // A search, an archive-view switch or a delete can remove rows from under
    // the selection; the bar must only ever count rows that exist on screen.
    LaunchedEffect(displayed) {
        if (selectionActive) {
            selectedIds = ConversationSelection.prune(selectedIds, displayed.map { it.id })
        }
    }

    val revealAtPx = with(LocalDensity.current) { 72.dp.toPx() }
    // A downward drag the list has nothing left to consume means it is already
    // at the top: that is the pull that reveals the tabs.
    val pullToReveal = remember(vm, revealAtPx) {
        object : NestedScrollConnection {
            private var pulled = 0f
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (source != NestedScrollSource.UserInput || vm.inboxCategoriesRevealed) {
                    return Offset.Zero
                }
                if (available.y <= 0f) {
                    pulled = 0f
                    return Offset.Zero
                }
                pulled += available.y
                if (pulled >= revealAtPx) {
                    pulled = 0f
                    vm.inboxCategoriesRevealed = true
                }
                return Offset.Zero
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        // One persistent expressive background for all three destinations. Its hidden blurred
        // copy is kept warm across tab changes, while this final crisp copy stays visible.
        HomeShapeBackdrop()
        SettingsBlurredBackdropSource()
        HomeShapeBackdrop(registerAsSource = false)
        if (showSettings) {
            SettingsScreen(
                vm = vm,
                onBack = { onDestinationSelected(TopLevelDestination.MESSAGES) },
                onOpenTrash = onOpenSettingsTrash,
                onOpenAdvanced = onOpenSettingsAdvanced,
                onOpenSpamBlocked = onOpenSettingsSpamBlocked,
                onOpenInbox = onOpenSettingsInbox,
                onOpenScheduled = onOpenSettingsScheduled,
                onOpenAbout = onOpenSettingsAbout,
                scrollState = settingsScrollState,
                bottomOverlayClearance = bottomControlsClearance,
                modifier = Modifier.graphicsLayer {
                    scaleX = topLevelContentScale.value
                    scaleY = topLevelContentScale.value
                },
                embeddedTopLevel = true,
                externalQuery = settingsQuery,
                onExternalQueryChange = { settingsQuery = it },
                externalSearchFocused = settingsSearchFocused,
                onExternalSearchFocusChanged = { settingsSearchFocused = it }
            )
        } else {
        Scaffold(
            modifier = Modifier.graphicsLayer {
                scaleX = topLevelContentScale.value
                scaleY = topLevelContentScale.value
            },
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showNavigationBar) {
                    Spacer(
                        Modifier
                            .fillMaxWidth()
                            .then(
                                if (applyNavigationBarsPadding) {
                                    Modifier.navigationBarsPadding()
                                } else {
                                    Modifier
                                }
                            )
                            .height(bottomControlsClearance)
                    )
                }
            },
            floatingActionButton = {
                if (!showArchived) {
                    StartChatFab(expanded = fabExpanded, onClick = onNewChat)
                }
            }
        ) { padding ->
            Column(
                Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .dynamicBackdropSource(
                        DynamicBackdropLayer.CONTENT,
                        followMotion = true
                    )
                    .nestedScroll(pullToReveal)
            ) {

            // The dock is drawn outside the zooming Scaffold below. This
            // spacer keeps list content clear of it without scaling the header.
            Spacer(Modifier.height(TopLevelHeaderDockLayout.HEIGHT))

            // Part of the same frame as the header swap on purpose: growing it
            // in afterwards moved the whole list a second time, which read as
            // the screen jumping twice on the way into search.
            if (searching) {
                SearchScopeChips(
                    selected = searchScope,
                    onSelect = { searchScope = it }
                )
                // What the query was understood to filter by, removable with a
                // tap; a plain query draws nothing here.
                SearchFilterChips(resolved) { kind ->
                    query = resolved.parsed.without(kind)
                }
            }

            // Hidden until the list is pulled down: the tabs are a thing you
            // ask for, and the state lives in the view model, so it survives a
            // trip to a chat or settings and is gone after a restart.
            AnimatedVisibility(
                visible = vm.inboxCategoriesRevealed && !searching && !showArchived
            ) {
                InboxCategoryChips(
                    selected = vm.inboxCategory,
                    onSelect = { vm.inboxCategory = it }
                )
            }

            syncProgress?.let { progress ->
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = context.getString(R.string.access_loading_messages) },
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            }

            // Swapped, not cross-faded: this surface holds the whole list, and
            // fading it draws every row twice at partial alpha — which reads as
            // the list blinking when the skeleton is replaced or a chat is
            // closed back into it.
            if (!loaded) {
                ProvideShimmer {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(
                            horizontal = SegmentedListLayout.HORIZONTAL_PADDING,
                            vertical = SegmentedListLayout.VERTICAL_PADDING
                        ),
                        verticalArrangement = Arrangement.spacedBy(
                            SegmentedListLayout.ITEM_GAP
                        )
                    ) {
                        items(8, key = { "skeleton_$it" }) { index ->
                            SkeletonConversationRow(
                                position = segmentedListPosition(index, 8)
                            )
                        }
                        item(key = "spacer") { Spacer(Modifier.height(96.dp)) }
                    }
                }
            } else if (!readSmsAllowed && conversations.isEmpty()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    OwnerAvatar(
                        size = 72.dp,
                        backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.height(20.dp))
                    Text(
                        stringResource(R.string.conversations_allow_sms_access),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.conversations_sms_permission),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(onClick = { readSmsPermissionLauncher.launch(Manifest.permission.READ_SMS) }) {
                        Text(stringResource(R.string.conversations_allow_access))
                    }
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = { vm.requeryFromSystem() }) {
                        Text(stringResource(R.string.conversations_retry_loading))
                    }
                    TextButton(onClick = {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:${context.packageName}")
                            )
                        )
                    }) {
                        Text(stringResource(R.string.conversations_open_settings))
                    }
                }
            } else {
                if (searching && searchScope == SearchScope.Starred) {
                    if (starredHits.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                stringResource(R.string.starred_empty),
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                stringResource(R.string.starred_empty_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(
                                horizontal = SegmentedListLayout.HORIZONTAL_PADDING,
                                vertical = SegmentedListLayout.VERTICAL_PADDING
                            ),
                            verticalArrangement = Arrangement.spacedBy(
                                SegmentedListLayout.ITEM_GAP
                            )
                        ) {
                            itemsIndexed(
                                starredHits,
                                key = { _, hit -> "star_${hit.messageId}" }
                            ) { index, hit ->
                                StarredHitRow(
                                    hit = hit,
                                    now = nowTick,
                                    position = segmentedListPosition(index, starredHits.size),
                                    onClick = { onOpenConversation(hit.conversationId, hit.body) }
                                )
                            }
                            item(key = "spacer") { Spacer(Modifier.height(96.dp)) }
                        }
                    }
                } else CompositionLocalProvider(
                    LocalNowTick provides nowTick,
                    LocalScheduledPreview provides scheduledPreview
                ) {
                    if (searching && scoped.isEmpty() &&
                        searchScope != SearchScope.Starred
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                stringResource(
                                    if (searchScope == SearchScope.Unread) {
                                        R.string.search_scope_unread_empty
                                    } else {
                                        R.string.search_scope_no_results
                                    }
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else if (showArchived && !searching && scoped.isEmpty()) {
                        ArchivedEmptyState(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )
                    } else if (!showArchived && !searching && scoped.isEmpty()) {
                        MessagesEmptyState(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(
                                horizontal = SegmentedListLayout.HORIZONTAL_PADDING,
                                vertical = SegmentedListLayout.VERTICAL_PADDING
                            ),
                            verticalArrangement = Arrangement.spacedBy(
                                SegmentedListLayout.ITEM_GAP
                            )
                        ) {
                            itemsIndexed(scoped, key = { _, convo -> convo.id }) { index, convo ->
                                SwipeableConversationItem(
                                    context,
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = motionTween(
                                            reduceMotion = reduceMotion,
                                            durationMs = Motion.DURATION_SHORT4
                                        ),
                                        placementSpec = motionSpring(reduceMotion),
                                        fadeOutSpec = motionTween(
                                            reduceMotion = reduceMotion,
                                            durationMs = Motion.DURATION_SHORT4
                                        )
                                    ),
                                    settings = rowSettings,
                                    swipeEnabled = rowSettings.swipeEnabled && !showArchived && !selectionActive,
                                    convo = convo,
                                    workProfile = workNums.contains(phoneKey(convo.address)),
                                    showArchived = showArchived,
                                    position = segmentedListPosition(index, scoped.size),
                                    selected = convo.id in selectedIds,
                                    selectionMode = selectionActive,
                                    onClick = {
                                        if (selectionActive) {
                                            toggleSelection(convo)
                                        } else {
                                            onOpenConversation(
                                                convo.id,
                                                if (searching) ConversationList.handoffQuery(convo, query) else ""
                                            )
                                        }
                                    },
                                    onDelete = { moveToTrash(convo) },
                                    onArchive = { archiveWithUndo(convo) },
                                    onToggleRead = { markReadWithUndo(convo) },
                                    onTogglePin = { pinWithUndo(convo) },
                                    onBlock = { blockWithUndo(convo) },
                                    onLongClick = { sheetConvoId = convo.id }
                                )
                            }
                            item(key = "spacer") { Spacer(Modifier.height(96.dp)) }
                        }
                    }
                }
            }
        }
    }
        }

        TopLevelHeaderDock(
            title = stringResource(
                when {
                    requestedSettings -> R.string.navigation_settings
                    requestedArchived -> R.string.conversations_archived
                    else -> R.string.conversations_messages
                }
            ),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(1f)
        ) {
            if (requestedSettings) {
                TopLevelDockSearchField(
                    query = settingsQuery,
                    onQueryChange = { settingsQuery = it },
                    placeholder = stringResource(R.string.settings_search_hint),
                    onFocusChanged = { settingsSearchFocused = it },
                    onClear = {
                        settingsQuery = ""
                        settingsSearchFocused = false
                        focusManager.clearFocus()
                    }
                )
            } else if (selectionActive) {
                ConversationSelectionBar(
                    selectedCount = selectedIds.size,
                    archivingEnabled = rowSettings.archivingEnabled,
                    onClear = { selectedIds = emptySet() },
                    onDelete = { trashSelection() },
                    onArchive = { archiveSelection() },
                    onSelectAll = {
                        selectedIds = ConversationSelection.selectAll(displayed.map { it.id })
                    }
                )
            } else {
                TopLevelDockSearchField(
                    query = query,
                    onQueryChange = {
                        query = it
                        searching = true
                    },
                    placeholder = stringResource(
                        if (requestedArchived) {
                            R.string.conversations_archived_search
                        } else {
                            R.string.conversations_search
                        }
                    ),
                    onFocusChanged = { focused ->
                        if (focused) searching = true
                    },
                    onClear = {
                        query = ""
                        searching = false
                        searchScope = SearchScope.All
                        focusManager.clearFocus()
                    }
                )
            }
        }

    // Middle of the bottom edge, over the list: the FAB slot would place it at
    // the end and pad it, which is not the middle of the screen.
    AnimatedVisibility(
        visible = backToTop && !showArchived && !showSettings,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .then(
                if (applyNavigationBarsPadding) {
                    Modifier.navigationBarsPadding()
                } else {
                    Modifier
                }
            )
            .padding(bottom = bottomControlsClearance)
    ) {
        BackToTopFab(onClick = { scope.launch { listState.animateScrollToItem(0) } })
    }
    }

    if (sheetConvo != null) {
        val sheetActions = buildList {
            if (showArchived) {
                add(
                    ConversationSheetAction(
                        Icons.Rounded.Archive,
                        stringResource(R.string.sheet_unarchive),
                        MaterialTheme.colorScheme.primary
                    ) {
                        sheetConvoId = -1L
                        vm.unarchiveConversation(sheetConvo.id)
                    }
                )
            } else {
                if (rowSettings.pinnedEnabled) {
                    add(
                        ConversationSheetAction(
                            Icons.Rounded.PushPin,
                            if (sheetConvo.pinned) {
                                stringResource(R.string.sheet_unpin)
                            } else {
                                stringResource(R.string.sheet_pin)
                            },
                            MaterialTheme.colorScheme.primary
                        ) {
                            sheetConvoId = -1L
                            vm.togglePin(sheetConvo.id)
                        }
                    )
                }
                if (rowSettings.archivingEnabled) {
                    add(
                        ConversationSheetAction(
                            Icons.Rounded.Archive,
                            stringResource(R.string.sheet_archive),
                            MaterialTheme.colorScheme.primary
                        ) {
                            sheetConvoId = -1L
                            archiveWithUndo(sheetConvo)
                        }
                    )
                }
                add(
                    ConversationSheetAction(
                        Icons.Rounded.SelectAll,
                        stringResource(R.string.sheet_multi_select),
                        MaterialTheme.colorScheme.primary
                    ) {
                        sheetConvoId = -1L
                        selectedIds = setOf(sheetConvo.id)
                    }
                )
                add(
                    ConversationSheetAction(
                        Icons.Rounded.Delete,
                        stringResource(R.string.sheet_delete),
                        MaterialTheme.colorScheme.error
                    ) {
                        sheetConvoId = -1L
                        moveToTrash(sheetConvo)
                    }
                )
                if (rowSettings.blockingEnabled) {
                    add(
                        ConversationSheetAction(
                            Icons.Rounded.Block,
                            stringResource(R.string.sheet_block),
                            MaterialTheme.colorScheme.error
                        ) {
                            sheetConvoId = -1L
                            vm.blockNumber(sheetConvo.address)
                        }
                    )
                }
            }
        }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        DynamicBackdropMotionTracker {
            runCatching { sheetState.requireOffset() }.getOrNull()
        }
        val actionSheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ModalBottomSheet(
            onDismissRequest = { sheetConvoId = -1L },
            sheetState = sheetState,
            containerColor = Color.Transparent,
            scrimColor = MaterialTheme.colorScheme.scrim.copy(
                alpha = ChatSheetLayout.SCRIM_ALPHA
            ),
            shape = actionSheetShape,
            dragHandle = null
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(actionSheetShape)
                    .dynamicBackdropEffect(
                        25.dp,
                        DynamicBackdropLayer.SHEET,
                        followMotion = true,
                        shape = actionSheetShape
                    )
            ) {
                Box(
                    Modifier
                        .matchParentSize()
                        .background(
                            MaterialTheme.colorScheme.surface.copy(
                                alpha = translucentSurfaceAlpha
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(ChatSheetLayout.DRAG_HANDLE_HEIGHT),
                        contentAlignment = Alignment.Center
                    ) {
                        BottomSheetDefaults.DragHandle()
                    }
                    Text(
                        text = if (sheetConvo.name == sheetConvo.address) {
                            BidiText.ltr(sheetConvo.display)
                        } else {
                            sheetConvo.name
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Column(
                        modifier = Modifier.padding(
                            horizontal = SegmentedListLayout.HORIZONTAL_PADDING
                        ),
                        verticalArrangement = Arrangement.spacedBy(
                            SegmentedListLayout.ITEM_GAP
                        )
                    ) {
                        sheetActions.forEachIndexed { index, action ->
                            SheetActionRow(
                                icon = action.icon,
                                label = action.label,
                                tint = action.tint,
                                position = segmentedListPosition(index, sheetActions.size),
                                onClick = action.onClick
                            )
                        }
                    }
                }
            }
        }
    }

    permanentDeleteTarget?.let { convo ->
        PermanentDeleteConfirmDialog(
            onConfirm = { dontShowAgain ->
                if (dontShowAgain) vm.settings.permanentDeleteWarn = false
                permanentDeleteTarget = null
                vm.deleteConversation(convo.id)
            },
            onDismiss = { permanentDeleteTarget = null }
        )
    }
}

@Composable
internal fun SwipeableConversationItem(
    context: android.content.Context,
    settings: RowSettings,
    swipeEnabled: Boolean,
    convo: Conversation,
    workProfile: Boolean,
    showArchived: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onArchive: () -> Unit = {},
    onToggleRead: () -> Unit = {},
    onTogglePin: () -> Unit = {},
    onBlock: () -> Unit = {},
    onLongClick: () -> Unit = {},
    selected: Boolean = false,
    selectionMode: Boolean = false,
    position: RowPosition = RowPosition.SINGLE,
    modifier: Modifier = Modifier
) {
    if (swipeEnabled) {
        SwipeConversationItem(
            context = context,
            settings = settings,
            convo = convo,
            workProfile = workProfile,
            onClick = onClick,
            onDelete = onDelete,
            onArchive = onArchive,
            onToggleRead = onToggleRead,
            onTogglePin = onTogglePin,
            onBlock = onBlock,
            onLongClick = onLongClick,
            modifier = modifier.clip(segmentedListShape(position)),
            selected = selected,
            selectionMode = selectionMode,
            position = position
        )
    } else {
        ConversationRow(
            modifier = modifier,
            context = context,
            settings = settings,
            convo = convo,
            workProfile = workProfile,
            showArchived = showArchived,
            onClick = onClick,
            onDelete = onDelete,
            onArchive = onArchive,
            onLongClick = onLongClick,
            selected = selected,
            selectionMode = selectionMode,
            position = position
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SwipeConversationItem(
    context: android.content.Context,
    settings: RowSettings,
    convo: Conversation,
    workProfile: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onArchive: () -> Unit,
    onToggleRead: () -> Unit,
    onTogglePin: () -> Unit,
    onBlock: () -> Unit,
    onLongClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    selectionMode: Boolean = false,
    position: RowPosition = RowPosition.SINGLE
) {
    var dismissStateRef: SwipeToDismissBoxState? = null
    var swipeWidthPx by remember { mutableFloatStateOf(1f) }
    val dismissState = rememberSwipeToDismissBoxState(
        positionalThreshold = { total -> total * SettingsLayout.SWIPE_COMMIT_FRACTION },
        confirmValueChange = { value ->
            value == SwipeToDismissBoxValue.Settled ||
                    (dismissStateRef?.progress ?: 0f) >= SettingsLayout.SWIPE_COMMIT_FRACTION
        }
    )
    dismissStateRef = dismissState
    // Compose's settle values follow the layout's start/end edges, so in RTL
    // StartToEnd is a leftward drag. The configured actions are physical.
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier.onSizeChanged { size ->
            swipeWidthPx = size.width.coerceAtLeast(1).toFloat()
        },
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val action = dragSwipeAction(
                direction, settings.swipeLeftAction, settings.swipeRightAction
            )
            val revealed = dragRevealedSide(direction)
            val iconAtPhysicalLeft = revealed == RevealSide.LEFT
            val reduceMotion = LocalReduceMotion.current
            val actionColor = action.background()
            val gestureProgress = (
                abs(runCatching { dismissState.requireOffset() }.getOrDefault(0f)) /
                    swipeWidthPx
            ).coerceIn(0f, 1f)
            val shapeProgress = if (reduceMotion) 1f else gestureProgress
            val shapeTravelPx = with(LocalDensity.current) {
                SettingsLayout.SWIPE_ACTION_SHAPE_TRAVEL.toPx()
            }

            val bgColor by animateColorAsState(
                targetValue = actionColor.copy(alpha = 0.28f),
                animationSpec = motionTween(
                    reduceMotion = reduceMotion,
                    durationMs = Motion.DURATION_SHORT4
                ),
                label = stringResource(R.string.access_swipe_background)
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgColor)
                    .padding(horizontal = SettingsLayout.SWIPE_ICON_INSET),
                // Compose's CenterStart/CenterEnd are logical, so the physical
                // side the drag uncovered has to be translated back (#408).
                contentAlignment = when {
                    iconAtPhysicalLeft && isRtl -> Alignment.CenterEnd
                    iconAtPhysicalLeft -> Alignment.CenterStart
                    isRtl -> Alignment.CenterStart
                    else -> Alignment.CenterEnd
                }
            ) {
                if (action != SwipeAction.OFF && revealed != null) {
                    Box(
                        modifier = Modifier
                            .size(SettingsLayout.SWIPE_ACTION_SHAPE_SIZE)
                            .graphicsLayer {
                                translationX = rollingSwipeShapeTranslation(
                                    shapeProgress,
                                    revealed
                                ) * shapeTravelPx
                                rotationZ = rollingSwipeShapeRotation(
                                    shapeProgress,
                                    revealed
                                )
                            }
                            .background(actionColor, action.expressiveShape()),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = action.icon(unread = convo.unreadCount > 0),
                            contentDescription = stringResource(
                                action.a11yLabelRes(convo.unreadCount > 0)
                            ),
                            tint = action.iconTint(),
                            modifier = Modifier.size(SettingsLayout.SWIPE_ICON_SIZE)
                        )
                    }
                }
            }
        },
        // A direction set to OFF must not be swipeable at all, not just inert.
        enableDismissFromStartToEnd = swipeActionFor(
            travelsRight = SwipeToDismissBoxValue.StartToEnd.travelsRight(isRtl),
            settings.swipeLeftAction, settings.swipeRightAction
        ) != SwipeAction.OFF,
        enableDismissFromEndToStart = swipeActionFor(
            travelsRight = SwipeToDismissBoxValue.EndToStart.travelsRight(isRtl),
            settings.swipeLeftAction, settings.swipeRightAction
        ) != SwipeAction.OFF
    ) {
        ConversationRow(
            context = context,
            settings = settings,
            convo = convo,
            workProfile = workProfile,
            showArchived = false,
            onClick = onClick,
            onDelete = onDelete,
            onArchive = onArchive,
            onLongClick = onLongClick,
            selected = selected,
            selectionMode = selectionMode,
            position = position
        )
    }

    LaunchedEffect(dismissState.currentValue) {
        when (settledSwipeAction(
            dismissState.currentValue, isRtl,
            settings.swipeLeftAction, settings.swipeRightAction
        )) {
            SwipeAction.ARCHIVE -> onArchive()
            SwipeAction.DELETE -> onDelete()
            SwipeAction.MARK_READ_UNREAD -> onToggleRead()
            SwipeAction.PIN -> onTogglePin()
            SwipeAction.BLOCK -> onBlock()
            SwipeAction.OFF -> {}
        }
        if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
            dismissState.snapTo(SwipeToDismissBoxValue.Settled)
        }
    }
}

@Composable
private fun SwipeAction.background() = when (this) {
    SwipeAction.ARCHIVE -> MaterialTheme.colorScheme.secondaryContainer
    SwipeAction.DELETE -> MaterialTheme.colorScheme.error
    SwipeAction.MARK_READ_UNREAD -> MaterialTheme.colorScheme.primary
    SwipeAction.PIN -> MaterialTheme.colorScheme.tertiaryContainer
    SwipeAction.BLOCK -> MaterialTheme.colorScheme.errorContainer
    SwipeAction.OFF -> Color.Transparent
}

@Composable
private fun SwipeAction.iconTint() = when (this) {
    SwipeAction.ARCHIVE -> MaterialTheme.colorScheme.onSecondaryContainer
    SwipeAction.DELETE -> MaterialTheme.colorScheme.onError
    SwipeAction.MARK_READ_UNREAD -> MaterialTheme.colorScheme.onPrimary
    SwipeAction.PIN -> MaterialTheme.colorScheme.onTertiaryContainer
    SwipeAction.BLOCK -> MaterialTheme.colorScheme.onErrorContainer
    SwipeAction.OFF -> Color.Transparent
}

private fun SwipeAction.icon(unread: Boolean): ImageVector = when (this) {
    SwipeAction.ARCHIVE -> Icons.Rounded.Archive
    SwipeAction.DELETE -> Icons.Rounded.Delete
    // Flips with the row so the icon always says what will happen.
    SwipeAction.MARK_READ_UNREAD ->
        if (unread) Icons.Rounded.MarkEmailUnread else Icons.Rounded.MarkEmailRead
    SwipeAction.PIN -> Icons.Rounded.PushPin
    SwipeAction.BLOCK -> Icons.Rounded.Block
    SwipeAction.OFF -> Icons.Rounded.Archive
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SwipeAction.expressiveShape(): Shape = when (this) {
    SwipeAction.ARCHIVE -> MaterialShapes.Cookie7Sided.toShape()
    SwipeAction.DELETE -> MaterialShapes.Gem.toShape()
    SwipeAction.MARK_READ_UNREAD -> MaterialShapes.Cookie9Sided.toShape()
    SwipeAction.PIN -> MaterialShapes.Clover8Leaf.toShape()
    SwipeAction.BLOCK -> MaterialShapes.Sunny.toShape()
    SwipeAction.OFF -> MaterialShapes.Cookie6Sided.toShape()
}

/**
 * A mock conversation row showing what a swipe in [direction] will look like.
 * Shares [background], [icon] and [iconTint] with the real gesture, so the
 * preview cannot drift from the behaviour it advertises.
 */
@Composable
fun SwipeActionPreview(direction: SwipeDirection, action: SwipeAction) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    // The gesture is physical: a leftward finger slides the row left and
    // uncovers its right edge in every layout direction. Logical Start/End
    // placement mirrored this preview in RTL, so it advertised the block on the
    // side the real swipe would *not* reveal, and the action read as swapped.
    val side = direction.revealedSide()
    val blockOnPhysicalRight = side == RevealSide.RIGHT
    // A logical start in this layout: the first child of the Row.
    val blockFirstInRow = blockOnPhysicalRight == isRtl
    val shape = RoundedCornerShape(SettingsLayout.PREVIEW_RADIUS)
    val radius = SettingsLayout.PREVIEW_RADIUS
    // Round only the corners on the physical edge the block hugs.
    val roundStart = blockOnPhysicalRight == isRtl
    val blockShape = if (roundStart) {
        RoundedCornerShape(topStart = radius, bottomStart = radius)
    } else {
        RoundedCornerShape(topEnd = radius, bottomEnd = radius)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(SettingsLayout.PREVIEW_HEIGHT)
            .clip(shape)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))
    ) {
        if (blockFirstInRow) {
            IconBlock(action, blockShape, onPhysicalRight = blockOnPhysicalRight, isRtl = isRtl)
        }
        // The mock row takes the slack so the colour block always sits flush
        // against the edge the swipe uncovers.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = SettingsLayout.PREVIEW_GAP)
        ) {
            Box(
                Modifier
                    .size(SettingsLayout.PREVIEW_AVATAR)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.18f))
            )
            Spacer(Modifier.width(SettingsLayout.PREVIEW_GAP))
            Column {
                Box(
                    Modifier
                        .width(128.dp)
                        .height(8.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.onSurfaceVariant)
                )
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier
                        .width(96.dp)
                        .height(8.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
            }
        }
        if (!blockFirstInRow) {
            IconBlock(action, blockShape, onPhysicalRight = blockOnPhysicalRight, isRtl = isRtl)
        }
    }
}

/**
 * The revealed colour block with the action's icon. Hidden when there is no
 * action. The icon hugs the row's physical outer edge, matching the real
 * gesture.
 */
@Composable
private fun RowScope.IconBlock(
    action: SwipeAction,
    shape: Shape,
    onPhysicalRight: Boolean,
    isRtl: Boolean
) {
    if (action == SwipeAction.OFF) {
        Spacer(Modifier.width(SettingsLayout.PREVIEW_BLOCK_WIDTH))
        return
    }
    val hugStart = onPhysicalRight == isRtl
    val actionColor = action.background()
    Box(
        modifier = Modifier
            .width(SettingsLayout.PREVIEW_BLOCK_WIDTH)
            .fillMaxHeight()
            .clip(shape)
            .background(actionColor.copy(alpha = 0.28f)),
        contentAlignment = if (hugStart) Alignment.CenterStart else Alignment.CenterEnd
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = SettingsLayout.SWIPE_ICON_INSET)
                .size(SettingsLayout.SWIPE_ACTION_SHAPE_SIZE)
                .background(actionColor, action.expressiveShape()),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = action.icon(unread = false),
                contentDescription = null,
                tint = action.iconTint(),
                modifier = Modifier.size(SettingsLayout.SWIPE_ICON_SIZE)
            )
        }
    }
}

/** Spoken label for the action; [unread] picks the read/unread wording. */
fun SwipeAction.labelRes(unread: Boolean = false): Int = when (this) {
    SwipeAction.ARCHIVE -> R.string.access_archive
    // Matches the long-press sheet: this app has no separate trash feature, so
    // the delete action is always labelled "Delete".
    SwipeAction.DELETE -> R.string.sheet_delete
    // Settings name the action, not its current effect on the row, so the
    // summary stays neutral. The swipe background uses a11yLabelRes() instead.
    SwipeAction.MARK_READ_UNREAD -> R.string.swipe_action_mark_read
    SwipeAction.PIN -> R.string.swipe_action_pin
    SwipeAction.BLOCK -> R.string.swipe_action_block
    SwipeAction.OFF -> R.string.swipe_action_off
}

/** Spoken label for a swipe background, which flips with the row's read state. */
fun SwipeAction.a11yLabelRes(unread: Boolean): Int = when (this) {
    SwipeAction.MARK_READ_UNREAD ->
        if (unread) R.string.access_mark_read else R.string.access_mark_unread
    else -> labelRes()
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun HomeShapeBackdrop(registerAsSource: Boolean = true) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier
            .fillMaxSize()
            .then(
                if (registerAsSource) {
                    Modifier.dynamicBackdropSource(DynamicBackdropLayer.BACKGROUND)
                } else {
                    Modifier
                }
            )
            .background(colors.background)
    ) {
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 58.dp, y = (-72).dp)
                .size(196.dp)
                .rotate(14f)
                .background(
                    colors.primaryContainer.copy(alpha = 0.24f),
                    MaterialShapes.Cookie12Sided.toShape()
                )
        )
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .offset(x = (-62).dp, y = (-54).dp)
                .size(152.dp)
                .rotate(-18f)
                .background(
                    colors.tertiaryContainer.copy(alpha = 0.18f),
                    MaterialShapes.Clover8Leaf.toShape()
                )
        )
        Box(
            Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 44.dp, y = 112.dp)
                .size(124.dp)
                .rotate(9f)
                .background(
                    colors.secondaryContainer.copy(alpha = 0.18f),
                    MaterialShapes.Sunny.toShape()
                )
        )
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-48).dp, y = (-96).dp)
                .size(168.dp)
                .rotate(24f)
                .background(
                    colors.primaryContainer.copy(alpha = 0.16f),
                    MaterialShapes.Gem.toShape()
                )
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MessagesEmptyState(modifier: Modifier = Modifier) {
    ExpressiveConversationEmptyState(
        icon = Icons.Rounded.ChatBubble,
        text = stringResource(R.string.conversations_messages_empty),
        shape = MaterialShapes.Cookie9Sided.toShape(),
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        textColor = MaterialTheme.colorScheme.primary,
        rotationPeak = -8f,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ArchivedEmptyState(modifier: Modifier = Modifier) {
    ExpressiveConversationEmptyState(
        icon = Icons.Rounded.Archive,
        text = stringResource(R.string.conversations_archived_empty),
        shape = MaterialShapes.Cookie7Sided.toShape(),
        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        textColor = MaterialTheme.colorScheme.onSurfaceVariant,
        rotationPeak = 8f,
        modifier = modifier
    )
}

/** Shared M3 Expressive entrance for the Messages and Archives empty states. */
@Composable
private fun ExpressiveConversationEmptyState(
    icon: ImageVector,
    text: String,
    shape: Shape,
    containerColor: Color,
    contentColor: Color,
    textColor: Color,
    rotationPeak: Float,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val shapeEntrance = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val shapeRotation = remember { Animatable(0f) }
    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            shapeEntrance.snapTo(1f)
            shapeRotation.snapTo(0f)
        } else {
            shapeEntrance.snapTo(0f)
            shapeRotation.snapTo(0f)
            launch {
                shapeEntrance.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
            }
            launch {
                shapeRotation.animateTo(
                    targetValue = rotationPeak,
                    animationSpec = tween(durationMillis = 180)
                )
                shapeRotation.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
        }
    }
    Column(
        modifier = modifier.padding(horizontal = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .graphicsLayer {
                    alpha = shapeEntrance.value
                    scaleX = 0.72f + (0.28f * shapeEntrance.value)
                    scaleY = 0.72f + (0.28f * shapeEntrance.value)
                    rotationZ = shapeRotation.value
                }
                .clip(shape)
                .background(containerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(52.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}

internal data class RowSettings(
    val pinnedEnabled: Boolean,
    /** Legacy rows gate on these; the redesigned list treats them as always on. */
    val draftsEnabled: Boolean = true,
    val reverseSwipe: Boolean = false,
    val archivingEnabled: Boolean,
    val blockingEnabled: Boolean,
    val swipeEnabled: Boolean,
    val swipeLeftAction: SwipeAction = SwipeAction.ARCHIVE,
    val swipeRightAction: SwipeAction = SwipeAction.DELETE,
    val hideLinks: Boolean = false
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ConversationRow(
    modifier: Modifier = Modifier,
    context: android.content.Context,
    settings: RowSettings,
    convo: Conversation,
    workProfile: Boolean,
    showArchived: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit = {},
    onArchive: () -> Unit = {},
    onLongClick: () -> Unit = {},
    selected: Boolean = false,
    selectionMode: Boolean = false,
    position: RowPosition = RowPosition.SINGLE
) {
    val now = LocalNowTick.current
    val senderLabel = ContactDetails.listLabel(
        convo.groupTitle, convo.name, convo.address, BidiText.ltr(convo.display)
    )
    val hasDraft = convo.draft.isNotBlank()
    val scheduledLabel = LocalScheduledPreview.current[convo.id]
    val previewLabel = ConversationPreview.text(
        convo,
        settings.hideLinks,
        scheduledLabel,
        context.getString(R.string.chat_draft_prefix),
        context.getString(R.string.chat_scheduled_prefix),
        context.getString(R.string.convo_your_prefix)
    )
    val a11yLabel = A11y.describe(
        senderLabel,
        previewLabel,
        formatListTime(convo.timestamp, now, context),
        if (convo.unreadCount > 0) context.getString(R.string.access_unread, convo.unreadCount) else null,
        if (convo.pinned && settings.pinnedEnabled) context.getString(R.string.access_pinned) else null,
        if (selectionMode && selected) context.getString(R.string.contact_selected) else null
    )
    LaunchedEffect(convo.id, position) {
        android.util.Log.d("SegmentedList", "kind=conversation position=$position")
    }
    // Light dynamic Material You containers keep contact cards colorful while
    // the shared backdrop blur still shows through at the configured opacity.
    val pinnedTint = when {
        selected && selectionMode -> MaterialTheme.colorScheme.tertiaryContainer
        convo.pinned && settings.pinnedEnabled -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.secondaryContainer
    }
    TranslucentBackdropSurface(
        shape = segmentedListShape(position),
        tint = pinnedTint,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clearAndSetSemantics {
                    contentDescription = a11yLabel
                    role = Role.Button
                    onClick(label = context.getString(R.string.access_open_conversation)) {
                        onClick()
                        true
                    }
                    onLongClick(label = context.getString(R.string.access_conversation_options)) {
                        onLongClick()
                        true
                    }
                }
                .combinedClickable(
                    onClickLabel = context.getString(R.string.access_open_conversation),
                    onClick = onClick,
                    onLongClick = onLongClick
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PersonAvatar(
                convo.groupTitle.ifBlank { convo.address },
                photoModel = convo.groupAvatar.takeIf { it.isNotBlank() }
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = senderLabel,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (convo.pinned && settings.pinnedEnabled) {
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Rounded.PushPin,
                            contentDescription = stringResource(R.string.access_pinned),
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (workProfile) {
                        Spacer(Modifier.width(4.dp))
                        WorkProfileBadge()
                    }
                }
                Spacer(Modifier.height(2.dp))
                if (hasDraft) {
                    Text(
                        text = previewLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = previewLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Normal,
                        color = if (convo.unreadCount > 0) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatListTime(convo.timestamp, now, context),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (convo.unreadCount > 0) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                if (convo.unreadCount > 0) UnreadBadge(convo.unreadCount) else Spacer(Modifier.height(20.dp))
            }
            if (selectionMode) {
                Spacer(Modifier.width(12.dp))
                Icon(
                    imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

private enum class ConversationAction {
    Pin, Unpin, Archive, Unarchive, Delete, Block
}

private data class ConversationSheetAction(
    val icon: ImageVector,
    val label: String,
    val tint: Color,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SheetActionRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    position: RowPosition = RowPosition.SINGLE
) {
    LaunchedEffect(label, position) {
        android.util.Log.d("SegmentedList", "kind=action position=$position")
    }
    val destructive = tint == MaterialTheme.colorScheme.error
    val iconContainer = if (destructive) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val iconContent = if (destructive) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }
    // The sheet itself owns the live blur. These translucent segmented cards reproduce the
    // expressive Settings list without stacking a second expensive backdrop pass on every row.
    TranslucentBackdropSurface(
        shape = segmentedListShape(position),
        tint = settingsCardTint(),
        modifier = Modifier.fillMaxWidth(),
        blurEnabled = false,
        tintAlpha = LocalSettingsCardAlpha.current
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(MaterialShapes.Cookie6Sided.toShape())
                    .background(iconContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = label,
                    tint = iconContent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            Text(label, style = MaterialTheme.typography.bodyLarge, color = tint)
        }
    }
}

/**
 * GM-style stringResource(R.string.access_start_chat) button: an extended pill while the list is at the top,
 * morphing to an icon-only rounded square as soon as the list scrolls away.
 * The label never wraps: it is clipped by the shrinking width, so "chat"
 * disappears first and "Start" last.
 */
@Composable
internal fun StartChatFab(
    expanded: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val collapsedSize = 56.dp
    // Natural expanded-pill width, captured from the first layout pass (px).
    var naturalWidthPx by remember { mutableIntStateOf(0) }
    val progress = remember { Animatable(if (expanded) 1f else 0f) }
    val reduceMotion = LocalReduceMotion.current
    LaunchedEffect(expanded) {
        progress.animateTo(
            if (expanded) 1f else 0f,
            if (reduceMotion) snap()
            else spring(
                dampingRatio = Motion.SPATIAL_DAMPING_NO_BOUNCY,
                stiffness = Motion.SPATIAL_STIFFNESS_MEDIUM
            )
        )
    }
    val p = progress.value
    val naturalWidthDp = with(LocalDensity.current) { naturalWidthPx.toDp() }
    TranslucentBackdropSurface(
        shape = RoundedCornerShape(16.dp),
        tint = cs.startChatContainer,
        backdropLayer = DynamicBackdropLayer.FLOATING_CONTENT,
        modifier = Modifier
            .height(collapsedSize)
            .then(
                if (naturalWidthPx <= 0) Modifier.widthIn(min = collapsedSize)
                else Modifier.width(lerp(collapsedSize, naturalWidthDp, p))
            )
            .onSizeChanged { if (naturalWidthPx <= 0) naturalWidthPx = it.width }
    ) {
        Row(
            modifier = Modifier
                .height(collapsedSize)
                .clickable(onClick = onClick)
                .semantics {
                    contentDescription = context.getString(R.string.access_start_chat)
                }
                // Padding, not spacers: a spacer can be squeezed to zero while the
                // pill animates, leaving the label flush against the clipped edge.
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.AutoMirrored.Outlined.Chat,
                contentDescription = null,
                tint = cs.startChatContent
            )
            if (p > 0.01f) {
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(R.string.access_start_chat),
                    style = MaterialTheme.typography.labelLarge,
                    color = cs.startChatContent,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}


/** One recoverable inbox action; [message] is what the snackbar says it did. */
private class UndoEntry(val message: String, val undo: () -> Unit)


/** Home-search scopes (#394). All/Unread filter conversations; Starred lists
 *  the bookmarked messages themselves. More scopes (Links, Images) slot in
 *  here without touching the row. */
internal enum class SearchScope(val labelRes: Int) {
    All(R.string.search_scope_all),
    Contacts(R.string.search_scope_contacts),
    Messages(R.string.search_scope_messages),
    Unread(R.string.search_scope_unread),
    Starred(R.string.search_scope_starred)
}

@Composable
internal fun InboxCategoryChips(
    selected: InboxCategory?,
    onSelect: (InboxCategory?) -> Unit
) {
    val groupState = rememberExpressiveButtonGroupState()
    val options = buildList<Pair<InboxCategory?, String>> {
        add(null to stringResource(R.string.inbox_category_all))
        InboxCategory.entries.forEach { category ->
            add(category to stringResource(category.labelRes))
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .selectableGroup()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(ConnectedButtonGroupLayout.GAP)
    ) {
        options.forEachIndexed { index, (category, label) ->
            val isSelected = selected == category
            InboxCategoryChip(
                label = label,
                selected = isSelected,
                index = index,
                count = options.size,
                groupState = groupState,
                onClick = {
                    onSelect(if (isSelected && category != null) null else category)
                }
            )
        }
    }
}

internal val InboxCategory.labelRes: Int
    get() = when (this) {
        InboxCategory.PERSONAL -> R.string.inbox_category_personal
        InboxCategory.TRANSACTIONS -> R.string.inbox_category_transactions
        InboxCategory.OTP -> R.string.inbox_category_otp
        InboxCategory.SPAM -> R.string.inbox_category_spam
    }

@Composable
internal fun InboxCategoryChip(
    label: String,
    selected: Boolean,
    index: Int = 0,
    count: Int = 1,
    groupState: ExpressiveButtonGroupState,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val reduceMotion = LocalReduceMotion.current
    val startCorner by animateDpAsState(
        targetValue = ConnectedButtonGroupLayout.startCorner(
            index, count, selected, pressed = pressed
        ),
        animationSpec = motionSpring(reduceMotion),
        label = "inboxCategoryStartCorner"
    )
    val endCorner by animateDpAsState(
        targetValue = ConnectedButtonGroupLayout.endCorner(
            index, count, selected, pressed = pressed
        ),
        animationSpec = motionSpring(reduceMotion),
        label = "inboxCategoryEndCorner"
    )
    val colors = MaterialTheme.colorScheme
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = Modifier
            .height(ConnectedButtonGroupLayout.HEIGHT)
            .widthIn(min = ConnectedButtonGroupLayout.MIN_WIDTH)
            .expressiveButtonGroupItem(groupState, index, count, pressed)
            .zIndex(if (selected || pressed) 1f else 0f)
            .semantics { role = Role.RadioButton },
        shape = RoundedCornerShape(
            topStart = startCorner,
            topEnd = endCorner,
            bottomEnd = endCorner,
            bottomStart = startCorner
        ),
        color = if (selected) colors.secondaryContainer else colors.surfaceContainerLow,
        contentColor = if (selected) {
            colors.onSecondaryContainer
        } else {
            colors.onSurfaceVariant
        },
        interactionSource = interactionSource
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

/** Search scopes use the same expressive connected buttons as inbox categories. */
@Composable
internal fun SearchScopeChips(selected: SearchScope, onSelect: (SearchScope) -> Unit) {
    val groupState = rememberExpressiveButtonGroupState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .selectableGroup()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(ConnectedButtonGroupLayout.GAP)
    ) {
        SearchScope.entries.forEachIndexed { index, scope ->
            InboxCategoryChip(
                label = stringResource(scope.labelRes),
                selected = scope == selected,
                index = index,
                count = SearchScope.entries.size,
                groupState = groupState,
                onClick = { onSelect(scope) }
            )
        }
    }
}

/** One bookmarked message under the Starred scope: who, what, and when. */
@Composable
internal fun StarredHitRow(
    hit: StarredMessage,
    now: Long,
    onClick: () -> Unit,
    position: RowPosition = RowPosition.SINGLE
) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(segmentedListShape(position))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PersonAvatar(hit.address, size = 40.dp)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = hit.chatName,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = formatListTime(hit.timestamp, now, context),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (hit.locked) "\u2022\u2022\u2022\u2022" else hit.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    Icons.Filled.Star,
                    contentDescription = stringResource(R.string.chat_message_starred),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
