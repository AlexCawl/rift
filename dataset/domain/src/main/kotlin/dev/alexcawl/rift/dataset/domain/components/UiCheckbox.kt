package dev.alexcawl.rift.dataset.domain.components

import androidx.compose.ui.graphics.Color
import dev.alexcawl.rift.dataset.domain.UiStyle
import dev.alexcawl.rift.dataset.domain.mutators.BooleanMutator
import dev.alexcawl.rift.dataset.domain.mutators.ColorMutator
import dev.alexcawl.rift.dataset.mutator.annotations.IgnoreMutation
import dev.alexcawl.rift.dataset.mutator.annotations.Mutatable
import dev.alexcawl.rift.dataset.mutator.annotations.MutateWith

@Mutatable
data class UiCheckbox(
    @IgnoreMutation override val id: String,
    @MutateWith(BooleanMutator::class) val checked: Boolean = false,
    override val style: UiStyle = UiStyle(),
    @MutateWith(BooleanMutator::class) val enabled: Boolean = true,
    @MutateWith(ColorMutator::class) val checkedColor: Color = Color.Unspecified,
    @MutateWith(ColorMutator::class) val uncheckedColor: Color = Color.Unspecified,
) : UiElement
