package dev.alexcawl.rift.dataset.generator

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import dev.alexcawl.rift.dataset.core.*
import dev.alexcawl.rift.dataset.domain.*
import dev.alexcawl.rift.dataset.domain.components.icon
import dev.alexcawl.rift.dataset.domain.components.text
import dev.alexcawl.rift.dataset.domain.mutators.ColorMutator
import dev.alexcawl.rift.dataset.mutator.engine.mutationFields
import java.awt.image.BufferedImage
import java.io.File
import java.nio.file.Files
import javax.imageio.ImageIO
import kotlinx.serialization.json.Json
import kotlin.test.*

class PipelineTest {
    private fun plan(conflict: Boolean): MutationPlan {
        fun baseline(id: String): UiScene {
            val root = if (conflict && id == "b") icon("root") else text("root")
            root.style = UiStyle(background = ColorMutator.alternatives(Color.Unspecified).getValue("blue"))
            return UiScene(root)
        }
        val fields = mutationFields().filter { it.key == "background" }
        return MutationPlan(listOf("a", "b").associateWith(::baseline), fields = fields)
    }

    private fun render(pipeline: DatasetPipeline, work: File) {
        val rendered = work.resolve("rendered").apply { mkdirs() }
        val directory = File(work, "geometry").apply { mkdirs() }
        for ((index, request) in pipeline.requests().withIndex()) {
            val root = request.scene.root!!
            val image = BufferedImage(8, 8, BufferedImage.TYPE_INT_ARGB)
            val color = if (root.style.alpha == 0f) Color.White else root.style.background
            for (x in 0..7) for (y in 0..7) image.setRGB(x, y, color.toArgb())
            ImageIO.write(image, "png", File(rendered, "DatasetPreview_mdpi_test_r${index.toString().padStart(6, '0')}.png"))
            val geometry = CaptureGeometry(8, 8, 1f, listOf(NodeGeometry(root.id, Frame(0, 0, 8, 8), 0f, 0f, 8, 8)))
            File(directory, "$index-1.json").writeText(Json.encodeToString(geometry))
        }
    }

    private fun execute(plan: MutationPlan, root: File): DatasetPipeline {
        val work = File(root, "work")
        val pipeline = DatasetPipeline(plan, work, File(root, "output"), maxRenderStates = 4, densities = listOf(1))
        pipeline.prepare()
        val manifest = Json.decodeFromString<DatasetManifest>(File(work, "plan.json").readText())
        for (index in manifest.batches.indices) {
            pipeline.begin(index); render(pipeline, work)
            pipeline.prepareProbes(); render(pipeline, work)
            pipeline.exportBatch()
        }
        pipeline.finish()
        return pipeline
    }

    @Test
    fun duplicatesAndConflictingLabelsAreResolvedAcrossBatches() {
        for (conflict in listOf(false, true)) {
            val root = Files.createTempDirectory("rift-pipeline-").toFile()
            try {
                execute(plan(conflict), root)
                val samples = File(root, "output").walkTopDown().filter { it.name == "annotation.json" }.map { Json.decodeFromString<Sample>(it.readText()) }.toList()
                assertEquals(if (conflict) 1 else 2, samples.size)
                assertEquals(1, samples.count { it.elements.isEmpty() })
                val results = Json.decodeFromString<Map<String, String>>(File(root, "work/results.json").readText()).values
                assertEquals(if (conflict) 2 else 0, results.count { it == "ambiguous-labels" })
                assertTrue(File(root, "output").walkTopDown().filter(File::isFile).all { it.name in setOf("before.png", "after.png", "annotation.json") })
            } finally { root.deleteRecursively() }
        }
    }

    @Test
    fun failedRenderCannotReplacePublishedDataset() {
        val root = Files.createTempDirectory("rift-failure-").toFile()
        try {
            val pipeline = execute(plan(false), root)
            fun contents() = File(root, "output").walkTopDown().filter(File::isFile).associate { it.relativeTo(root).path to it.readBytes().toList() }
            val original = contents()
            pipeline.prepare(); pipeline.begin(0)
            assertFailsWith<IllegalArgumentException> { pipeline.prepareProbes() }
            assertFailsWith<IllegalArgumentException> { pipeline.finish() }
            assertEquals(original, contents())
            assertFailsWith<IllegalArgumentException> { DatasetPipeline(plan(false), File(root, "small"), File(root, "output"), maxRenderStates = 1).prepare() }
            assertEquals(original, contents())
        } finally { root.deleteRecursively() }
    }
}
