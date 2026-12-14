package dev.alexcawl.rift.dataset.mutator.engine

import dev.alexcawl.rift.dataset.domain.components.UiElement

fun interface Mutation {
    fun mutate(element: UiElement?): UiElement?
}
