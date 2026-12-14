package dev.alexcawl.rift.dataset.domain.components

import dev.alexcawl.rift.dataset.domain.UiDsl
import dev.alexcawl.rift.dataset.domain.UiStyle

@UiDsl
sealed interface UiElement {
    val id: String

    var style: UiStyle
}
