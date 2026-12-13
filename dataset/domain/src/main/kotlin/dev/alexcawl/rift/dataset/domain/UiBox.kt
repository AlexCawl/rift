package dev.alexcawl.rift.dataset.domain

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class UiBox(
    override val id: String,
    override var children: List<UiElement> = emptyList(),
    override var width: UiDimension = UiDimension.Wrap,
    override var height: UiDimension = UiDimension.Wrap,
    override var padding: PaddingValues? = null,
    override var offsetX: Dp = 0.dp,
    override var offsetY: Dp = 0.dp,
    override var alpha: Float = 1f,
    override var background: Color = Color.Unspecified,
    override var clip: Shape? = null,
    var alignment: Alignment = Alignment.TopStart,
) : UiContainer

inline fun box(id: String, block: UiBox.() -> Unit = {}): UiBox = UiBox(id).apply(block)
