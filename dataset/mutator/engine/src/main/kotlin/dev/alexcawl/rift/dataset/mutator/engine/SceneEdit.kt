package dev.alexcawl.rift.dataset.mutator.engine

import dev.alexcawl.rift.dataset.domain.UiScene
import dev.alexcawl.rift.dataset.domain.components.UiContainer
import dev.alexcawl.rift.dataset.domain.components.UiElement
import dev.alexcawl.rift.dataset.domain.walk

open class SceneEdit(val targetId: String, val mutation: Mutation, val index: Int? = null)

fun UiScene.mutate(targetId: String, mutation: Mutation, index: Int? = null): UiScene =
    replay(listOf(SceneEdit(targetId, mutation, index)))

fun UiScene.replay(edits: List<SceneEdit>): UiScene {
    var result = copyScene(this)
    for (edit in edits) {
        val target = result.requireElement(edit.targetId)
        if (edit.mutation is AddElement) {
            require(target is UiContainer) { "Target '${target.id}' must be a container" }
            val index = edit.index ?: target.children.size
            require(index in 0..target.children.size) { "Invalid insertion index $index for '${target.id}'" }
            target.children = target.children.toMutableList().apply { add(index, edit.mutation.mutate(null)) }
        } else {
            require(edit.index == null) { "Only insertion accepts an index" }
            val replacement = edit.mutation.mutate(target)
            require(replacement == null || replacement.id == target.id) { "Replacement must keep ID '${target.id}'" }
            result.replace(target, replacement)
        }
        result = UiScene(result.root)
    }
    return result
}

private fun UiScene.replace(target: UiElement, replacement: UiElement?) {
    if (root === target) {
        root = replacement
        return
    }
    val parent = requireNotNull(root).walk().filterIsInstance<UiContainer>()
        .first { container -> container.children.any { it === target } }
    parent.children = parent.children.mapNotNull { if (it === target) replacement else it }
}
