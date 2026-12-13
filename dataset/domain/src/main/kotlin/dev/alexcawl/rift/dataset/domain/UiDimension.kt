package dev.alexcawl.rift.dataset.domain

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp

@Immutable
sealed interface UiDimension {
    data object Wrap : UiDimension
    data object Fill : UiDimension

    @Immutable
    data class Fixed(val value: Dp) : UiDimension {
        init {
            require(value.value.isFinite() && value.value >= 0f) { "Size must be finite and non-negative" }
        }
    }
}
