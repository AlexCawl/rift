package dev.alexcawl.rift.dataset.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.alexcawl.rift.dataset.domain.*

@Composable
fun Render(
    scene: UiScene,
    modifier: Modifier = Modifier,
) {
    RenderElement(scene.root, modifier)
}

@Composable
internal fun RenderElement(element: UiElement, modifier: Modifier = Modifier) {
    val styled = modifier.elementStyle(element, includePadding = element !is UiCard && element !is UiButton)
    when (element) {
        is UiText -> RenderText(element, styled)
        is UiIcon -> RenderIcon(element, styled)
        is UiImage -> RenderImage(element, styled)
        is UiBox -> RenderBox(element, styled)
        is UiRow -> RenderRow(element, styled)
        is UiColumn -> RenderColumn(element, styled)
        is UiCard -> RenderCard(element, styled)
        is UiButton -> RenderButton(element, styled)
        is UiCheckbox -> RenderCheckbox(element, styled)
        is UiSwitch -> RenderSwitch(element, styled)
    }
}
