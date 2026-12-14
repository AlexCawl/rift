package dev.alexcawl.rift.dataset.ui

import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.alexcawl.rift.dataset.domain.components.UiSwitch

@Composable
internal fun RenderSwitch(element: UiSwitch, modifier: Modifier) {
    Switch(
        checked = element.checked,
        onCheckedChange = {},
        modifier = modifier,
        enabled = element.enabled,
        colors = SwitchDefaults.colors().copy(
            checkedThumbColor = element.checkedThumbColor,
            checkedTrackColor = element.checkedTrackColor,
            uncheckedThumbColor = element.uncheckedThumbColor,
            uncheckedTrackColor = element.uncheckedTrackColor,
        ),
    )
}
