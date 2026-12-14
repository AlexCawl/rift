package dev.alexcawl.rift.dataset.domain.components

import dev.alexcawl.rift.dataset.domain.UiDsl

@UiDsl
sealed interface UiContainer : UiElement {
    var children: List<UiElement>
}

inline fun UiContainer.child(element: () -> UiElement) {
    val child = element()
    children = children + child
}
