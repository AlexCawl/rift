package dev.alexcawl.rift.dataset.generator

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.alexcawl.rift.dataset.core.*
import dev.alexcawl.rift.dataset.domain.*
import dev.alexcawl.rift.dataset.domain.components.*
import kotlin.test.*

class AnnotationTest {
    private inline fun <reified T : UiElement> change(node: T, crossinline update: (T) -> T): (UiScene) -> UiScene =
        { scene -> scene.replace(node.id, update(scene.requireElement(node.id) as T)) }

    private fun example(node: UiElement, vararg edits: (UiScene) -> UiScene): MutationCase {
        val before = UiScene(node)
        fun applyExcept(skip: Int) = edits.foldIndexed(before) { index, scene, edit ->
            if (index == skip) scene else edit(scene)
        }
        val probes = if (edits.size < 2) emptyList() else edits.indices.map { index -> applyExcept(index) }
        return MutationCase("test", 1, before, applyExcept(-1), probes)
    }

    private fun result(case: MutationCase, render: (UiScene) -> CapturedRender = ::draw) =
        annotate(case, render(case.before), render(case.after), render)

    @Test
    fun longerTextWithoutMutationMetadataChangesOnlyContent() {
        val title = UiText("title", text = "Old")
        val case = example(title, change(title) { it.copy(text = "New headline") })
        assertTrue(case.probes.isEmpty())
        assertEquals(listOf(Change.Content), result(case).sample!!.elements.single().changes)
    }

    @Test
    fun zeroAlphaRemovesVisibleTextWithoutRemovingTheNode() {
        val title = UiText("title", text = "Old")
        val case = example(title, change(title) { it.copy(style = it.style.copy(alpha = 0f)) })
        assertEquals(
            Finding.removed(ElementType.Text, Frame(0, 0, 8, 8)),
            result(case).sample!!.elements.single(),
        )
    }

    @Test
    fun invisibleClipDoesNotAddShapeToColorChange() {
        val title = UiText("root", text = "Old")
        val mixed = example(title,
            change(title) { it.copy(color = Color.Red) },
            change(title) { it.copy(style = it.style.copy(clip = RoundedCornerShape(16.dp))) },
        )
        assertEquals(listOf(Change.Color), result(mixed).sample!!.elements.single().changes)
    }

    @Test
    fun fontScaleIsVerifiedWithTheNewTextConstraints() {
        val text = UiText("title", text = "Old")
        val color = change(text) { it.copy(color = Color.Red) }
        val larger = change(text) { it.copy(fontSize = 18.sp) }
        val limits = listOf(
            change(text) { it.copy(style = it.style.copy(width = UiDimension.Fixed(96.dp))) },
            change(text) { it.copy(style = it.style.copy(height = UiDimension.Fill)) },
        )
        for (limit in limits) {
            val mixed = example(text, color, larger, limit)
            val counter = mixed.probes[1].root as UiText
            assertEquals(mixed.after.root!!.style, counter.style)
            assertEquals(text.fontSize, counter.fontSize)
            assertEquals(listOf(Change.Color, Change.Size), result(mixed).sample!!.elements.single().changes)
            val constrained = example(text, color, limit)
            assertEquals(listOf(Change.Color), result(constrained).sample!!.elements.single().changes)
        }
    }

    @Test
    fun visiblePixelsOutsideTheReportedFramesRejectThePair() {
        val title = UiText("title", text = "Old")
        val case = example(title, change(title) { it.copy(color = Color.Red) })
        val result = result(case) { scene ->
            val capture = draw(scene)
            val node = capture.nodes.values.single()
            val truncated = node.copy(frame = node.frame.copy(end = node.frame.end - 1))
            CapturedRender(capture.image, listOf(truncated))
        }
        assertNull(result.sample)
        assertEquals("unverified", result.reason)
    }

    @Test
    fun cardsAndShiftedNeighboursAreSeparateFindingsWithoutChildDuplicates() {
        fun item(id: String) = UiCard(id, children = listOf(UiText("$id-title")))
        val list = UiColumn("root", children = listOf(item("a"), item("b")))
        val insert = example(list, change(list) { it.copy(children = listOf(item("new")) + it.children) })
        val remove = example(insert.after.root!!, change(list) { it.copy(children = it.children.drop(1)) })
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
        val title = UiText("title", text = "Old")
        val root = UiCard("root", children = listOf(title))
        val case = example(root,
            change(root) { it.copy(style = it.style.copy(offsetX = 8.dp)) },
            change(title) { it.copy(text = "New headline") },
        )
        val findings = result(case).sample!!.elements
        assertEquals(2, findings.size)
        assertEquals(listOf(Change.Layout), findings.single { it.type == ElementType.Widget }.changes)
        assertEquals(listOf(Change.Content), findings.single { it.type == ElementType.Text }.changes)
    }

    @Test
    fun insertingAndRemovingASiblingChangesIconSizeAndPosition() {
        val list = UiColumn("list", children = listOf(UiIcon("star")))
        val insert = example(list, change(list) { it.copy(children = listOf(UiCard("new")) + it.children) })
        val remove = example(insert.after.root!!, change(list) { it.copy(children = it.children.drop(1)) })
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
        fun padded(scale: ContentScale, height: Int): Set<Change> {
            val frame = Frame(0, 0, 100, height)
            val before = RenderedNode("cover", ElementType.Image, null, frame, scale = scale)
            val after = before.copy(contentSize = IntSize(84, height - 16), padding = listOf(PaddingValues(8.dp)))
            return after.changesFrom(before)
        }
        val resized = setOf(Change.Size, Change.Layout)
        assertEquals(resized + Change.Content, padded(ContentScale.Crop, 60))
        assertEquals(resized, padded(ContentScale.Crop, 100))
        assertEquals(resized, padded(ContentScale.Fit, 60))
    }

    @Test
    fun stationaryContainerAlignmentMovesOnlyItsCard() {
        val root = UiBox("root", children = listOf(UiCard("item", children = listOf(UiText("title")))))
        val centered = example(root, change(root) { it.copy(alignment = Alignment.Center) })
        assertEquals(
            Finding.modified(ElementType.Widget, Frame(0, 0, 40, 16), Frame(30, 42, 70, 58), Change.Layout),
            result(centered).sample!!.elements.single(),
        )
    }

    private fun draw(scene: UiScene): CapturedRender {
        val pixels = IntArray(100 * 100)
        val nodes = mutableListOf<RenderedNode>()
        fun visit(node: UiElement, parentX: Int, parentY: Int, shown: Boolean, parent: String? = null) {
            val x = parentX + node.style.offsetX.value.toInt()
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
            val frame = Frame(x, y, x + width, y + height)
            nodes += when (node) {
                is UiText -> RenderedNode(node.id, ElementType.Text, parent, frame,
                    colors = listOf(node.color), shapes = listOfNotNull(node.style.clip),
                    text = node.text, fontSize = node.fontSize)
                is UiIcon -> RenderedNode(node.id, ElementType.Icon, parent, frame)
                else -> RenderedNode(node.id, ElementType.Widget, parent, frame, surface = node is UiCard)
            }.copy(alpha = node.style.alpha)
            val visible = shown && node.style.alpha != 0f
            val color = when (node) {
                is UiCard -> 1
                is UiIcon -> 2
                is UiText -> if (node.color == Color.Unspecified) 2 else 3
                else -> 0
            }
            if (visible && color != 0) {
                for (row in y until y + height) pixels.fill(color, row * 100 + x, row * 100 + x + width)
            }
            if (node is UiContainer) node.children.forEachIndexed { index, child ->
                when {
                    node is UiCard -> visit(child, x + 2, y + 2, visible, node.id)
                    node is UiBox && node.alignment == Alignment.Center -> visit(child, x + 30, y + 42, visible, node.id)
                    else -> visit(child, x, y + index * 20, visible, node.id)
                }
            }
        }
        scene.root?.let { visit(it, 0, 0, true) }
        return CapturedRender(PixelImage(100, 100, pixels), nodes)
    }
}
