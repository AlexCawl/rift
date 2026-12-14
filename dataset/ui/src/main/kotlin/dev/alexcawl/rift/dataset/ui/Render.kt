package dev.alexcawl.rift.dataset.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import dev.alexcawl.rift.dataset.domain.*
import dev.alexcawl.rift.dataset.domain.components.UiBox
import dev.alexcawl.rift.dataset.domain.components.UiButton
import dev.alexcawl.rift.dataset.domain.components.UiCard
import dev.alexcawl.rift.dataset.domain.components.UiCheckbox
import dev.alexcawl.rift.dataset.domain.components.UiColumn
import dev.alexcawl.rift.dataset.domain.components.UiElement
import dev.alexcawl.rift.dataset.domain.components.UiIcon
import dev.alexcawl.rift.dataset.domain.components.UiImage
import dev.alexcawl.rift.dataset.domain.components.UiRow
import dev.alexcawl.rift.dataset.domain.components.UiSwitch
import dev.alexcawl.rift.dataset.domain.components.UiText

val LocalArtworkSizeObserver = staticCompositionLocalOf<((String, IntSize) -> Unit)?> { null }

@Composable
private fun Modifier.observeArtworkSize(id: String): Modifier {
    val observe = LocalArtworkSizeObserver.current ?: return this
    return onSizeChanged { observe(id, it) }
}

@Composable
fun Render(
    scene: UiScene,
    modifier: Modifier = Modifier,
) {
    scene.root?.let { RenderElement(it, modifier) }
}

@Composable
internal fun RenderElement(element: UiElement, modifier: Modifier = Modifier) {
    val styled = modifier.applyStyle(element.style, element.id)
    when (element) {
        is UiText -> RenderText(element, styled)
        is UiIcon -> RenderIcon(element, styled.observeArtworkSize(element.id))
        is UiImage -> RenderImage(element, styled.observeArtworkSize(element.id))
        is UiBox -> RenderBox(element, styled)
        is UiRow -> RenderRow(element, styled)
        is UiColumn -> RenderColumn(element, styled)
        is UiCard -> RenderCard(element, styled)
        is UiButton -> RenderButton(element, styled)
        is UiCheckbox -> RenderCheckbox(element, styled)
        is UiSwitch -> RenderSwitch(element, styled)
    }
}
