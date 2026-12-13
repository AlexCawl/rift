package dev.alexcawl.rift.dataset.domain

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class UiCheckbox(
    override val id: String,
    var checked: Boolean = false,
    override var width: UiDimension = UiDimension.Wrap,
    override var height: UiDimension = UiDimension.Wrap,
    override var padding: PaddingValues? = null,
    override var offsetX: Dp = 0.dp,
    override var offsetY: Dp = 0.dp,
    override var alpha: Float = 1f,
    override var background: Color = Color.Unspecified,
    override var clip: Shape? = null,
    var enabled: Boolean = true,
    var checkedColor: Color = Color.Unspecified,
    var uncheckedColor: Color = Color.Unspecified,
) : UiElement

inline fun checkbox(id: String, block: UiCheckbox.() -> Unit = {}): UiCheckbox = UiCheckbox(id).apply(block)
