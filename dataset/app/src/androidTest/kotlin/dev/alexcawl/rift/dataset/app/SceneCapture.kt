package dev.alexcawl.rift.dataset.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.tooling.CompositionData
import androidx.compose.runtime.tooling.LocalInspectionTables
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.isDebugInspectorInfoEnabled
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.*
import dev.alexcawl.rift.dataset.domain.UiScene
import dev.alexcawl.rift.dataset.generator.CapturedRender
import dev.alexcawl.rift.dataset.generator.PixelImage
import dev.alexcawl.rift.dataset.ui.LocalArtworkSizeObserver
import dev.alexcawl.rift.dataset.ui.Render

internal const val CANVAS_TAG = ""

internal fun ComposeContentTestRule.withSceneCapture(block: (SceneCapture) -> Unit) {
    val previous = isDebugInspectorInfoEnabled
    try {
        isDebugInspectorInfoEnabled = true
        block(SceneCapture(this))
    } finally {
        isDebugInspectorInfoEnabled = previous
    }
}

internal class SceneCapture(private val compose: ComposeContentTestRule) {
    private var tables = emptySet<CompositionData>()

    private class State(val scene: UiScene, val density: Int) {
        val artwork = mutableMapOf<String, IntSize>()
    }

    private var state by mutableStateOf<State?>(null)

    init {
        compose.setContent {
            val inspection = checkNotNull(LocalInspectionTables.current)
            SideEffect { tables = inspection }
            val current = state ?: return@setContent
            key(current) {
                CompositionLocalProvider(
                    LocalDensity provides Density(current.density.toFloat(), fontScale = 1f),
                    LocalLayoutDirection provides LayoutDirection.Ltr,
                    LocalArtworkSizeObserver provides { id, size -> current.artwork[id] = size },
                ) {
                    Box(
                        Modifier.requiredSize(360.dp, 800.dp)
                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                            .background(Color.White)
                            .testTag(CANVAS_TAG)
                    ) {
                        MaterialTheme { Render(current.scene) }
                    }
                }
            }
        }
    }

    fun capture(scene: UiScene, density: Int): CapturedRender {
        val current = State(scene, density)
        compose.runOnIdle { state = current }
        val bitmap = compose.onNodeWithTag(CANVAS_TAG, useUnmergedTree = true).captureToImage()
        val width = bitmap.width
        val height = bitmap.height
        check(width == 360 * density && height == 800 * density) {
            "Expected ${360 * density}x${800 * density} canvas, got ${width}x$height. Use a larger Android display."
        }
        val pixels = IntArray(width * height)
        bitmap.readPixels(pixels)
        val tagged = SemanticsMatcher.keyIsDefined(SemanticsProperties.TestTag)
        val nodes = compose.onAllNodes(tagged, useUnmergedTree = true).fetchSemanticsNodes()
        val tree = compose.runOnIdle {
            readTree(tables, nodes, scene, current.artwork, IntSize(width, height))
        }
        return CapturedRender(PixelImage(width, height, pixels), tree)
    }
}
