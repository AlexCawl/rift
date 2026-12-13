package dev.alexcawl.rift.dataset.domain

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class UiButton(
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
    var color: Color = Color.Unspecified,
    var contentColor: Color = Color.Unspecified,
    var shape: Shape = RoundedCornerShape(20.dp),
    var enabled: Boolean = true,
) : UiContainer

inline fun button(id: String, block: UiButton.() -> Unit = {}): UiButton = UiButton(id).apply(block)
