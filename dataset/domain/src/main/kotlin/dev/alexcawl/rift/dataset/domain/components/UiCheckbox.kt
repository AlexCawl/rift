package dev.alexcawl.rift.dataset.domain.components

import androidx.compose.ui.graphics.Color
import dev.alexcawl.rift.dataset.domain.UiStyle
import dev.alexcawl.rift.dataset.domain.mutators.CheckedMutator
import dev.alexcawl.rift.dataset.domain.mutators.ColorMutator
import dev.alexcawl.rift.dataset.domain.mutators.EnabledMutator
import dev.alexcawl.rift.dataset.mutator.annotations.Mutatable
import dev.alexcawl.rift.dataset.mutator.annotations.MutateWith

@Mutatable
data class UiCheckbox(
    override val id: String,
    @MutateWith(CheckedMutator::class) var checked: Boolean = false,
    override var style: UiStyle = UiStyle(),
    @MutateWith(EnabledMutator::class) var enabled: Boolean = true,
    @MutateWith(ColorMutator::class) var checkedColor: Color = Color.Unspecified,
    @MutateWith(ColorMutator::class) var uncheckedColor: Color = Color.Unspecified,
) : UiElement

inline fun checkbox(id: String, block: UiCheckbox.() -> Unit = {}): UiCheckbox = UiCheckbox(id).apply(block)
