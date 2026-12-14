package dev.alexcawl.rift.dataset.domain.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment
import dev.alexcawl.rift.dataset.domain.UiStyle
import dev.alexcawl.rift.dataset.domain.mutators.HorizontalAlignmentMutator
import dev.alexcawl.rift.dataset.domain.mutators.VerticalArrangementMutator
import dev.alexcawl.rift.dataset.mutator.annotations.Mutatable
import dev.alexcawl.rift.dataset.mutator.annotations.MutateWith

@Mutatable
data class UiColumn(
    override val id: String,
    override var children: List<UiElement> = emptyList(),
    override var style: UiStyle = UiStyle(),
    @MutateWith(VerticalArrangementMutator::class) var arrangement: Arrangement.Vertical = Arrangement.Top,
    @MutateWith(HorizontalAlignmentMutator::class) var alignment: Alignment.Horizontal = Alignment.Start,
) : UiContainer

inline fun column(id: String, block: UiColumn.() -> Unit = {}): UiColumn = UiColumn(id).apply(block)
