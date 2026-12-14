package dev.alexcawl.rift.dataset.mutator.engine

import dev.alexcawl.rift.dataset.domain.components.UiElement

object RemoveElement : Mutation {
    override fun mutate(element: UiElement?): UiElement? {
        requireNotNull(element) { "Removal requires an existing element" }
        return null
    }
}
