package com.anindra.messages.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import com.anindra.messages.AppViewModel
import com.anindra.messages.R
import com.anindra.messages.data.ScheduledMessage
import com.anindra.messages.data.ScheduledTime
import com.anindra.messages.data.SettingsStore
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

/**
 * Every scheduled message across all conversations, searchable by contact.
 * Rows are the same card the chat shows, so a schedule can be inspected and
 * moved from here without hunting for the conversation it belongs to.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduledMessagesScreen(
    vm: AppViewModel,
    onBack: () -> Unit,
    onOpenChat: (conversationId: Long) -> Unit
) {
    val scheduled by vm.scheduledMessages().collectAsState(initial = emptyList())
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<ScheduledMessage?>(null) }

    val contacts by vm.contacts.collectAsState()

    fun labelFor(sm: ScheduledMessage): String {
        val key = phoneKey(sm.address)
        val name = contacts.firstOrNull { phoneKey(it.number) == key }?.name
        return name?.takeIf { it.isNotBlank() } ?: formatPhoneNumber(sm.address)
    }

    val visible = remember(scheduled, query, contacts) {
        val q = query.trim()
        if (q.isEmpty()) scheduled
        else scheduled.filter { labelFor(it).contains(q, ignoreCase = true) }
    }

    BackHandler(enabled = searching) { searching = false; query = "" }
    BackHandler(enabled = !searching, onBack = onBack)

    val listState = rememberLazyListState()
    DynamicBackdropMotionTracker {
        listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
    }
    val closeSearch = {
        searching = false
        query = ""
    }
    ExpressiveSettingsScaffold(
        title = stringResource(R.string.settings_scheduled_title),
        onBack = if (searching) closeSearch else onBack,
        navigationContentDescription = stringResource(
            if (searching) R.string.icon_close_search else R.string.icon_back
        ),
        titleContent = {
            if (searching) {
                val focusRequester = remember { FocusRequester() }
                LaunchedEffect(Unit) { focusRequester.requestFocus() }
                TextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(stringResource(R.string.settings_scheduled_search)) },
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
                Text(stringResource(R.string.settings_scheduled_title))
            }
        },
        actions = {
            if (!searching) {
                ExpressiveSettingsHeaderIconButton(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = stringResource(R.string.icon_search),
                    onClick = { searching = true }
                )
            }
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            if (visible.isEmpty()) {
                ExpressiveSettingsEmptyState(
                    icon = if (scheduled.isEmpty()) Icons.Rounded.Schedule else Icons.Outlined.Search,
                    title = stringResource(
                        if (scheduled.isEmpty()) R.string.settings_scheduled_none
                        else R.string.settings_scheduled_no_match
                    ),
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = SettingsLayout.ROW_CONTENT_PADDING,
                        vertical = 4.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(visible, key = { it.id }) { sm ->
                        Column(Modifier.animateItem()) {
                        ScheduledRow(
                            address = sm.address,
                            label = labelFor(sm),
                            body = sm.body,
                            timestamp = sm.timestamp,
                            onOpenChat = { onOpenChat(sm.conversationId) },
                            onReschedule = { editing = sm },
                            onCancel = { vm.cancelScheduledMessage(sm.id) }
                        )
                        }
                    }
                }
            }
        }
    }

    editing?.let { sm ->
        ReschedulePicker(
            timestamp = sm.timestamp,
            onDone = { millis ->
                vm.rescheduleMessage(sm.id, millis)
                editing = null
            },
            onDismiss = { editing = null }
        )
    }
}

@Composable
internal fun ScheduledRow(
    address: String,
    label: String,
    body: String,
    timestamp: Long,
    onOpenChat: () -> Unit,
    onReschedule: () -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val is24Hour = is24HourFormat(context)

    ExpressiveSettingsCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            PersonAvatar(address)
            Spacer(Modifier.width(16.dp))
            Column(
                Modifier
                    .weight(1f)
                    .clickable { onOpenChat() }
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    context.getString(R.string.chat_scheduled_prefix) +
                        formatDateTime(
                            timestamp,
                            DateStyle.Day,
                            is24Hour,
                            SettingsStore.calendarSystemOf(context)
                        ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onReschedule,
                modifier = Modifier.size(A11y.touchTarget(32.dp))
            ) {
                Icon(
                    Icons.Rounded.Schedule,
                    stringResource(R.string.settings_scheduled_reschedule),
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onCancel,
                modifier = Modifier.size(A11y.touchTarget(32.dp))
            ) {
                Icon(
                    Icons.Rounded.Close,
                    stringResource(R.string.icon_cancel),
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** Date + time sheets that re-arm an existing schedule. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReschedulePicker(timestamp: Long, onDone: (Long) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val zone = ZoneId.systemDefault()
    val current = Instant.ofEpochMilli(timestamp).atZone(zone)
    var step by remember { mutableStateOf("date") }
    var pickedDate by remember { mutableStateOf<java.time.LocalDate?>(null) }
    var pickedMillis by remember {
        mutableStateOf(
            current.toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
    }

    if (step == "date") {
        ExpressiveSettingsActionSheet(
            title = stringResource(R.string.chat_select_date),
            onDismissRequest = onDismiss,
            contentHorizontalPadding = 0.dp,
            actions = listOf(
                cancelSheetAction(onDismiss),
                ExpressiveSheetAction(
                    label = stringResource(R.string.chat_next),
                    onClick = {
                        pickedDate = ScheduledTime.selectedDate(pickedMillis)
                        step = "time"
                    }
                )
            )
        ) {
            GroupedRowCard(
                position = RowPosition.SINGLE,
                modifier = Modifier.widthIn(max = 360.dp)
            ) {
                CalendarDatePicker(
                    utcMillis = pickedMillis,
                    calendar = SettingsStore.calendarSystemOf(context),
                    onPick = { pickedMillis = it },
                    showHeader = false
                )
            }
        }
    } else {
        val timePickerState = rememberTimePickerState(
            initialHour = current.hour,
            initialMinute = current.minute,
            is24Hour = is24HourFormat(context)
        )
        ExpressiveSettingsActionSheet(
            title = stringResource(R.string.chat_select_time),
            onDismissRequest = onDismiss,
            actions = listOf(
                cancelSheetAction(onDismiss),
                ExpressiveSheetAction(
                    label = stringResource(R.string.chat_schedule),
                    onClick = {
                        val day = pickedDate ?: current.toLocalDate()
                        onDone(
                            day.atTime(timePickerState.hour, timePickerState.minute)
                                .atZone(zone).toInstant().toEpochMilli()
                        )
                    }
                )
            )
        ) {
            GroupedRowCard(position = RowPosition.SINGLE) {
                TimePicker(
                    state = timePickerState,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }

}
