package dev.alexcawl.rift.dataset.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter

typealias PainterResolver = @Composable (String) -> Painter
