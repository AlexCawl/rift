package dev.alexcawl.rift.dataset.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun RiftTheme(
    painterResolver: PainterResolver = LocalPainterResolver.current,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalPainterResolver provides painterResolver) {
        MaterialTheme(content = content)
    }
}
