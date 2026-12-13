package dev.alexcawl.rift.dataset.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.platform.testTag
import dev.alexcawl.rift.dataset.domain.UiDimension
import dev.alexcawl.rift.dataset.domain.UiElement

internal fun Modifier.elementStyle(element: UiElement, includePadding: Boolean): Modifier {
    var result = offset(element.offsetX, element.offsetY)
    result = when (val width = element.width) {
        UiDimension.Wrap -> result
        UiDimension.Fill -> result.fillMaxWidth()
        is UiDimension.Fixed -> result.width(width.value)
    }
    result = when (val height = element.height) {
        UiDimension.Wrap -> result
        UiDimension.Fill -> result.fillMaxHeight()
        is UiDimension.Fixed -> result.height(height.value)
    }
    result = result.alpha(element.alpha)
    element.clip?.let { result = result.clip(it) }
    if (element.background.isSpecified) result = result.background(element.background)
    result = result.testTag(element.id)
    if (includePadding) element.padding?.let { result = result.padding(it) }
    return result
}
