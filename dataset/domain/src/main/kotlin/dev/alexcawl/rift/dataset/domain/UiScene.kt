package dev.alexcawl.rift.dataset.domain

import dev.alexcawl.rift.dataset.domain.components.UiElement
import dev.alexcawl.rift.dataset.domain.components.UiText

data class UiScene(var root: UiElement? = null) {
    fun requireElement(targetId: String): UiElement =
        requireNotNull(root?.walk()?.firstOrNull { it.id == targetId }) { "Target '$targetId' was not found" }

    init {
        val ids = mutableSetOf<String>()
        root?.walk()?.forEach {
            require(it.id.isNotBlank()) { "Node ID must not be blank" }
            require(ids.add(it.id)) { "Duplicate node ID: ${it.id}" }
            if (it is UiText) require(it.maxLines > 0) { "maxLines must be positive" }
        }
    }
}

inline fun scene(root: () -> UiElement): UiScene = UiScene(root())
