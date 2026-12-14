package dev.alexcawl.rift.dataset.domain.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.alexcawl.rift.dataset.domain.UiStyle
import dev.alexcawl.rift.dataset.domain.mutators.EnabledMutator
import dev.alexcawl.rift.dataset.domain.mutators.ColorMutator
import dev.alexcawl.rift.dataset.domain.mutators.PaddingMutator
import dev.alexcawl.rift.dataset.domain.mutators.ShapeMutator
import dev.alexcawl.rift.dataset.mutator.annotations.Mutatable
import dev.alexcawl.rift.dataset.mutator.annotations.MutateWith

@Mutatable
data class UiButton(
    override val id: String,
    override var children: List<UiElement> = emptyList(),
    override var style: UiStyle = UiStyle(),
    @MutateWith(ColorMutator::class) var color: Color = Color.Unspecified,
    @MutateWith(ColorMutator::class) var contentColor: Color = Color.Unspecified,
    @MutateWith(ShapeMutator::class) var shape: Shape = RoundedCornerShape(20.dp),
    @MutateWith(EnabledMutator::class) var enabled: Boolean = true,
    @MutateWith(PaddingMutator::class) var contentPadding: PaddingValues? = null,
) : UiContainer

inline fun button(id: String, block: UiButton.() -> Unit = {}): UiButton = UiButton(id).apply(block)
