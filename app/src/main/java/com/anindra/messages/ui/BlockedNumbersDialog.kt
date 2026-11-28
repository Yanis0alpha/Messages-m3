package com.anindra.messages.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.anindra.messages.R
import com.anindra.messages.data.BlockedNumber

/**
 * Every blocked number, reachable (#405 follow-up).
 *
 * The count in the settings row and the rows here are the same list, so a
 * dialog that only painted the first screenful read as a bug in the count: a
 * reporter with 164 blocked senders saw 14 and no page after them. A dialog
 * whose text slot is a plain `Column` is clipped by its finite height, and the
 * rows past that point get zero height rather than a scrollbar. The shared
 * settings action sheet owns the scrolling so every blocked number remains reachable.
 */
@Composable
internal fun BlockedNumbersDialog(
    blockedNumbers: List<BlockedNumber>,
    onUnblock: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ExpressiveSettingsActionSheet(
        title = stringResource(R.string.settings_blocked_numbers_title),
        onDismissRequest = onDismiss,
        actions = listOf(
            ExpressiveSheetAction(
                label = stringResource(R.string.common_close),
                onClick = onDismiss,
                style = ExpressiveSheetActionStyle.SECONDARY
            )
        )
    ) {
        GroupedRowCard(position = RowPosition.SINGLE) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                if (blockedNumbers.isEmpty()) {
                    Text(
                        stringResource(R.string.settings_blocked_numbers_none),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    blockedNumbers.forEach { entry ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                formatPhoneNumber(entry.number),
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { onUnblock(entry.number) }) {
                                Text(stringResource(R.string.common_unblock))
                            }
                        }
                    }
                }
            }
        }
    }

}
