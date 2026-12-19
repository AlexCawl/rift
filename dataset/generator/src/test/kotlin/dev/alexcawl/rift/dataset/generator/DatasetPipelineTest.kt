package dev.alexcawl.rift.dataset.generator

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import dev.alexcawl.rift.dataset.core.*
import dev.alexcawl.rift.dataset.domain.*
import dev.alexcawl.rift.dataset.domain.components.UiIcon
import dev.alexcawl.rift.dataset.domain.components.UiText
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import kotlinx.serialization.json.*
import kotlin.test.*

class DatasetPipelineTest {
    @get:Rule val temporary = TemporaryFolder()

    private fun plan(conflict: Boolean): MutationPlan {
        fun baseline(id: String): UiScene {
            val style = UiStyle(background = Color.Blue)
            val root = if (conflict && id == "b") UiIcon("root", style = style) else UiText("root", style = style)
            return UiScene(root)
        }
        val scenes = listOf("a", "b").associateWith(::baseline)
        return (0L..1000L).asSequence().map { MutationPlan(scenes, seed = it) }.first { plan ->
            val colors = plan.cases().filterNot { it.control }.map { it.after.root!!.style.background }.toList()
            colors.distinct().size == 1 && colors.first() != Color.Blue
        }
    }

    private fun render(scene: UiScene, density: Int): CapturedRender {
        val root = scene.root!!
        val color = if (root.style.alpha == 0f) Color.White else root.style.background
        val side = 8 * density
        val image = PixelImage(side, side, IntArray(side * side) { color.toArgb() })
        val type = if (root is UiIcon) ElementType.Icon else ElementType.Text
        val node = RenderedNode(root.id, type, null, Frame(0, 0, side, side), colors = listOf(color))
        return CapturedRender(image, listOf(node))
    }

    @Test
    fun duplicatesAndConflictingLabelsAreResolvedAcrossBatches() {
        for (conflict in listOf(false, true)) {
            val output = temporary.newFolder()
            val results = plan(conflict).generate(
                output, maxRenderStates = 7, densities = listOf(1),
                writePng = { image, file -> file.writeText(image.hash()) }, render = ::render,
            )
            val samples = output.walk().filter { it.name == "annotation.json" }
                .map { Json.decodeFromString<Sample>(it.readText()) }.toList()
            assertEquals(if (conflict) 1 else 2, samples.size)
            assertEquals(1, samples.count { it.elements.isEmpty() })
            assertEquals(if (conflict) 2 else 0, results.values.count { it == "ambiguous-labels" })
            assertEquals(if (conflict) 1 else 2, results.values.count { it == "duplicate" })
            assertEquals(4 * samples.size, output.walk().count { it.isFile })
            for ((path, status) in results) {
                val file = output.resolve(path).resolve("mutation.json")
                if (status !in setOf("control", "accepted")) {
                    assertFalse(file.exists())
                    continue
                }
                val log = Json.parseToJsonElement(file.readText()).jsonObject.getValue("mutations").jsonArray
                if (status == "control") {
                    assertTrue(log.isEmpty())
                } else {
                    val entry = log.single().jsonObject
                    assertEquals(JsonPrimitive("root"), entry["id"])
                    val changes = entry.getValue("changes").jsonArray
                    assertEquals(3, changes.size)
                    val background = changes.single { it.jsonObject["key"] == JsonPrimitive("UiStyle.background") }
                    assertEquals(JsonPrimitive("#FF0000FF"), background.jsonObject["before"])
                }
            }
        }
    }

    @Test
    fun reportOrderIsIndependentOfTheBatchBudget() {
        val plan = plan(false)
        fun report(budget: Int) = plan.generate(
            temporary.newFolder(), maxRenderStates = budget,
            writePng = { image, file -> file.writeText(image.hash()) }, render = ::render,
        ).entries.toList()
        assertEquals(report(512), report(14))
    }

    @Test
    fun incompleteBatchIsRejectedBeforeRendering() {
        assertFailsWith<IllegalArgumentException> {
            plan(false).batches(budget = 1, profiles = 2).first()
        }
    }
}
