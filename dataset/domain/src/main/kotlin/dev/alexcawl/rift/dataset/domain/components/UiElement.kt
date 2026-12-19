package dev.alexcawl.rift.dataset.domain.components

import dev.alexcawl.rift.dataset.domain.UiStyle

sealed interface UiElement {
    val id: String

    val style: UiStyle
}
