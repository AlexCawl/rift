package dev.alexcawl.rift.dataset.ui

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.alexcawl.rift.dataset.domain.components.UiButton

@Composable
internal fun RenderButton(element: UiButton, modifier: Modifier) {
    Button(
        onClick = {},
        modifier = modifier,
        enabled = element.enabled,
        shape = element.shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = element.color,
            contentColor = element.contentColor,
        ),
        contentPadding = element.contentPadding ?: ButtonDefaults.ContentPadding,
    ) {
        RenderChildren(element)
    }
}
