package dev.alexcawl.rift.dataset.domain.components

sealed interface UiContainer : UiElement {
    val children: List<UiElement>
}
