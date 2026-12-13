package dev.alexcawl.rift.dataset.domain

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class UiColumn(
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
    var arrangement: Arrangement.Vertical = Arrangement.Top,
    var alignment: Alignment.Horizontal = Alignment.Start,
) : UiContainer

inline fun column(id: String, block: UiColumn.() -> Unit = {}): UiColumn = UiColumn(id).apply(block)
