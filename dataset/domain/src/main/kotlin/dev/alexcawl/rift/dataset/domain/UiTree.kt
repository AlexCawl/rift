package dev.alexcawl.rift.dataset.domain

import dev.alexcawl.rift.dataset.domain.components.UiContainer
import dev.alexcawl.rift.dataset.domain.components.UiElement

fun UiElement.walk(): Sequence<UiElement> = sequence {
    yield(this@walk)
    if (this@walk is UiContainer) {
        children.forEach { yieldAll(it.walk()) }
    }
}
