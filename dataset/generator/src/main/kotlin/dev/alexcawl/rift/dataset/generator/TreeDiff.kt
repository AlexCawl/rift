package dev.alexcawl.rift.dataset.generator

import androidx.compose.ui.layout.ContentScale
import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.core.ElementType

internal fun RenderedNode.changesFrom(old: RenderedNode): MutableSet<Change> {
    val changes = mutableSetOf<Change>()
    if (colors != old.colors || alpha != old.alpha) changes += Change.Color
    if (shapes != old.shapes) changes += Change.Shape
    if (padding != old.padding) changes += Change.Layout
    if (text != old.text || fontWeight != old.fontWeight || maxLines != old.maxLines ||
        checked != old.checked || asset != old.asset || scale != old.scale
    ) changes += Change.Content

    when (type) {
        ElementType.Text -> if (fontSize != old.fontSize) changes += Change.Size
        ElementType.Widget -> if ((surface || old.surface) && size != old.size) changes += Change.Size
        ElementType.Icon, ElementType.Image -> {
            if (contentSize != old.contentSize) changes += Change.Size
            if (scale == ContentScale.Crop &&
                contentSize.width.toLong() * old.contentSize.height != old.contentSize.width.toLong() * contentSize.height
            ) changes += Change.Content
        }
    }
    return changes
}

internal fun CapturedRender.ancestors(node: RenderedNode) =
    generateSequence(node.parent) { nodes.getValue(it).parent }

internal fun CapturedRender.movedIndependently(
    before: CapturedRender, id: String, structural: Boolean, changes: Set<Change>,
): Boolean {
    val old = before.nodes.getValue(id)
    val current = nodes.getValue(id)
    if (old.position == current.position) return false
    val shift = current.position - old.position
    for (parent in ancestors(current)) {
        val origin = before.nodes[parent]?.position ?: continue
        if (nodes.getValue(parent).position - origin == shift) return false
    }
    if (structural || Change.Size !in changes && Change.Content !in changes) return true
    val dw = old.size.width - current.size.width
    val dh = old.size.height - current.size.height
    return shift.x !in listOf(0, dw, dw / 2) || shift.y !in listOf(0, dh, dh / 2)
}
