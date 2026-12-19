package dev.alexcawl.rift.dataset.domain

import dev.alexcawl.rift.dataset.domain.components.*

fun UiElement.walk(): Sequence<UiElement> = sequence {
    yield(this@walk)
    if (this@walk is UiContainer) {
        children.forEach { yieldAll(it.walk()) }
    }
}

internal fun UiContainer.withChildren(children: List<UiElement>): UiContainer = when (this) {
    is UiBox -> copy(children = children)
    is UiButton -> copy(children = children)
    is UiCard -> copy(children = children)
    is UiColumn -> copy(children = children)
    is UiRow -> copy(children = children)
}

fun UiScene.replace(targetId: String, replacement: UiElement?): UiScene {
    require(replacement == null || replacement.id == targetId) { "Replacement must keep ID '$targetId'" }
    fun visit(node: UiElement): UiElement? {
        if (node.id == targetId) return replacement
        if (node !is UiContainer) return node
        for ((index, child) in node.children.withIndex()) {
            val updated = visit(child)
            if (updated === child) continue
            return node.withChildren(buildList {
                addAll(node.children)
                if (updated == null) removeAt(index) else set(index, updated)
            })
        }
        return node
    }
    val updated = root?.let(::visit)
    if (updated === root) {
        requireElement(targetId)
        return this
    }
    return copy(root = updated)
}

fun UiScene.withStyle(targetId: String, style: UiStyle): UiScene {
    val updated = when (val node = requireElement(targetId)) {
        is UiBox -> node.copy(style = style)
        is UiButton -> node.copy(style = style)
        is UiCard -> node.copy(style = style)
        is UiCheckbox -> node.copy(style = style)
        is UiColumn -> node.copy(style = style)
        is UiIcon -> node.copy(style = style)
        is UiImage -> node.copy(style = style)
        is UiRow -> node.copy(style = style)
        is UiSwitch -> node.copy(style = style)
        is UiText -> node.copy(style = style)
    }
    return replace(targetId, updated)
}
