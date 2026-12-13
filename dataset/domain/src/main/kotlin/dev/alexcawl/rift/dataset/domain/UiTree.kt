package dev.alexcawl.rift.dataset.domain

fun UiElement.walk(): Sequence<UiElement> = sequence {
    yield(this@walk)
    if (this@walk is UiContainer) {
        children.forEach { yieldAll(it.walk()) }
    }
}
