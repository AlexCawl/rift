package dev.alexcawl.rift.dataset.domain.components

import androidx.compose.ui.graphics.Color
import dev.alexcawl.rift.dataset.domain.UiStyle
import dev.alexcawl.rift.dataset.domain.mutators.CheckedMutator
import dev.alexcawl.rift.dataset.domain.mutators.ColorMutator
import dev.alexcawl.rift.dataset.domain.mutators.EnabledMutator
import dev.alexcawl.rift.dataset.mutator.annotations.Mutatable
import dev.alexcawl.rift.dataset.mutator.annotations.MutateWith

@Mutatable
data class UiSwitch(
    override val id: String,
    @MutateWith(CheckedMutator::class) var checked: Boolean = false,
    override var style: UiStyle = UiStyle(),
    @MutateWith(EnabledMutator::class) var enabled: Boolean = true,
    @MutateWith(ColorMutator::class) var checkedThumbColor: Color = Color.Unspecified,
    @MutateWith(ColorMutator::class) var checkedTrackColor: Color = Color.Unspecified,
    @MutateWith(ColorMutator::class) var uncheckedThumbColor: Color = Color.Unspecified,
    @MutateWith(ColorMutator::class) var uncheckedTrackColor: Color = Color.Unspecified,
) : UiElement

inline fun switch(id: String, block: UiSwitch.() -> Unit = {}): UiSwitch = UiSwitch(id).apply(block)
