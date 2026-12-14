package dev.alexcawl.rift.dataset.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.alexcawl.rift.dataset.domain.components.UiText

@Composable
internal fun RenderText(element: UiText, modifier: Modifier) {
    Text(
        text = element.text,
        modifier = modifier,
        color = element.color,
        fontSize = element.fontSize,
        fontWeight = element.fontWeight,
        maxLines = element.maxLines,
    )
}
