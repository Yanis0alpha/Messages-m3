package com.anindra.messages.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anindra.messages.R

internal enum class ExpressiveSheetActionStyle { PRIMARY, SECONDARY, DESTRUCTIVE }

internal data class ExpressiveSheetAction(
    val label: String,
    val onClick: () -> Unit,
    val style: ExpressiveSheetActionStyle = ExpressiveSheetActionStyle.PRIMARY,
    val enabled: Boolean = true
)

/** Connected action row shared by every Settings bottom sheet. */
@Composable
internal fun ExpressiveSheetActionGroup(
    actions: List<ExpressiveSheetAction>,
    modifier: Modifier = Modifier
) {
    if (actions.isEmpty()) return
    val groupState = rememberExpressiveButtonGroupState()
    val interactionSources = remember(actions.size) {
        List(actions.size) { MutableInteractionSource() }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ConnectedButtonGroupLayout.GAP)
    ) {
        actions.forEachIndexed { index, action ->
            val interactionSource = interactionSources[index]
            val pressed by interactionSource.collectIsPressedAsState()
            val outer = 28.dp
            val inner = if (actions.size == 1) outer else 8.dp
            val shape = RoundedCornerShape(
                topStart = if (index == 0) outer else inner,
                bottomStart = if (index == 0) outer else inner,
                topEnd = if (index == actions.lastIndex) outer else inner,
                bottomEnd = if (index == actions.lastIndex) outer else inner
            )
            val buttonModifier = Modifier
                .weight(1f)
                .height(56.dp)
                .expressiveButtonGroupItem(
                    state = groupState,
                    index = index,
                    count = actions.size,
                    pressed = pressed
                )

            when (action.style) {
                ExpressiveSheetActionStyle.SECONDARY -> OutlinedButton(
                    onClick = action.onClick,
                    modifier = buttonModifier,
                    enabled = action.enabled,
                    shape = shape,
                    interactionSource = interactionSource
                ) {
                    Text(action.label, maxLines = 2, textAlign = TextAlign.Center)
                }
                ExpressiveSheetActionStyle.PRIMARY -> Button(
                    onClick = action.onClick,
                    modifier = buttonModifier,
                    enabled = action.enabled,
                    shape = shape,
                    interactionSource = interactionSource
                ) {
                    Text(action.label, maxLines = 2, textAlign = TextAlign.Center)
                }
                ExpressiveSheetActionStyle.DESTRUCTIVE -> Button(
                    onClick = action.onClick,
                    modifier = buttonModifier,
                    enabled = action.enabled,
                    shape = shape,
                    interactionSource = interactionSource,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(action.label, maxLines = 2, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

/**
 * Standard Settings action sheet: fixed handle, centered title, freely flowing
 * explanation, card-based controls and one connected expressive action group.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ExpressiveSettingsActionSheet(
    title: String,
    onDismissRequest: () -> Unit,
    actions: List<ExpressiveSheetAction>,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    contentHorizontalPadding: Dp = 24.dp,
    dismissible: Boolean = true,
    content: (@Composable ColumnScope.() -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { dismissible || it != SheetValue.Hidden }
    )
    ExpressiveSettingsBottomSheet(
        onDismissRequest = if (dismissible) onDismissRequest else ({ }),
        sheetState = sheetState
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DialogText(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            )
            if (supportingText != null) {
                DialogText(
                    text = supportingText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
            if (content != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = contentHorizontalPadding),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    content = content
                )
            }
            ExpressiveSheetActionGroup(
                actions = actions,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }
    }
}

@Composable
internal fun cancelSheetAction(onClick: () -> Unit): ExpressiveSheetAction =
    ExpressiveSheetAction(
        label = stringResource(R.string.common_cancel),
        onClick = onClick,
        style = ExpressiveSheetActionStyle.SECONDARY
    )
