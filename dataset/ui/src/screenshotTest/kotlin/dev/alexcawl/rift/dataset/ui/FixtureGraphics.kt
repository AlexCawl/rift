package dev.alexcawl.rift.dataset.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

internal val fixtureVector = ImageVector.Builder(
    name = "mark",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).apply {
    path(fill = SolidColor(Color.White)) {
        moveTo(0f, 0f)
        lineTo(24f, 0f)
        lineTo(24f, 24f)
        lineTo(0f, 24f)
        close()
    }
}.build()

internal val fixturePainterResolver: PainterResolver = { asset ->
    when (asset) {
        "photo" -> ColorPainter(Color(0xFF91B7B0))
        else -> error("Unknown image asset: $asset")
    }
}
