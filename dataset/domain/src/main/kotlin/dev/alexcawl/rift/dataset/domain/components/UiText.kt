package dev.alexcawl.rift.dataset.domain.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import dev.alexcawl.rift.dataset.domain.UiStyle
import dev.alexcawl.rift.dataset.domain.mutators.ColorMutator
import dev.alexcawl.rift.dataset.domain.mutators.FontSizeMutator
import dev.alexcawl.rift.dataset.domain.mutators.FontWeightMutator
import dev.alexcawl.rift.dataset.domain.mutators.MaxLinesMutator
import dev.alexcawl.rift.dataset.domain.mutators.TextMutator
import dev.alexcawl.rift.dataset.mutator.annotations.IgnoreMutation
import dev.alexcawl.rift.dataset.mutator.annotations.Mutatable
import dev.alexcawl.rift.dataset.mutator.annotations.MutateWith

@Mutatable
data class UiText(
    @IgnoreMutation override val id: String,
    @MutateWith(TextMutator::class) val text: String = "",
    override val style: UiStyle = UiStyle(),
    @MutateWith(ColorMutator::class) val color: Color = Color.Unspecified,
    @MutateWith(FontSizeMutator::class) val fontSize: TextUnit = 16.sp,
    @MutateWith(FontWeightMutator::class) val fontWeight: FontWeight = FontWeight.Normal,
    @MutateWith(MaxLinesMutator::class) val maxLines: Int = Int.MAX_VALUE,
) : UiElement
