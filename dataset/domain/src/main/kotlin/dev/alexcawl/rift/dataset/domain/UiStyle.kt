package dev.alexcawl.rift.dataset.domain

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.alexcawl.rift.dataset.domain.mutators.AlphaMutator
import dev.alexcawl.rift.dataset.domain.mutators.ClipMutator
import dev.alexcawl.rift.dataset.domain.mutators.ColorMutator
import dev.alexcawl.rift.dataset.domain.mutators.HeightMutator
import dev.alexcawl.rift.dataset.domain.mutators.OffsetXMutator
import dev.alexcawl.rift.dataset.domain.mutators.OffsetYMutator
import dev.alexcawl.rift.dataset.domain.mutators.PaddingMutator
import dev.alexcawl.rift.dataset.domain.mutators.WidthMutator
import dev.alexcawl.rift.dataset.mutator.annotations.Mutatable
import dev.alexcawl.rift.dataset.mutator.annotations.MutateWith

@Mutatable
data class UiStyle(
    @MutateWith(WidthMutator::class) val width: UiDimension = UiDimension.Wrap,
    @MutateWith(HeightMutator::class) val height: UiDimension = UiDimension.Wrap,
    @MutateWith(PaddingMutator::class) val padding: PaddingValues? = null,
    @MutateWith(OffsetXMutator::class) val offsetX: Dp = 0.dp,
    @MutateWith(OffsetYMutator::class) val offsetY: Dp = 0.dp,
    @MutateWith(AlphaMutator::class) val alpha: Float = 1f,
    @MutateWith(ColorMutator::class) val background: Color = Color.Unspecified,
    @MutateWith(ClipMutator::class) val clip: Shape? = null,
)
