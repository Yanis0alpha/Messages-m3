package com.anindra.messages.ui.legacy

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.anindra.messages.AppViewModel
import com.anindra.messages.data.SettingsStore
import com.anindra.messages.data.PeriodicBackupScheduler
import com.anindra.messages.data.SimCard
import com.anindra.messages.data.SimCards
import com.anindra.messages.data.SimSelection
import androidx.compose.ui.res.stringResource
import com.anindra.messages.R
import com.anindra.messages.ui.theme.LocalLargeTouchTargets
import com.anindra.messages.ui.BackupLocation
import com.anindra.messages.ui.CalendarPickerDialog
import com.anindra.messages.ui.calendarLabel
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material.icons.outlined.Search
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.background
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.animateColorAsState
import com.anindra.messages.ui.SettingsSearch
import com.anindra.messages.ui.SettingsLayout
import com.anindra.messages.ui.BackupMessagesBottomSheet
import com.anindra.messages.ui.BlurEngineActionSheet
import com.anindra.messages.ui.ExpressivePinField
import com.anindra.messages.ui.ExpressiveSettingsActionSheet
import com.anindra.messages.ui.ExpressiveSheetAction
import com.anindra.messages.ui.ExpressiveSheetActionStyle
import com.anindra.messages.ui.GroupedRowCard
import com.anindra.messages.ui.RowPosition
import com.anindra.messages.ui.blurEngineLabelResource
import com.anindra.messages.ui.cancelSheetAction

private enum class PinDialogMode { SET, ENTER }

/** Which backup format the picked file belongs to. */
private enum class ImportSource { OWN_BACKUP, SMS_IE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    vm: AppViewModel,
    onBack: () -> Unit,
    onOpenTrash: () -> Unit = {},
    onOpenAdvanced: () -> Unit = {},
    onOpenAbout: () -> Unit = {},
    onOpenSpamBlocked: () -> Unit = {},
    onOpenScheduled: () -> Unit = {},
    onOpenRoute: (String) -> Unit = {},
    onOpenJumpTarget: (Int) -> Unit = {},
    scrollState: ScrollState = rememberScrollState()
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val appInfo = remember(context) { com.anindra.messages.crash.CrashReporter.appInfo(context) }

    val revision by vm.settings.revision.collectAsState()

    var themeDialog by remember { mutableStateOf(false) }
    var blurEngineDialog by remember { mutableStateOf(false) }
    var backdropBlurEngine by remember(revision) {
        mutableStateOf(vm.settings.backdropBlurEngine)
    }
    var calendarDialog by remember { mutableStateOf(false) }
    var markReadDialog by remember { mutableStateOf(false) }
    var notifications by remember(revision) { mutableStateOf(vm.settings.notificationsEnabled) }
    var delivery by remember(revision) { mutableStateOf(vm.settings.deliveryReportsEnabled) }
    var showSim by remember(revision) { mutableStateOf(vm.settings.showSimIndicator) }
    val themeMode = vm.themeMode

    var pinned by remember(revision) { mutableStateOf(vm.settings.pinnedEnabled) }
    var archiving by remember(revision) { mutableStateOf(vm.settings.archivingEnabled) }
    var swipeActions by remember(revision) { mutableStateOf(vm.settings.swipeActionsEnabled) }
    var blocking by remember(revision) { mutableStateOf(vm.settings.blockingEnabled) }
    val privacyMode by remember(revision) { mutableStateOf(vm.settings.privacyModeEnabled) }
    var forwarding by remember(revision) { mutableStateOf(vm.settings.forwardingEnabled) }
    var unreadAtTop by remember(revision) { mutableStateOf(vm.settings.unreadAtTopEnabled) }
    var scheduledMessages by remember(revision) { mutableStateOf(vm.settings.scheduledMessagesEnabled) }
    var delayedSending by remember(revision) { mutableStateOf(vm.settings.delayedSendingEnabled) }
    var delaySeconds by remember(revision) { mutableIntStateOf(vm.settings.delaySeconds) }

    var simDialog by remember { mutableStateOf(false) }
    var sims by remember { mutableStateOf(emptyList<SimCard>()) }
    var backingUp by remember { mutableStateOf(false) }
    var delayDialog by remember { mutableStateOf(false) }
    var backupFolder by remember(revision) { mutableStateOf(vm.settings.backupTreeUri) }

    var pinMode by remember { mutableStateOf<PinDialogMode?>(null) }
    val backupSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }
    var pendingImportMode by remember {
        mutableStateOf(com.anindra.messages.data.ImportMode.MERGE)
    }
    var pendingImportFormat by remember {
        mutableStateOf(com.anindra.messages.data.BackupFormat.LEGACY)
    }
    var importModeDialog by remember { mutableStateOf(false) }
    var importSourceDialog by remember { mutableStateOf(false) }
    var pendingImportSource by remember { mutableStateOf(ImportSource.OWN_BACKUP) }
    var pinInput by remember { mutableStateOf("") }
    var pinConfirm by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var showRawBackupWarning by remember { mutableStateOf(false) }
    var periodicBackup by remember(revision) { mutableStateOf(vm.settings.periodicBackupEnabled) }

    LaunchedEffect(Unit) {
        sims = SimCards.load(context)
        // Heal a saved subscription that no longer exists (SIM removed, or the
        // debug fake list was turned off) back to the system default.
        val effective = SimSelection.effective(vm.settings.simSubscriptionId, sims)
        if (effective != vm.settings.simSubscriptionId) vm.settings.simSubscriptionId = effective
    }

    val simPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            sims = SimCards.load(context)
            simDialog = true
        }
    }

    val showImportResult: (com.anindra.messages.data.Repository.ImportResult) -> Unit = { result ->
        val msg = when (result) {
            is com.anindra.messages.data.Repository.ImportResult.Success ->
                if (result.merged != null) String.format(context.getString(R.string.settings_restored_msg), result.merged)
                else context.getString(R.string.settings_backup_restored)
            is com.anindra.messages.data.Repository.ImportResult.Error ->
                String.format(context.getString(R.string.settings_import_failed), result.message)
        }
        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            vm.peekBackupFormat(it) { format ->
                pendingImportUri = it
                pendingImportFormat = format
                pendingImportSource = ImportSource.OWN_BACKUP
                importModeDialog = true
            }
        }
    }

    val smsIeLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            pendingImportUri = it
            pendingImportSource = ImportSource.SMS_IE
            importModeDialog = true
        }
    }

    val backupFolderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            // Only persist a location we can actually keep using after reboot.
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
                vm.settings.backupTreeUri = uri.toString()
                backupFolder = uri.toString()
            } catch (_: SecurityException) {
                Toast.makeText(
                    context,
                    context.getString(R.string.settings_backup_location_failed),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var pendingJump by remember { mutableStateOf<Int?>(null) }
    var highlightTitle by remember { mutableStateOf<String?>(null) }

    // Each card records where it landed so a search result can scroll to it.
    val cardOffsets = remember { mutableMapOf<Int, Int>() }

    // Labels are resolved here, not inside remember: stringResource is composable
    // and cannot be called from remember's lambda.
    val labels = SettingsSearch.LEGACY_ROWS.associateWith { stringResource(it) }
    val results = remember(query, labels) {
        if (query.isBlank()) emptyList() else SettingsSearch.LEGACY_ROWS
            .filter { SettingsSearch.matches(query, labels[it]) }
    }
    val showingResults = searching && query.isNotBlank()

    BackHandler(enabled = searching) {
        searching = false
        query = ""
    }

    fun jumpTo(rowRes: Int) {
        searching = false
        query = ""
        val route = SettingsSearch.routeOf(rowRes)
        if (route == SettingsSearch.Route.SETTINGS) {
            pendingJump = rowRes
        } else {
            onOpenRoute(route)
            onOpenJumpTarget(rowRes)
        }
    }


    LegacySettingsScaffold(screen = "general", topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                title = {
                    if (searching) {
                        val focusRequester = remember { FocusRequester() }
                        LaunchedEffect(Unit) { focusRequester.requestFocus() }
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = { Text(stringResource(R.string.settings_search_hint)) },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester)
                        )
                    } else {
                        Text(stringResource(R.string.settings_general))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (searching) { searching = false; query = "" } else onBack()
                    }) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            stringResource(
                                if (searching) R.string.icon_close_search else R.string.icon_back
                            )
                        )
                    }
                },
                actions = {
                    if (!searching) {
                        IconButton(onClick = { searching = true }) {
                            Icon(Icons.Outlined.Search, stringResource(R.string.icon_search))
                        }
                    }
                }
            )
    }) { padding ->
        CompositionLocalProvider(
            LocalHighlightedSetting provides highlightTitle,
            LocalCardOffsets provides cardOffsets
        ) {
        if (showingResults) {
            SettingsSearchResults(
                results = results,
                onPick = { jumpTo(it) },
                modifier = Modifier.padding(padding)
            )
        } else {
        // Content that arrives late (SIM label, scheduled count) grows the list
        // and clamps a restored offset without restoring it. Re-apply the offset
        // the reader left until the height settles, then leave them alone.
        LaunchedEffect(scrollState) {
            val target = scrollState.value
            // Nothing was remembered, so there is nothing to restore: without
            // this early exit the loop kept pulling a fresh screen back to the
            // top while the reader was already scrolling down to About.
            if (target > 0) {
                // A reader parked at the end expects to stay there when the rest
                // of the list finishes loading; anyone else keeps their offset.
                var wasAtEnd = target >= scrollState.maxValue - 1
                var previousMax = -1
                var stableFrames = 0
                var frames = 0
                // One unchanged frame is not "settled": a subtitle that arrives
                // a few frames later grows the list after this loop would have
                // given up. Wait for the height to hold still before handing
                // control back.
                while (frames < 300) {
                    withFrameNanos { }
                    frames++
                    // Once the reader touches the list the restore is over; it
                    // exists to survive late data, not to overrule them.
                    if (scrollState.isScrollInProgress) break
                    val max = scrollState.maxValue
                    val wanted = when {
                        wasAtEnd -> max
                        else -> target.coerceAtMost(max)
                    }
                    stableFrames = if (max == previousMax) stableFrames + 1 else 0
                    previousMax = max
                    if (scrollState.value != wanted) scrollState.scrollTo(wanted)
                    if (stableFrames >= 60 && scrollState.value == wanted) break
                }
            }
        }
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 12.dp)
        ) {
            Spacer(Modifier.height(8.dp))

        SettingsCard(0) {
                SettingsRow(
                    title = stringResource(R.string.settings_notif_title),
                    subtitle = stringResource(R.string.settings_notif_subtitle),
                    checked = notifications,
                    onChecked = { notifications = it; vm.settings.notificationsEnabled = it }
                )
                SettingsRow(
                    title = stringResource(R.string.settings_delivery_reports_title),
                    subtitle = stringResource(R.string.settings_delivery_reports_subtitle),
                    checked = delivery,
                    onChecked = { delivery = it; vm.settings.deliveryReportsEnabled = it }
                )
                SettingsRow(
                    title = stringResource(R.string.settings_mark_read_title),
                    subtitle = stringResource(R.string.settings_mark_read_subtitle),
                    onClick = { markReadDialog = true }
                )
            }

            Spacer(Modifier.height(8.dp))

        SettingsCard(1) {
                SettingsRow(
                    title = stringResource(R.string.settings_theme_title),
                    subtitle = themeLabel(themeMode, context),
                    onClick = { themeDialog = true }
                )
                SettingsRow(
                    title = stringResource(R.string.settings_blur_engine_title),
                    subtitle = stringResource(blurEngineLabelResource(backdropBlurEngine)),
                    onClick = { blurEngineDialog = true }
                )
                SettingsRow(
                    title = stringResource(R.string.settings_calendar_title),
                    subtitle = calendarLabel(
                        vm.settings.calendarChoice,
                        vm.settings.calendarSystem,
                        context
                    ),
                    onClick = { calendarDialog = true }
                )
                val selectedSub = sims.firstOrNull { it.subscriptionId == vm.settings.simSubscriptionId }
                val currentSimLabel = if (selectedSub == null) {
                    context.getString(R.string.sim_default)
                } else {
                    com.anindra.messages.ui.simSettingsLabel(context, selectedSub)
                }
                SettingsRow(
                    title = stringResource(R.string.settings_pin_sim_card),
                    subtitle = currentSimLabel,
                    onClick = {
                        val hasPerm = context.checkSelfPermission(Manifest.permission.READ_PHONE_STATE) ==
                                PackageManager.PERMISSION_GRANTED
                        if (hasPerm) {
                            sims = SimCards.load(context)
                            simDialog = true
                        } else {
                            simPermissionLauncher.launch(Manifest.permission.READ_PHONE_STATE)
                        }
                    }
                )
                SettingsRow(
                    title = stringResource(R.string.settings_sim_indicator),
                    subtitle = stringResource(R.string.settings_sim_indicator_desc),
                    checked = showSim,
                    onChecked = { showSim = it; vm.settings.showSimIndicator = it }
                )
            }

            Spacer(Modifier.height(8.dp))

        SettingsCard(2) {
                SettingsRow(
                    title = stringResource(R.string.settings_archiving_title),
                    subtitle = stringResource(R.string.settings_archiving_subtitle),
                    checked = archiving,
                    onChecked = { archiving = it; vm.settings.archivingEnabled = it }
                )
                SettingsRow(
                    title = stringResource(R.string.settings_pinned_title),
                    subtitle = stringResource(R.string.settings_pinned_subtitle),
                    checked = pinned,
                    onChecked = { pinned = it; vm.settings.pinnedEnabled = it; if (!it) vm.unpinAll() }
                )
                SettingsRow(
                    title = stringResource(R.string.settings_swipe_actions_title),
                    subtitle = stringResource(R.string.settings_swipe_actions_subtitle),
                    checked = swipeActions,
                    onChecked = { swipeActions = it; vm.settings.swipeActionsEnabled = it }
                )
                SettingsRow(
                    title = stringResource(R.string.settings_unread_top_title),
                    subtitle = stringResource(R.string.settings_unread_top_subtitle),
                    checked = unreadAtTop,
                    onChecked = { unreadAtTop = it; vm.settings.unreadAtTopEnabled = it }
                )
            }

            val scheduledAll by vm.scheduledMessages().collectAsState(initial = emptyList())
            if (scheduledAll.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                SettingsCard(3) {
                    SettingsRow(
                        title = stringResource(R.string.settings_scheduled_manage_title),
                        subtitle = context.getString(
                            R.string.settings_scheduled_count, scheduledAll.size
                        ),
                        onClick = onOpenScheduled
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

        SettingsCard(4) {
                SettingsRow(
                    title = stringResource(R.string.settings_forwarding_title),
                    subtitle = stringResource(R.string.settings_forwarding_subtitle),
                    checked = forwarding,
                    onChecked = { forwarding = it; vm.settings.forwardingEnabled = it }
                )
                SettingsRow(
                    title = stringResource(R.string.settings_scheduled_title),
                    subtitle = stringResource(R.string.settings_scheduled_subtitle),
                    checked = scheduledMessages,
                    onChecked = { scheduledMessages = it; vm.settings.scheduledMessagesEnabled = it }
                )
                SettingsRow(
                    title = stringResource(R.string.settings_delayed_title),
                    subtitle = stringResource(R.string.settings_delayed_subtitle),
                    checked = delayedSending,
                    onChecked = {
                        delayedSending = it; vm.settings.delayedSendingEnabled = it
                        if (it) delayDialog = true
                    }
                )
                if (delayedSending) {
                    SettingsRow(
                        title = stringResource(R.string.settings_delay_secs_title),
                        subtitle = String.format(context.getString(R.string.settings_delay_with_value), delaySeconds),
                        onClick = { delayDialog = true }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

        SettingsCard(5) {
                SettingsRow(
                    title = stringResource(R.string.settings_blocking_title),
                    subtitle = stringResource(R.string.settings_blocking_subtitle),
                    checked = blocking,
                    onChecked = { blocking = it; vm.settings.blockingEnabled = it }
                )
                SettingsRow(
                    title = stringResource(R.string.settings_trash_title),
                    subtitle = stringResource(R.string.settings_trash_subtitle),
                    onClick = onOpenTrash
                )
                SettingsRow(
                    title = stringResource(R.string.conversations_spam_blocked),
                    subtitle = stringResource(R.string.settings_spam_blocked_subtitle),
                    onClick = onOpenSpamBlocked
                )
                SettingsRow(
                    title = stringResource(R.string.settings_backup_title),
                    subtitle = when {
                        privacyMode -> stringResource(R.string.settings_backup_privacy_disabled)
                        backingUp -> stringResource(R.string.settings_saving)
                        else -> stringResource(R.string.settings_backup_saving)
                    },
                    enabled = !privacyMode,
                    onClick = {
                        pinMode = PinDialogMode.SET
                        pinInput = ""
                        pinConfirm = ""
                        pinError = null
                    }
                )
                SettingsRow(
                    title = stringResource(R.string.settings_import_title),
                    subtitle = stringResource(R.string.settings_import_subtitle),
                    onClick = { importSourceDialog = true }
                )
            }

            Spacer(Modifier.height(8.dp))

        SettingsCard(6) {
                SettingsRow(
                    title = stringResource(R.string.settings_advanced_title),
                    subtitle = stringResource(R.string.settings_advanced_subtitle),
                    onClick = onOpenAdvanced
                )
                SettingsRow(
                    title = stringResource(R.string.settings_about_title),
                    subtitle = stringResource(
                        R.string.settings_about_version,
                        appInfo.versionName,
                        appInfo.versionCode
                    ),
                    onClick = onOpenAbout
                )
            }

            // The version footer that used to close this screen is gone; keep
            // the same breathing room under the last card.
            Spacer(Modifier.height(SettingsLayout.BOTTOM_GAP))
        }
        }
        }
        SettingsJumpEffect(
            pendingRowRes = pendingJump,
            cardOffsets = cardOffsets,
            scrollState = scrollState,
            setHighlight = { highlightTitle = it },
            onHandled = { pendingJump = null }
        )
    }

    if (calendarDialog) {
        CalendarPickerDialog(
            choice = vm.settings.calendarChoice,
            onChoose = { vm.settings.calendarChoice = it },
            onDismiss = { calendarDialog = false }
        )
    }

    if (themeDialog) {
        ExpressiveSettingsActionSheet(
            title = stringResource(R.string.settings_choose_theme),
            onDismissRequest = { themeDialog = false },
            actions = listOf(
                cancelSheetAction { themeDialog = false },
                ExpressiveSheetAction(
                    label = stringResource(R.string.common_ok),
                    onClick = { themeDialog = false }
                )
            )
        ) {
            GroupedRowCard(position = RowPosition.SINGLE) {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    val options = buildList {
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                            add(
                                SettingsStore.THEME_DYNAMIC to
                                    stringResource(R.string.settings_theme_dynamic)
                            )
                        }
                        add("light" to stringResource(R.string.settings_theme_light))
                        add("dark" to stringResource(R.string.settings_theme_dark))
                        add("amoled" to stringResource(R.string.settings_theme_amoled))
                        add("system" to stringResource(R.string.settings_theme_system))
                    }
                    options.forEach { (value, label) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { vm.setTheme(value) }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = themeMode == value,
                                onClick = { vm.setTheme(value) }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(label)
                        }
                    }
                }
            }
        }
    }

    if (blurEngineDialog) {
        BlurEngineActionSheet(
            current = backdropBlurEngine,
            onApply = { engine ->
                backdropBlurEngine = engine
                vm.settings.backdropBlurEngine = engine
                blurEngineDialog = false
            },
            onDismissRequest = { blurEngineDialog = false }
        )
    }

    if (markReadDialog) {
        ExpressiveSettingsActionSheet(
            title = stringResource(R.string.settings_mark_read_confirm_title),
            supportingText = stringResource(R.string.settings_mark_read_confirm_message),
            onDismissRequest = { markReadDialog = false },
            actions = listOf(
                cancelSheetAction { markReadDialog = false },
                ExpressiveSheetAction(
                    label = stringResource(R.string.settings_mark_read_title),
                    onClick = {
                        markReadDialog = false
                        vm.markAllRead()
                        Toast.makeText(
                            context,
                            context.getString(R.string.settings_mark_read),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            )
        )
    }

    if (simDialog) {
        var selected by remember { mutableIntStateOf(vm.settings.simSubscriptionId) }
        val options = mutableListOf(-1 to context.getString(R.string.settings_sim_default))
        sims.forEach { sub ->
            options += sub.subscriptionId to com.anindra.messages.ui.simSettingsLabel(context, sub)
        }
        ExpressiveSettingsActionSheet(
            title = stringResource(R.string.settings_pin_sim_card),
            onDismissRequest = { simDialog = false },
            actions = listOf(
                cancelSheetAction { simDialog = false },
                ExpressiveSheetAction(
                    label = stringResource(R.string.common_ok),
                    onClick = {
                        vm.settings.simSubscriptionId = selected
                        simDialog = false
                    }
                )
            )
        ) {
            GroupedRowCard(position = RowPosition.SINGLE) {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    options.forEach { (id, label) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selected = id }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(selected = selected == id, onClick = { selected = id })
                            Spacer(Modifier.width(8.dp))
                            Text(label)
                        }
                    }
                }
            }
        }
    }

    if (delayDialog) {
        val options = listOf(1, 3, 5, 10, 30)
        fun selectDelay(secs: Int) {
            delaySeconds = secs
            vm.settings.delaySeconds = secs
            delayDialog = false
        }
        ExpressiveSettingsActionSheet(
            title = stringResource(R.string.settings_pin_delay),
            supportingText = stringResource(R.string.settings_choose_delay),
            onDismissRequest = { delayDialog = false },
            actions = listOf(cancelSheetAction { delayDialog = false })
        ) {
            GroupedRowCard(position = RowPosition.SINGLE) {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    options.forEach { secs ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectDelay(secs) }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = delaySeconds == secs,
                                onClick = { selectDelay(secs) }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                context.getString(
                                    R.string.settings_countdown_placeholder,
                                    secs
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    if (importSourceDialog) {
        var source by remember { mutableStateOf(ImportSource.OWN_BACKUP) }
        fun launchPicker() {
            importSourceDialog = false
            if (source == ImportSource.OWN_BACKUP) {
                importLauncher.launch(
                    arrayOf("application/octet-stream", "application/x-sqlite3")
                )
            } else {
                smsIeLauncher.launch(
                    arrayOf(
                        "application/zip",
                        "application/json",
                        "application/octet-stream",
                        "*/*"
                    )
                )
            }
        }
        ExpressiveSettingsActionSheet(
            title = stringResource(R.string.settings_import_source_title),
            onDismissRequest = { importSourceDialog = false },
            actions = listOf(
                cancelSheetAction { importSourceDialog = false },
                ExpressiveSheetAction(
                    label = stringResource(R.string.common_continue),
                    onClick = ::launchPicker
                )
            )
        ) {
            GroupedRowCard(position = RowPosition.SINGLE) {
                ImportRadioGroup(
                    options = listOf(
                        stringResource(R.string.settings_import_source_own_title) to "",
                        stringResource(R.string.settings_import_source_sms_ie_title) to ""
                    ),
                    selectedIndex = if (source == ImportSource.OWN_BACKUP) 0 else 1,
                    onSelect = {
                        source = if (it == 0) ImportSource.OWN_BACKUP else ImportSource.SMS_IE
                    }
                )
            }
        }
    }

    if (importModeDialog) {
        val uri = pendingImportUri
        var mode by remember {
            mutableStateOf(com.anindra.messages.data.ImportMode.MERGE)
        }
        fun applyImport() {
            val target = uri ?: return
            if (pendingImportSource == ImportSource.SMS_IE) {
                vm.importSmsIe(target, mode, showImportResult)
                return
            }
            when {
                pendingImportFormat == com.anindra.messages.data.BackupFormat.PIN -> {
                    pinInput = ""
                    pinError = null
                    pinMode = PinDialogMode.ENTER
                }
                else -> vm.importDatabase(target, null, mode, showImportResult)
            }
        }
        val dismissImportMode = {
            importModeDialog = false
            pendingImportUri = null
        }
        ExpressiveSettingsActionSheet(
            title = stringResource(R.string.settings_import_backup),
            supportingText = stringResource(R.string.settings_backup_apply),
            onDismissRequest = dismissImportMode,
            actions = listOf(
                cancelSheetAction(dismissImportMode),
                ExpressiveSheetAction(
                    label = stringResource(R.string.settings_import),
                    onClick = {
                        importModeDialog = false
                        pendingImportMode = mode
                        applyImport()
                    }
                )
            )
        ) {
            GroupedRowCard(position = RowPosition.SINGLE) {
                ImportRadioGroup(
                    options = listOf(
                        stringResource(R.string.settings_merge_title) to
                            stringResource(R.string.settings_merge_subtitle),
                        stringResource(R.string.settings_restore_title) to
                            stringResource(R.string.settings_restore_subtitle)
                    ),
                    selectedIndex = if (mode == com.anindra.messages.data.ImportMode.MERGE) 0 else 1,
                    onSelect = {
                        mode = if (it == 0) {
                            com.anindra.messages.data.ImportMode.MERGE
                        } else {
                            com.anindra.messages.data.ImportMode.REPLACE
                        }
                    }
                )
            }
        }
    }

    fun reportExport(result: com.anindra.messages.data.Repository.ExportResult, encrypted: Boolean = true) {
        val location = if (BackupLocation.isCustom(backupFolder)) BackupLocation.label(backupFolder)
        else context.getString(R.string.settings_backup_location_default)
        val message = when (result) {
            is com.anindra.messages.data.Repository.ExportResult.Success ->
                String.format(
                    context.getString(
                        if (encrypted) R.string.settings_backup_saved_location
                        else R.string.settings_backup_saved_location_unencrypted
                    ),
                    location
                )
            is com.anindra.messages.data.Repository.ExportResult.Error ->
                String.format(context.getString(R.string.settings_import_failed), result.message)
        }
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }

    fun dismissPinFlow() {
        // Clear the marker preview before the sheet leaves composition so no filled PIN shapes
        // survive its closing animation or reappear when the flow is opened again.
        pinInput = ""
        pinConfirm = ""
        pinError = null
        pendingImportUri = null
        pinMode = null
    }

    fun submitPin(mode: PinDialogMode) {
        val pin = pinInput.trim()
        when {
            mode == PinDialogMode.SET && pin.isEmpty() -> {
                dismissPinFlow()
                showRawBackupWarning = true
            }
            pin.length < 4 -> pinError = context.getString(R.string.settings_pin_error_too_short)
            mode == PinDialogMode.SET && pin != pinConfirm ->
                pinError = context.getString(R.string.settings_pin_error_mismatch)
            else -> {
                if (mode == PinDialogMode.SET) {
                    dismissPinFlow()
                    backingUp = true
                    vm.backupDatabase(pin) {
                        backingUp = false
                        reportExport(it)
                    }
                } else {
                    val uri = pendingImportUri
                    if (uri != null) {
                        dismissPinFlow()
                        vm.importDatabase(uri, pin, pendingImportMode, showImportResult)
                    }
                }
            }
        }
    }

    pinMode?.let { mode ->
        if (mode == PinDialogMode.SET) {
            BackupMessagesBottomSheet(
                sheetState = backupSheetState,
                backupFolder = backupFolder,
                pin = pinInput,
                pinConfirmation = pinConfirm,
                pinError = pinError,
                periodicBackup = periodicBackup,
                periodicInterval = vm.settings.periodicBackupInterval,
                onChooseFolder = {
                    backupFolderLauncher.launch(
                        if (backupFolder.isBlank()) null else Uri.parse(backupFolder)
                    )
                },
                onPinChange = { new ->
                    if (new.length <= 16 && new.all { it.isDigit() }) pinInput = new
                },
                onPinConfirmationChange = { new ->
                    if (new.length <= 16 && new.all { it.isDigit() }) pinConfirm = new
                },
                onPeriodicBackupChange = { enabled ->
                    periodicBackup = enabled
                    vm.settings.periodicBackupEnabled = enabled
                    PeriodicBackupScheduler.apply(
                        context,
                        enabled,
                        vm.settings.periodicBackupInterval
                    )
                },
                onPeriodicIntervalChange = { value ->
                    vm.settings.periodicBackupInterval = value
                    PeriodicBackupScheduler.apply(context, true, value)
                },
                onDismissRequest = ::dismissPinFlow,
                onSave = { submitPin(PinDialogMode.SET) }
            )
        } else {
            ExpressiveSettingsActionSheet(
                title = stringResource(R.string.settings_pin_dialog_enter),
                onDismissRequest = ::dismissPinFlow,
                actions = listOf(
                    cancelSheetAction(::dismissPinFlow),
                    ExpressiveSheetAction(
                        label = stringResource(R.string.settings_import),
                        onClick = { submitPin(PinDialogMode.ENTER) }
                    )
                )
            ) {
                GroupedRowCard(position = RowPosition.SINGLE) {
                    Column(Modifier.padding(16.dp)) {
                        ExpressivePinField(
                            value = pinInput,
                            onValueChange = { new ->
                                if (new.length <= 16 && new.all { it.isDigit() }) {
                                    pinInput = new
                                }
                            },
                            label = stringResource(R.string.settings_pin_enter),
                            isError = pinError != null
                        )
                        if (pinError != null) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = pinError!!,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }

    if (showRawBackupWarning) {
        ExpressiveSettingsActionSheet(
            title = stringResource(R.string.settings_backup_unencrypted_title),
            supportingText = stringResource(R.string.settings_backup_unencrypted_warning),
            onDismissRequest = { showRawBackupWarning = false },
            actions = listOf(
                cancelSheetAction { showRawBackupWarning = false },
                ExpressiveSheetAction(
                    label = stringResource(R.string.settings_backup_unencrypted_confirm),
                    style = ExpressiveSheetActionStyle.DESTRUCTIVE,
                    onClick = {
                        showRawBackupWarning = false
                        backingUp = true
                        vm.backupDatabaseUnencrypted {
                            backingUp = false
                            reportExport(it, encrypted = false)
                        }
                    }
                )
            )
        )
    }

    val importLoading = vm.importLoading.value
    if (importLoading != null) {
        ExpressiveSettingsActionSheet(
            title = stringResource(R.string.settings_loading),
            onDismissRequest = {},
            actions = emptyList(),
            dismissible = false
        ) {
            GroupedRowCard(position = RowPosition.SINGLE) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = context.getString(
                            R.string.settings_loading_progress,
                            importLoading
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }

}

@Composable
fun SettingsGroup(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        content()
    }
}

/**
 * Search results as a plain list of names, the way a dialler suggests contacts.
 *
 * The point is to get to a setting rather than to re-show the settings list
 * filtered: picking a name closes search and scrolls the real card into view, so
 * the switch the user was after is the one they land on.
 */
@Composable
internal fun SettingsSearchResults(
    results: List<Int>,
    onPick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        if (results.isEmpty()) {
            Text(
                stringResource(R.string.settings_search_none),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            SettingsGroup {
                results.forEach { rowRes ->
                    val label = stringResource(rowRes)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPick(rowRes) }
                            .heightIn(min = if (LocalLargeTouchTargets.current) 72.dp else 60.dp)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Text(label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

private fun themeLabel(mode: String, context: android.content.Context) = when (mode) {
    "light" -> context.getString(R.string.settings_theme_light)
    "dark" -> context.getString(R.string.settings_theme_dark)
    "amoled" -> context.getString(R.string.settings_theme_amoled)
    "dynamic" -> context.getString(R.string.settings_theme_dynamic)
    else -> context.getString(R.string.settings_theme_system)
}

/**
 * A single-choice group of [options] (label to optional supporting text),
 * following the Material 3 radio button guidelines: stacked vertically, one
 * option always selected, and the whole row is the tap target so either the
 * radio or its label selects. Selection does not act on its own - the dialog's
 * confirm button does.
 */
@Composable
internal fun ImportRadioGroup(
    options: List<Pair<String, String>>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Column(Modifier.selectableGroup()) {
        options.forEachIndexed { index, (label, _) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .selectable(
                        selected = selectedIndex == index,
                        onClick = { onSelect(index) },
                        role = Role.RadioButton
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                RadioButton(selected = selectedIndex == index, onClick = null)
                Spacer(Modifier.width(12.dp))
                Text(label, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
fun SettingsRow(
    title: String,
    subtitle: String?,
    checked: Boolean? = null,
    onChecked: ((Boolean) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true
) {
    val contentAlpha = if (enabled) 1f else 0.38f
    // A flat full-width band of primaryContainer read as a broken card. Inset,
    // rounded and low-alpha, it reads as a pointer at one row.
    val highlightColor by animateColorAsState(
        targetValue = if (LocalHighlightedSetting.current == title) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(
            durationMillis = 220,
            easing = FastOutSlowInEasing
        ),
        label = "settings-row-highlight"
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(highlightColor)
            .clickable(enabled = enabled && (onClick != null || checked != null)) {
                if (checked != null && onChecked != null) onChecked(!checked) else onClick?.invoke()
            }
            .heightIn(min = if (LocalLargeTouchTargets.current) 72.dp else 60.dp)
            .padding(horizontal = 10.dp, vertical = 12.dp)
    ) {
        Column(Modifier.weight(1f).alpha(contentAlpha)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (checked != null && onChecked != null) {
            Spacer(Modifier.width(8.dp))
            Switch(
                checked = checked,
                onCheckedChange = { onChecked(it) },
                enabled = enabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.primary,
                    checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                    uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            )
        }
    }
}
