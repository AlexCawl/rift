package dev.alexcawl.rift.dataset.domain.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment
import dev.alexcawl.rift.dataset.domain.UiStyle
import dev.alexcawl.rift.dataset.domain.mutators.HorizontalAlignmentMutator
import dev.alexcawl.rift.dataset.domain.mutators.VerticalArrangementMutator
import dev.alexcawl.rift.dataset.mutator.annotations.IgnoreMutation
import dev.alexcawl.rift.dataset.mutator.annotations.Mutatable
import dev.alexcawl.rift.dataset.mutator.annotations.MutateWith

@Mutatable
data class UiColumn(
    @IgnoreMutation override val id: String,
    @IgnoreMutation override val children: List<UiElement> = emptyList(),
    override val style: UiStyle = UiStyle(),
    @MutateWith(VerticalArrangementMutator::class) val arrangement: Arrangement.Vertical = Arrangement.Top,
    @MutateWith(HorizontalAlignmentMutator::class) val alignment: Alignment.Horizontal = Alignment.Start,
) : UiContainer
