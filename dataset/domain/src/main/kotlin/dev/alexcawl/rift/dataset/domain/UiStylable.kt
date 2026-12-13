package dev.alexcawl.rift.dataset.domain

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp

interface UiStylable {
    var width: UiDimension
    var height: UiDimension
    var padding: PaddingValues?
    var offsetX: Dp
    var offsetY: Dp
    var alpha: Float
    var background: Color
    var clip: Shape?
}
