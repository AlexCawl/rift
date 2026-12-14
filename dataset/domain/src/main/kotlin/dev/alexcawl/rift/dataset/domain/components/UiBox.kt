package dev.alexcawl.rift.dataset.domain.components

import androidx.compose.ui.Alignment
import dev.alexcawl.rift.dataset.domain.UiStyle
import dev.alexcawl.rift.dataset.domain.mutators.AlignmentMutator
import dev.alexcawl.rift.dataset.mutator.annotations.Mutatable
import dev.alexcawl.rift.dataset.mutator.annotations.MutateWith

@Mutatable
data class UiBox(
    override val id: String,
    override var children: List<UiElement> = emptyList(),
    override var style: UiStyle = UiStyle(),
    @MutateWith(AlignmentMutator::class) var alignment: Alignment = Alignment.TopStart,
) : UiContainer

inline fun box(id: String, block: UiBox.() -> Unit = {}): UiBox = UiBox(id).apply(block)
