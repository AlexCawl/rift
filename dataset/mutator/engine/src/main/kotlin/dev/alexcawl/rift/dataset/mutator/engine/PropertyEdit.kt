package dev.alexcawl.rift.dataset.mutator.engine

import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.domain.components.UiElement

class PropertyEdit internal constructor(
    targetId: String,
    val property: String,
    val valueKey: String,
    val change: Change,
    val before: Any?,
    val after: Any?,
    update: UiElement.() -> Unit,
) : SceneEdit(targetId, ModifyElement(update)) {
    val key = listOf("property", targetId, property, valueKey).joinToString("") { "${it.length}:$it" }
}
