package dev.alexcawl.rift.dataset.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.alexcawl.rift.dataset.domain.UiCard

@Composable
internal fun RenderCard(element: UiCard, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = element.shape,
        colors = CardDefaults.cardColors(
            containerColor = element.color,
            contentColor = element.contentColor,
        ),
    ) {
        Column(Modifier.padding(element.padding ?: PaddingValues())) {
            RenderChildren(element)
        }
    }
}
