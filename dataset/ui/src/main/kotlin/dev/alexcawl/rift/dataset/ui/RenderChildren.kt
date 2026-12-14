package dev.alexcawl.rift.dataset.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import dev.alexcawl.rift.dataset.domain.components.UiContainer

@Composable
internal fun RenderChildren(element: UiContainer) {
    element.children.forEach { child ->
        key(child.id) { RenderElement(child) }
    }
}
