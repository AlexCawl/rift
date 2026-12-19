@file:OptIn(androidx.compose.ui.tooling.data.UiToolingDataApi::class)

package dev.alexcawl.rift.dataset.app

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.tooling.CompositionData
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendModeColorFilter
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutInfo
import androidx.compose.ui.platform.InspectableValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.tooling.data.Group
import androidx.compose.ui.tooling.data.NodeGroup
import androidx.compose.ui.tooling.data.asTree
import androidx.compose.ui.unit.*
import dev.alexcawl.rift.dataset.core.ElementType
import dev.alexcawl.rift.dataset.core.Frame
import dev.alexcawl.rift.dataset.domain.UiScene
import dev.alexcawl.rift.dataset.domain.components.*
import dev.alexcawl.rift.dataset.domain.walk
import dev.alexcawl.rift.dataset.generator.RenderedNode
import kotlin.math.ceil
import kotlin.math.floor

internal fun readTree(
    tables: Set<CompositionData>,
    tagged: List<SemanticsNode>,
    scene: UiScene,
    artwork: Map<String, IntSize>,
    viewport: IntSize,
): List<RenderedNode> {
    check(tables.isNotEmpty()) { "Compose did not provide inspection tables" }
    val origin = tagged.single { it.config[SemanticsProperties.TestTag] == CANVAS_TAG }.positionInWindow
    val nodes = tagged.associateBy { it.id }
    val models = scene.root?.walk().orEmpty().associateBy { it.id }
    val captured = mutableListOf<RenderedNode>()

    fun visit(group: Group, parent: String?) {
        val layout = (group as? NodeGroup)?.node as? LayoutInfo
        val node = nodes[layout?.semanticsId]
        val id = node?.config?.get(SemanticsProperties.TestTag)?.takeUnless { it == CANVAS_TAG }
        if (id != null) {
            captured += node.snapshot(group, models.getValue(id), parent, origin, viewport, artwork[id])
        }
        group.children.forEach { visit(it, id ?: parent) }
    }

    tables.forEach { visit(it.asTree(), null) }
    val missing = models.keys - captured.map { it.id }.toSet()
    check(missing.isEmpty()) { "Incomplete Compose tree: $missing" }
    return captured
}

private fun SemanticsNode.textLayout(): TextLayoutResult? {
    val query = config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action ?: return null
    val results = mutableListOf<TextLayoutResult>()
    return if (query(results)) results.singleOrNull() else null
}

private fun SemanticsNode.snapshot(
    group: Group, model: UiElement, parent: String?, origin: Offset, viewport: IntSize, artwork: IntSize?,
): RenderedNode {
    val bounds = boundsInWindow.translate(-origin)
    val position = positionInWindow - origin
    val frame = Frame(
        floor(bounds.left).toInt().coerceIn(0, viewport.width),
        floor(bounds.top).toInt().coerceIn(0, viewport.height),
        ceil(bounds.right).toInt().coerceIn(0, viewport.width),
        ceil(bounds.bottom).toInt().coerceIn(0, viewport.height),
    )
    val input = textLayout()?.layoutInput
    val colors = mutableListOf<Color>()
    val shapes = mutableListOf<Shape>()
    val padding = mutableListOf<PaddingValues>()
    var scale: ContentScale? = null
    var alpha = 1f
    for (info in group.modifierInfo) {
        val modifier = info.modifier as? InspectableValue ?: continue
        val args = modifier.inspectableElements.associate { it.name to it.value }
        when (modifier.nameFallback) {
            "background" -> (modifier.valueOverride as? Color)?.let(colors::add)
            "padding" -> (args["paddingValues"] as? PaddingValues)?.let(padding::add)
            "graphicsLayer" -> {
                alpha *= args["alpha"] as? Float ?: 1f
                if (args["clip"] == true) (args["shape"] as? Shape)?.takeUnless { it == RectangleShape }?.let(shapes::add)
            }
            "paint" -> {
                scale = args["contentScale"] as? ContentScale
                (args["colorFilter"] as? BlendModeColorFilter)?.let { colors += it.color }
            }
        }
    }
    val type = when (model) {
        is UiText -> ElementType.Text
        is UiIcon -> ElementType.Icon
        is UiImage -> ElementType.Image
        else -> ElementType.Widget
    }
    return RenderedNode(
        id = model.id, type = type, parent = parent, frame = frame,
        position = position.round(), size = size, contentSize = artwork ?: size,
        colors = colors + listOfNotNull(input?.style?.color),
        alpha = alpha, shapes = shapes, padding = padding,
        text = input?.text?.text, fontSize = input?.style?.fontSize ?: TextUnit.Unspecified,
        fontWeight = input?.style?.fontWeight, maxLines = input?.maxLines,
        checked = config.getOrNull(SemanticsProperties.ToggleableState)?.let { it == ToggleableState.On },
        asset = (model as? UiImage)?.asset ?: (model as? UiIcon)?.asset,
        scale = scale, surface = type == ElementType.Widget && colors.isNotEmpty(),
    )
}
