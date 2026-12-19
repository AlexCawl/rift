package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.ui.graphics.Color
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

object ColorMutator : Mutator<Color> by choices(
    Color.Black,
    Color.DarkGray,
    Color.Gray,
    Color.LightGray,
    Color.White,
    Color.Red,
    Color.Green,
    Color.Blue,
    Color.Yellow,
    Color.Cyan,
    Color.Magenta,
)
