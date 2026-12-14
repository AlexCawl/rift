package dev.alexcawl.rift.dataset.mutator.engine

import dev.alexcawl.rift.dataset.domain.components.UiElement

class AddElement(val element: UiElement) : Mutation {
    override fun mutate(element: UiElement?): UiElement {
        require(element == null) { "Insertion requires an empty slot" }
        return this.element.copyTree()
    }
}
