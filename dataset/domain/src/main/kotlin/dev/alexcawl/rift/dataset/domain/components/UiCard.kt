package dev.alexcawl.rift.dataset.domain.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.alexcawl.rift.dataset.domain.UiStyle
import dev.alexcawl.rift.dataset.domain.mutators.ColorMutator
import dev.alexcawl.rift.dataset.domain.mutators.ShapeMutator
import dev.alexcawl.rift.dataset.mutator.annotations.Mutatable
import dev.alexcawl.rift.dataset.mutator.annotations.MutateWith

@Mutatable
data class UiCard(
    override val id: String,
    override var children: List<UiElement> = emptyList(),
    override var style: UiStyle = UiStyle(),
    @MutateWith(ColorMutator::class) var color: Color = Color.Unspecified,
    @MutateWith(ColorMutator::class) var contentColor: Color = Color.Unspecified,
    @MutateWith(ShapeMutator::class) var shape: Shape = RoundedCornerShape(12.dp),
) : UiContainer

inline fun card(id: String, block: UiCard.() -> Unit = {}): UiCard = UiCard(id).apply(block)
