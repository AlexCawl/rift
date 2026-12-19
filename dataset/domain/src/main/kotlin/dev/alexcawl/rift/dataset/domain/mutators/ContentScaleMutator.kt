package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.ui.layout.ContentScale
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

object ContentScaleMutator : Mutator<ContentScale> by choices(
    ContentScale.Fit,
    ContentScale.Crop,
    ContentScale.FillWidth,
    ContentScale.FillHeight,
    ContentScale.FillBounds,
    ContentScale.Inside,
    ContentScale.None,
)
