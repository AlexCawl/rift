package dev.alexcawl.rift.dataset.domain

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val emptyImageVector = ImageVector.Builder(
    name = "empty",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).build()

data class UiIcon(
    override val id: String,
    var imageVector: ImageVector = emptyImageVector,
    override var width: UiDimension = UiDimension.Wrap,
    override var height: UiDimension = UiDimension.Wrap,
    override var padding: PaddingValues? = null,
    override var offsetX: Dp = 0.dp,
    override var offsetY: Dp = 0.dp,
    override var alpha: Float = 1f,
    override var background: Color = Color.Unspecified,
    override var clip: Shape? = null,
    var tint: Color = Color.Unspecified,
    var contentDescription: String? = null,
) : UiElement

inline fun icon(id: String, block: UiIcon.() -> Unit = {}): UiIcon = UiIcon(id).apply(block)
