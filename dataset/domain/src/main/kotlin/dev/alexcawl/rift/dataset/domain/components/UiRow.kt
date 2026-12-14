package dev.alexcawl.rift.dataset.domain.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment
import dev.alexcawl.rift.dataset.domain.UiStyle
import dev.alexcawl.rift.dataset.domain.mutators.HorizontalArrangementMutator
import dev.alexcawl.rift.dataset.domain.mutators.VerticalAlignmentMutator
import dev.alexcawl.rift.dataset.mutator.annotations.Mutatable
import dev.alexcawl.rift.dataset.mutator.annotations.MutateWith

@Mutatable
data class UiRow(
    override val id: String,
    override var children: List<UiElement> = emptyList(),
    override var style: UiStyle = UiStyle(),
    @MutateWith(HorizontalArrangementMutator::class) var arrangement: Arrangement.Horizontal = Arrangement.Start,
    @MutateWith(VerticalAlignmentMutator::class) var alignment: Alignment.Vertical = Alignment.Top,
) : UiContainer

inline fun row(id: String, block: UiRow.() -> Unit = {}): UiRow = UiRow(id).apply(block)
