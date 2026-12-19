package dev.alexcawl.rift.dataset.domain.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.alexcawl.rift.dataset.domain.UiStyle
import dev.alexcawl.rift.dataset.domain.mutators.BooleanMutator
import dev.alexcawl.rift.dataset.domain.mutators.ColorMutator
import dev.alexcawl.rift.dataset.domain.mutators.PaddingMutator
import dev.alexcawl.rift.dataset.domain.mutators.ShapeMutator
import dev.alexcawl.rift.dataset.mutator.annotations.IgnoreMutation
import dev.alexcawl.rift.dataset.mutator.annotations.Mutatable
import dev.alexcawl.rift.dataset.mutator.annotations.MutateWith

@Mutatable
data class UiButton(
    @IgnoreMutation override val id: String,
    @IgnoreMutation override val children: List<UiElement> = emptyList(),
    override val style: UiStyle = UiStyle(),
    @MutateWith(ColorMutator::class) val color: Color = Color.Unspecified,
    @MutateWith(ColorMutator::class) val contentColor: Color = Color.Unspecified,
    @MutateWith(ShapeMutator::class) val shape: Shape = RoundedCornerShape(20.dp),
    @MutateWith(BooleanMutator::class) val enabled: Boolean = true,
    @MutateWith(PaddingMutator::class) val contentPadding: PaddingValues? = null,
) : UiContainer
