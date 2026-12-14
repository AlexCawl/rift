package dev.alexcawl.rift.dataset.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.alexcawl.rift.dataset.domain.components.UiColumn

@Composable
internal fun RenderColumn(element: UiColumn, modifier: Modifier) {
    Column(
        modifier,
        verticalArrangement = element.arrangement,
        horizontalAlignment = element.alignment,
    ) {
        RenderChildren(element)
    }
}
