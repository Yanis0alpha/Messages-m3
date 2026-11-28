package com.anindra.messages.diagnostics

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.anindra.messages.R
import com.anindra.messages.ui.ExpressiveSettingsActionSheet
import com.anindra.messages.ui.ExpressiveSheetAction
import com.anindra.messages.ui.ExpressiveSheetActionStyle
import com.anindra.messages.ui.GroupedRowCard
import com.anindra.messages.ui.RowPosition

@Composable
fun DiagnosticsDialog(
    report: String,
    onCopy: () -> Unit,
    onDismiss: () -> Unit
) {
    ExpressiveSettingsActionSheet(
        title = stringResource(R.string.diagnostics_title),
        onDismissRequest = onDismiss,
        actions = listOf(
            ExpressiveSheetAction(
                label = stringResource(R.string.diagnostics_close),
                onClick = onDismiss,
                style = ExpressiveSheetActionStyle.SECONDARY
            ),
            ExpressiveSheetAction(
                label = stringResource(R.string.diagnostics_copy),
                onClick = onCopy
            )
        )
    ) {
        GroupedRowCard(position = RowPosition.SINGLE) {
            Text(
                text = report,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
