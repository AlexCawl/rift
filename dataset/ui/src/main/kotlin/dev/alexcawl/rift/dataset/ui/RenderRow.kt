package dev.alexcawl.rift.dataset.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.alexcawl.rift.dataset.domain.components.UiRow

@Composable
internal fun RenderRow(element: UiRow, modifier: Modifier) {
    Row(
        modifier,
        horizontalArrangement = element.arrangement,
        verticalAlignment = element.alignment,
    ) {
        RenderChildren(element)
    }
}
