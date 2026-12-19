package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.ui.text.font.FontWeight
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

object FontWeightMutator : Mutator<FontWeight> by choices(
    FontWeight.Thin,
    FontWeight.ExtraLight,
    FontWeight.Light,
    FontWeight.Normal,
    FontWeight.Medium,
    FontWeight.SemiBold,
    FontWeight.Bold,
    FontWeight.ExtraBold,
    FontWeight.Black,
)
