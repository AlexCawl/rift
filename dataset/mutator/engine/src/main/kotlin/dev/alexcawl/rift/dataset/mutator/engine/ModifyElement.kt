package dev.alexcawl.rift.dataset.mutator.engine

import dev.alexcawl.rift.dataset.domain.components.UiElement

class ModifyElement(private val update: UiElement.() -> Unit) : Mutation {
    override fun mutate(element: UiElement?): UiElement =
        requireNotNull(element) { "Modification requires an existing element" }.copyTree().apply(update)
}

inline fun <reified T : UiElement> modifyElement(crossinline update: T.() -> Unit): ModifyElement =
    ModifyElement {
        require(this is T) { "Target '$id' must be ${T::class.java.simpleName}" }
        update()
    }
