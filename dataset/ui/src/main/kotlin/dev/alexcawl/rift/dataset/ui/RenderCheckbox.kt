package dev.alexcawl.rift.dataset.ui

import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.alexcawl.rift.dataset.domain.components.UiCheckbox

@Composable
internal fun RenderCheckbox(element: UiCheckbox, modifier: Modifier) {
    Checkbox(
        checked = element.checked,
        onCheckedChange = {},
        modifier = modifier,
        enabled = element.enabled,
        colors = CheckboxDefaults.colors(
            checkedColor = element.checkedColor,
            uncheckedColor = element.uncheckedColor,
        ),
    )
}
