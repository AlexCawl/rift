package dev.alexcawl.rift.dataset.generator

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import dev.alexcawl.rift.dataset.core.ElementType
import dev.alexcawl.rift.dataset.core.Frame

data class RenderedNode(
    val id: String,
    val type: ElementType,
    val parent: String?,
    val frame: Frame,
    val position: IntOffset = IntOffset(frame.start, frame.top),
    val size: IntSize = IntSize(frame.end - frame.start, frame.bottom - frame.top),
    val contentSize: IntSize = size,
    val colors: List<Color> = emptyList(),
    val alpha: Float = 1f,
    val shapes: List<Shape> = emptyList(),
    val padding: List<PaddingValues> = emptyList(),
    val text: String? = null,
    val fontSize: TextUnit = TextUnit.Unspecified,
    val fontWeight: FontWeight? = null,
    val maxLines: Int? = null,
    val checked: Boolean? = null,
    val asset: Int? = null,
    val scale: ContentScale? = null,
    val surface: Boolean = false,
)

class CapturedRender(val image: PixelImage, nodes: List<RenderedNode>) {
    val nodes = nodes.associateBy { it.id }

    init {
        require(this.nodes.size == nodes.size) { "Duplicate captured node ID" }
        for (node in nodes) {
            val f = node.frame
            require(f.start in 0..image.width && f.end in f.start..image.width &&
                f.top in 0..image.height && f.bottom in f.top..image.height
            ) { "Captured frame is outside PNG: ${node.id}" }
        }
    }
}
