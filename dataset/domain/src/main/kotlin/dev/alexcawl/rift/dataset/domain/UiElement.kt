package dev.alexcawl.rift.dataset.domain

@UiDsl
sealed interface UiElement : UiStylable {
    val id: String
}
