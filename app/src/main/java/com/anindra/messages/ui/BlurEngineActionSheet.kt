package com.anindra.messages.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.anindra.messages.R
import com.anindra.messages.data.BackdropBlurEngine

internal fun blurEngineLabelResource(engine: BackdropBlurEngine): Int = when (engine) {
    BackdropBlurEngine.TEXTURE -> R.string.settings_blur_engine_texture
    BackdropBlurEngine.PLATFORM -> R.string.settings_blur_engine_platform
    BackdropBlurEngine.HAZE_BLUR -> R.string.settings_blur_engine_haze_blur
    BackdropBlurEngine.LIQUID_GLASS -> R.string.settings_blur_engine_liquid_glass
}

/** Chooses the app-wide pipeline while keeping the validated texture engine as default. */
@Composable
internal fun BlurEngineActionSheet(
    current: BackdropBlurEngine,
    onApply: (BackdropBlurEngine) -> Unit,
    onDismissRequest: () -> Unit
) {
    var selected by remember(current) { mutableStateOf(current) }
    val options = BackdropBlurEngine.entries

    ExpressiveSettingsActionSheet(
        title = stringResource(R.string.settings_blur_engine_title),
        supportingText = stringResource(R.string.settings_blur_engine_subtitle),
        onDismissRequest = onDismissRequest,
        actions = listOf(
            cancelSheetAction(onDismissRequest),
            ExpressiveSheetAction(
                label = stringResource(R.string.common_ok),
                onClick = { onApply(selected) }
            )
        )
    ) {
        GroupedRowCard(position = RowPosition.SINGLE) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                options.forEach { engine ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selected = engine }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = selected == engine,
                            onClick = { selected = engine }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(blurEngineLabelResource(engine)))
                    }
                }
            }
        }
    }
}
