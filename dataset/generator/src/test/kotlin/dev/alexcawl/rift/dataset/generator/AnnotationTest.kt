package dev.alexcawl.rift.dataset.generator

import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import dev.alexcawl.rift.dataset.core.*
import dev.alexcawl.rift.dataset.domain.*
import dev.alexcawl.rift.dataset.domain.components.UiBox
import dev.alexcawl.rift.dataset.domain.components.UiCard
import dev.alexcawl.rift.dataset.domain.components.UiContainer
import dev.alexcawl.rift.dataset.domain.components.UiElement
import dev.alexcawl.rift.dataset.domain.components.UiIcon
import dev.alexcawl.rift.dataset.domain.components.UiText
import dev.alexcawl.rift.dataset.domain.components.box
import dev.alexcawl.rift.dataset.domain.components.card
import dev.alexcawl.rift.dataset.domain.components.child
import dev.alexcawl.rift.dataset.domain.components.column
import dev.alexcawl.rift.dataset.domain.components.icon
import dev.alexcawl.rift.dataset.domain.components.image
import dev.alexcawl.rift.dataset.domain.components.text
import dev.alexcawl.rift.dataset.mutator.engine.*
import java.awt.image.BufferedImage
import java.io.File
import java.nio.file.Files
import javax.imageio.ImageIO
import kotlin.test.*
import kotlinx.serialization.json.Json

class AnnotationTest {
    private val fields = mutationFields().associateBy { it.key }

    private fun change(node: UiElement, property: String, key: String) =
        fields.getValue(property).choices(node).single { it.valueKey == key }

    private fun example(node: UiElement, vararg edits: SceneEdit) =
        MutationCase(CaseRef("test", 1, "key", emptyList()), UiScene(node), edits.toList())

    private fun result(
        case: MutationCase,
        render: (UiScene) -> Pair<BufferedImage, CaptureGeometry> = ::draw,
    ): AnnotationResult {
        val directory = Files.createTempDirectory("rift-annotation-").toFile()
        try {
            val store = CaptureStore(directory)
            fun capture(requests: List<RenderRequest>, phase: String) {
                for ((index, request) in requests.withIndex()) {
                    val (image, geometry) = render(request.scene)
                    val slot = "$phase-$index"
                    ImageIO.write(image, "png", File(directory, "$slot.png"))
                    File(directory, "$slot.json").writeText(Json.encodeToString(geometry))
                    store.register(request.key, 1, slot)
                }
            }
            capture(baseRenders(listOf(case)), "base")
            val targets = visibilityTargets(case, store.geometry(beforeKey(case), 1), store.geometry(afterKey(case), 1))
            val probes = listOf(beforeKey(case) to case.before, afterKey(case) to case.after).flatMap { (state, scene) -> scene.nodes().filter { it.id in targets }.map { VisibilityProbe(state, it.id) } }
            capture(probeRenders(listOf(case), probes), "probe")
            return AnnotationAssembler.assemble(case, store, 1)
        } finally { directory.deleteRecursively() }
    }

    @Test
    fun longerContentDoesNotAcquireSizeAndInvisibleShapeDoesNotAcquireALabel() {
        val title = text("root") { text = "Old" }
        val longer = example(title, change(title, "text.text", "long"))
        assertEquals(listOf(Change.Content), result(longer).sample!!.elements.single().changes)
        val mixed = example(title, change(title, "text.color", "red"), change(title, "clip", "rounded"))
        assertEquals(listOf(Change.Color), result(mixed).sample!!.elements.single().changes)
    }

    @Test
    fun fontScaleIsVerifiedWithTheNewTextConstraints() {
        val text = text("title") { text = "Old" }
        val color = change(text, "text.color", "red")
        val larger = change(text, "text.fontSize", "larger")
        for (limit in listOf(change(text, "width", "compact"), change(text, "height", "fill"))) {
            val mixed = example(text, color, larger, limit)
            val counter = mixed.counterfactual(larger.effectKey).root as UiText
            assertEquals(mixed.after.root!!.style, counter.style)
            assertEquals(text.fontSize, counter.fontSize)
            assertEquals(listOf(Change.Color, Change.Size), result(mixed).sample!!.elements.single().changes)
            val constrained = example(text, color, limit)
            assertEquals(listOf(Change.Color), result(constrained).sample!!.elements.single().changes)
        }
    }

    @Test
    fun visiblePixelsOutsideTheReportedFramesRejectThePair() {
        val title = text("title") { text = "Old" }
        val case = example(title, change(title, "text.color", "red"))
        val result = result(case) { scene ->
            val (image, geometry) = draw(scene)
            val node = geometry.nodes.single()
            val truncated = node.copy(frame = node.frame.copy(end = node.frame.end - 1))
            image to geometry.copy(nodes = listOf(truncated))
        }
        assertNull(result.sample)
        assertEquals("unverified", result.reason)
    }

    @Test
    fun cardsAndShiftedNeighboursAreSeparateFindingsWithoutChildDuplicates() {
        fun item(id: String) = card(id) { child { text("$id-title") } }
        val list = column("root") { child { item("a") }; child { item("b") } }
        val insert = example(list, SceneEdit("root", AddElement(item("new")), 0))
        val remove = example(insert.after.root!!, SceneEdit("new", RemoveElement))
        for ((case, event) in listOf(insert to Event.Added, remove to Event.Removed)) {
            val findings = result(case).sample!!.elements
            assertEquals(3, findings.size)
            assertEquals(1, findings.count { it.event == event })
            assertEquals(2, findings.count { it.event == Event.Modified && it.changes == listOf(Change.Layout) })
            assertTrue(findings.all { it.type == ElementType.Widget })
        }
    }

    @Test
    fun movementOfParentAndContentOfChildKeepDistinctOwnership() {
        val title = text("title") { text = "Old" }
        val root = card("root") { child { title } }
        val case = example(root, change(root, "offsetX", "right"), change(title, "text.text", "long"))
        val findings = result(case).sample!!.elements
        assertEquals(2, findings.size)
        assertEquals(listOf(Change.Layout), findings.single { it.type == ElementType.Widget }.changes)
        assertEquals(listOf(Change.Content), findings.single { it.type == ElementType.Text }.changes)
    }

    @Test
    fun insertingAndRemovingASiblingChangesIconSizeAndPosition() {
        val list = column("list") { child { icon("star") } }
        val added = SceneEdit("list", AddElement(card("new")), 0)
        val insert = example(list, added)
        val remove = example(insert.after.root!!, SceneEdit("new", RemoveElement))
        val large = Frame(0, 0, 100, 100)
        val small = Frame(0, 20, 80, 100)
        for ((case, before, after) in listOf(Triple(insert, large, small), Triple(remove, small, large))) {
            val elements = result(case).sample!!.elements
            assertEquals(2, elements.size)
            assertEquals(
                Finding.modified(ElementType.Icon, before, after, Change.Size, Change.Layout),
                elements.single { it.type == ElementType.Icon },
            )
        }
    }

    @Test
    fun imagePaddingChangesTheInnerSizeAndOnlyAnAlteredCropGetsContent() {
        fun padded(scale: ContentScale, height: Int): Finding {
            val cover = image("cover") {
                contentScale = scale
                style = UiStyle(background = Color.Red)
            }
            val case = example(cover, change(cover, "padding", "small"))
            return result(case) { scene ->
                val node = scene.root!!
                val inset = if (node.style.padding == null) 0 else 8
                val frame = Frame(0, 0, 100, height)
                val size = NodeGeometry(node.id, frame, 0f, 0f, 100, height, 100 - 2 * inset, height - 2 * inset)
                val bitmap = BufferedImage(100, height, BufferedImage.TYPE_INT_ARGB)
                if (node.style.alpha != 0f) {
                    val g = bitmap.createGraphics()
                    g.color = java.awt.Color.RED
                    g.fillRect(0, 0, 100, height)
                    g.color = java.awt.Color.BLUE
                    g.fillRect(inset, inset, size.contentWidth, size.contentHeight)
                    g.dispose()
                }
                bitmap to CaptureGeometry(100, height, 1f, listOf(size))
            }.sample!!.elements.single()
        }
        val cropped = padded(ContentScale.Crop, 60)
        assertEquals(Frame(0, 0, 100, 60), cropped.beforeBox)
        assertEquals(cropped.beforeBox, cropped.afterBox)
        assertEquals(listOf(Change.Size, Change.Content, Change.Layout), cropped.changes)
        assertEquals(listOf(Change.Size, Change.Layout), padded(ContentScale.Crop, 100).changes)
        assertEquals(listOf(Change.Size, Change.Layout), padded(ContentScale.Fit, 60).changes)
    }

    @Test
    fun stationaryContainerAlignmentMovesOnlyItsCard() {
        val root = box("root") { child { card("item") { child { text("title") } } } }
        val centered = example(root, change(root, "box.alignment", "center"))
        assertEquals(
            Finding.modified(ElementType.Widget, Frame(0, 0, 40, 16), Frame(30, 42, 70, 58), Change.Layout),
            result(centered).sample!!.elements.single(),
        )
    }

    private fun draw(scene: UiScene): Pair<BufferedImage, CaptureGeometry> {
        val image = BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB)
        val graphics = image.createGraphics()
        graphics.color = java.awt.Color.WHITE
        graphics.fillRect(0, 0, 100, 100)
        val nodes = mutableListOf<NodeGeometry>()
        fun visit(node: UiElement, parentX: Int, parentY: Int, shown: Boolean) {
            val x = parentX + if (node.style.offsetX == 8.dp) 8 else 0
            val y = parentY
            val width = when (node) {
                is UiText -> if (node.text.length > 3) 16 else 8
                is UiCard -> 40
                is UiIcon -> 100 - y
                else -> 100
            }
            val height = when (node) {
                is UiText -> node.fontSize.value.toInt() / 2
                is UiCard -> 16
                is UiIcon -> width
                else -> 100
            }
            nodes += NodeGeometry(node.id, Frame(x, y, x + width, y + height), x.toFloat(), y.toFloat(), width, height)
            val visible = shown && node.style.alpha != 0f
            if (visible && (node is UiText || node is UiIcon || node is UiCard)) {
                graphics.color = when {
                    node is UiCard -> java.awt.Color.LIGHT_GRAY
                    node is UiText && node.color != Color.Unspecified -> java.awt.Color.RED
                    else -> java.awt.Color.BLACK
                }
                graphics.fillRect(x, y, width, height)
            }
            if (node is UiContainer) node.children.forEachIndexed { index, child ->
                when {
                    node is UiCard -> visit(child, x + 2, y + 2, visible)
                    node is UiBox && node.alignment == Alignment.Center -> visit(child, x + 30, y + 42, visible)
                    else -> visit(child, x, y + index * 20, visible)
                }
            }
        }
        scene.root?.let { visit(it, 0, 0, true) }
        graphics.dispose()
        return image to CaptureGeometry(100, 100, 1f, nodes)
    }
}
