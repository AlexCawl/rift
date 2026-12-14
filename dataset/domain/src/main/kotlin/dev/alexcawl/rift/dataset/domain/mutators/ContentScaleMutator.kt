package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.ui.layout.ContentScale
import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import dev.alexcawl.rift.dataset.mutator.annotations.choices

object ContentScaleMutator : Mutator<ContentScale> by choices(
    Change.Content,
    "fit" to ContentScale.Fit,
    "crop" to ContentScale.Crop,
)
