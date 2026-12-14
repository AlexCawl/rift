package dev.alexcawl.rift.dataset.mutator.engine

import dev.alexcawl.rift.dataset.domain.UiScene
import dev.alexcawl.rift.dataset.domain.components.UiContainer
import dev.alexcawl.rift.dataset.domain.components.UiElement

internal fun UiElement.copyTree(rename: (String) -> String = { it }): UiElement {
    val ids = mutableSetOf<String>()
    fun copy(node: UiElement): UiElement {
        require(ids.add(node.id)) { "Duplicate node ID: ${node.id}" }
        val clone = node.copyNode(rename(node.id))
        if (clone is UiContainer) clone.children = clone.children.map(::copy)
        return clone
    }
    return copy(this)
}

fun copyScene(scene: UiScene): UiScene = UiScene(scene.root?.copyTree())
