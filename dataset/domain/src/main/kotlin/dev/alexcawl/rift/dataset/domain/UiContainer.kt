package dev.alexcawl.rift.dataset.domain

sealed interface UiContainer : UiElement {
    var children: List<UiElement>
}

inline fun UiContainer.child(element: () -> UiElement) {
    val child = element()
    children = children + child
}
