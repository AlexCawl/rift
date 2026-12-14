package dev.alexcawl.rift.dataset.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.alexcawl.rift.dataset.domain.components.UiBox

@Composable
internal fun RenderBox(element: UiBox, modifier: Modifier) {
    Box(modifier, contentAlignment = element.alignment) {
        RenderChildren(element)
    }
}
