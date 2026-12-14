package dev.alexcawl.rift.dataset.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.node.RootForTest
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.IntSize
import dev.alexcawl.rift.dataset.core.Frame
import dev.alexcawl.rift.dataset.generator.CaptureGeometry
import dev.alexcawl.rift.dataset.generator.DatasetCatalog
import dev.alexcawl.rift.dataset.generator.DatasetRenderSource
import dev.alexcawl.rift.dataset.generator.NodeGeometry
import dev.alexcawl.rift.dataset.generator.RenderRequest
import dev.alexcawl.rift.dataset.ui.LocalArtworkSizeObserver
import dev.alexcawl.rift.dataset.ui.Render
import dev.alexcawl.rift.dataset.ui.RiftPreview
import java.io.File
import kotlin.math.ceil
import kotlin.math.floor
import kotlinx.serialization.json.Json

private val work = System.getenv("RIFT_DATASET_DIR")?.let(::File)

class DatasetPreviewProvider : PreviewParameterProvider<RenderRequest> {
    private val requests: List<RenderRequest> by lazy {
        val states = if (work != null) {
            DatasetRenderSource(work).requests()
        } else DatasetCatalog.scenes.map { (key, create) -> RenderRequest(key, create()) }
        states.mapIndexed { index, request -> RenderRequest(request.key, request.scene, index) }
    }
    override val values: Sequence<RenderRequest> get() = requests.asSequence()
    override fun getDisplayName(index: Int) = if (work != null) "r${index.toString().padStart(6, '0')}" else requests[index].key
}

@RiftPreview
@Composable
fun DatasetPreview(@PreviewParameter(DatasetPreviewProvider::class) request: RenderRequest) {
    val root = LocalView.current as RootForTest
    val density = LocalDensity.current.density
    val artworkSizes = remember(request) { mutableMapOf<String, IntSize>() }
    Box(Modifier.fillMaxSize().background(Color.White).onGloballyPositioned { coordinates ->
        val directory = work?.resolve("geometry")
        if (directory != null) {
            directory.mkdirs()
            val nodes = root.semanticsOwner.getAllSemanticsNodes(mergingEnabled = false).mapNotNull { node ->
                val id = node.config.getOrNull(SemanticsProperties.TestTag) ?: return@mapNotNull null
                val bounds = node.boundsInWindow
                val content = artworkSizes[id] ?: node.size
                NodeGeometry(
                    id,
                    Frame(
                        floor(bounds.left).toInt().coerceIn(0, coordinates.size.width),
                        floor(bounds.top).toInt().coerceIn(0, coordinates.size.height),
                        ceil(bounds.right).toInt().coerceIn(0, coordinates.size.width),
                        ceil(bounds.bottom).toInt().coerceIn(0, coordinates.size.height),
                    ),
                    node.positionInWindow.x, node.positionInWindow.y, node.size.width, node.size.height,
                    content.width, content.height,
                )
            }
            File(directory, "${request.index}-${density.toInt()}.json").writeText(Json.encodeToString(CaptureGeometry(coordinates.size.width, coordinates.size.height, density, nodes)))
        }
    }) {
        CompositionLocalProvider(LocalArtworkSizeObserver provides { id, size -> artworkSizes[id] = size }) {
            MaterialTheme { Render(request.scene) }
        }
    }
}
