package dev.alexcawl.rift.dataset.ui

import androidx.compose.runtime.staticCompositionLocalOf

val LocalPainterResolver = staticCompositionLocalOf<PainterResolver> {
    { asset -> error("No PainterResolver provided for asset: $asset. Provide one through RiftTheme") }
}
