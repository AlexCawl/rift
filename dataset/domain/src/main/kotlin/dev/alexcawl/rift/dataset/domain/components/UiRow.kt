package dev.alexcawl.rift.dataset.domain.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment
import dev.alexcawl.rift.dataset.domain.UiStyle
import dev.alexcawl.rift.dataset.domain.mutators.HorizontalArrangementMutator
import dev.alexcawl.rift.dataset.domain.mutators.VerticalAlignmentMutator
import dev.alexcawl.rift.dataset.mutator.annotations.IgnoreMutation
import dev.alexcawl.rift.dataset.mutator.annotations.Mutatable
import dev.alexcawl.rift.dataset.mutator.annotations.MutateWith

@Mutatable
data class UiRow(
    @IgnoreMutation override val id: String,
    @IgnoreMutation override val children: List<UiElement> = emptyList(),
    override val style: UiStyle = UiStyle(),
    @MutateWith(HorizontalArrangementMutator::class) val arrangement: Arrangement.Horizontal = Arrangement.Start,
    @MutateWith(VerticalAlignmentMutator::class) val alignment: Alignment.Vertical = Alignment.Top,
) : UiContainer
