package dev.alexcawl.rift.dataset.mutator.engine

import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.domain.components.*
import dev.alexcawl.rift.dataset.domain.scene
import kotlin.test.*

class MutationTest {
    private fun fixture() = scene {
        column("root") {
            child { card("item") { child { text("title") { text = "Original" } } } }
            child { checkbox("check") }
        }
    }

    @Test
    fun operationsTransformAnOptionalElementWithoutAScene() {
        val template = card("item") { child { text("title") } }
        val add: Mutation = AddElement(template)
        val inserted = add.mutate(null) as UiCard
        val edit: Mutation = modifyElement<UiCard> { (children.single() as UiText).text = "Changed" }
        val changed = edit.mutate(inserted) as UiCard
        assertEquals("Changed", (changed.children.single() as UiText).text)
        assertEquals("", (inserted.children.single() as UiText).text)
        assertNotSame(template.children.single(), inserted.children.single())
        assertNull(RemoveElement.mutate(changed))
        assertFailsWith<IllegalArgumentException> { add.mutate(template) }
        assertFailsWith<IllegalArgumentException> { edit.mutate(null) }
        assertFailsWith<IllegalArgumentException> { RemoveElement.mutate(null) }
    }

    @Test
    fun replayUsesReturnedValuesAndPreservesTheOriginal() {
        val original = fixture()
        val edits = listOf(
            SceneEdit("root", AddElement(text("new")), index = 1),
            SceneEdit("new", Mutation { (it as UiText).copy(text = "Updated") }),
            SceneEdit("item", RemoveElement),
            SceneEdit("root", AddElement(icon("last"))),
        )
        val result = original.replay(edits)
        assertEquals(listOf("new", "check", "last"), (result.root as UiColumn).children.map { it.id })
        assertEquals("Updated", (result.requireElement("new") as UiText).text)
        assertEquals(result, original.replay(edits))
        assertNotSame(original.requireElement("check"), result.requireElement("check"))
        assertNull(original.mutate("root", RemoveElement).root)
        assertEquals(fixture(), original)
    }

    @Test
    fun invalidEditsAndFailedCallbacksLeaveTheOriginalUntouched() {
        val original = fixture()
        for (edit in listOf(
            SceneEdit("missing", RemoveElement),
            SceneEdit("title", AddElement(icon("new"))),
            SceneEdit("root", AddElement(icon("new")), index = -1),
            SceneEdit("root", AddElement(icon("new")), index = 3),
            SceneEdit("root", AddElement(icon("title"))),
            SceneEdit("item", modifyElement<UiText> { text = "Wrong type" }),
            SceneEdit("item", Mutation { text("different-id") }),
        )) {
            assertFailsWith<IllegalArgumentException> { original.replay(listOf(edit)) }
        }
        assertFailsWith<IllegalStateException> {
            original.mutate("title", modifyElement<UiText> {
                text = "Temporary"
                error("Callback failed")
            })
        }
        assertEquals(fixture(), original)
    }

    @Test
    fun handlersDistinguishPropertiesOfTheSameType() {
        val node = checkbox("check")
        val changes = mutationFields().flatMap { it.choices(node) }.associate { it.property to it.change }
        assertEquals(Change.Content, changes["checkbox.checked"])
        assertEquals(Change.Color, changes["checkbox.enabled"])
        assertEquals(Change.Layout, changes["offsetX"])
        assertEquals(Change.Size, changes["width"])
        assertEquals(Change.Shape, changes["clip"])
    }
}
