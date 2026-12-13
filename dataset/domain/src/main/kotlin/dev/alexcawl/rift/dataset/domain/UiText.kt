package dev.alexcawl.rift.dataset.domain

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class UiText(
    override val id: String,
    var text: String = "",
    override var width: UiDimension = UiDimension.Wrap,
    override var height: UiDimension = UiDimension.Wrap,
    override var padding: PaddingValues? = null,
    override var offsetX: Dp = 0.dp,
    override var offsetY: Dp = 0.dp,
    override var alpha: Float = 1f,
    override var background: Color = Color.Unspecified,
    override var clip: Shape? = null,
    var color: Color = Color.Unspecified,
    var fontSize: TextUnit = 16.sp,
    var fontWeight: FontWeight = FontWeight.Normal,
    var maxLines: Int = Int.MAX_VALUE,
) : UiElement

inline fun text(id: String, block: UiText.() -> Unit = {}): UiText = UiText(id).apply(block)
