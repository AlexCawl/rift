package dev.alexcawl.rift.dataset.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.alexcawl.rift.dataset.domain.UiDimension
import dev.alexcawl.rift.dataset.domain.UiStyle

internal fun Modifier.applyStyle(style: UiStyle, id: String): Modifier {
    var result = this
    if (style.offsetX != 0.dp || style.offsetY != 0.dp) result = result.offset(style.offsetX, style.offsetY)
    result = when (val width = style.width) {
        UiDimension.Wrap -> result
        UiDimension.Fill -> result.fillMaxWidth()
        is UiDimension.Fixed -> result.width(width.value)
    }
    result = when (val height = style.height) {
        UiDimension.Wrap -> result
        UiDimension.Fill -> result.fillMaxHeight()
        is UiDimension.Fixed -> result.height(height.value)
    }
    if (style.alpha != 1f) result = result.alpha(style.alpha)
    style.clip?.let { result = result.clip(it) }
    val hasBackground = style.background.isSpecified && style.background.alpha > 0f
    if (hasBackground) result = result.background(style.background).testTag(id)
    style.padding?.let { result = result.padding(it) }
    return if (hasBackground) result else result.testTag(id)
}
