package dev.alexcawl.rift.dataset.ui

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.isSpecified
import dev.alexcawl.rift.dataset.domain.UiImage

@Composable
internal fun RenderImage(element: UiImage, modifier: Modifier) {
    Image(
        painter = LocalPainterResolver.current(element.asset),
        contentDescription = element.contentDescription,
        modifier = modifier,
        contentScale = element.contentScale,
        colorFilter = if (element.tint.isSpecified) ColorFilter.tint(element.tint) else null,
    )
}
