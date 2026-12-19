package dev.alexcawl.rift.dataset.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import dev.alexcawl.rift.dataset.generator.scenes.cardScene
import dev.alexcawl.rift.dataset.ui.Render
import dev.alexcawl.rift.dataset.ui.RiftPreview

@RiftPreview
@Composable
fun DatasetPreview() {
    MaterialTheme { Render(cardScene()) }
}
