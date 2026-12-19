package dev.alexcawl.rift.dataset.domain

import dev.alexcawl.rift.dataset.domain.components.*
import dev.alexcawl.rift.dataset.mutator.annotations.Mutation
import dev.alexcawl.rift.dataset.mutator.annotations.MutationCollector
import dev.alexcawl.rift.dataset.mutator.annotations.MutationScope
import dev.alexcawl.rift.dataset.mutator.annotations.MutationTarget
import dev.alexcawl.rift.dataset.mutator.annotations.collectMutation
import kotlin.test.*

class MutationTest : MutationScope by MutationScope.Empty {
    private class Events : MutationCollector {
        val events = mutableListOf<String>()

        override fun startMutation(id: String) { events += "startMutation $id" }
        override fun endMutation() { events += "endMutation" }
        override fun startComposite() { events += "startComposite" }
        override fun endComposite() { events += "endComposite" }
        override fun startField(key: String) { events += "startField $key" }
        override fun endField() { events += "endField" }
        override fun startValue(original: Any?) {
            assertFalse(original is UiElement || original is UiStyle)
            events += "startValue"
        }
        override fun endValue(result: Any?) {
            assertFalse(result is UiElement || result is UiStyle)
            events += "endValue"
        }
    }

    private val mutator: SceneMutator = DefaultSceneMutator()
    private val add = MutationTarget("root", Mutation.Add)
    private val remove = MutationTarget("item", Mutation.Remove)
    private val modify = MutationTarget("title", Mutation.Modify)

    private fun fixture() = UiScene(
        UiColumn("root", children = listOf(
            UiCard("item", children = listOf(UiText("title", text = "Original"))),
            UiCheckbox("check"),
        )),
    )

    @Test
    fun targetsProduceOrderedIndependentVariants() {
        val original = fixture()
        assertTrue(mutator.mutate(original, emptyList(), 42, strength = 2).isEmpty())
        val targets = listOf(remove, modify, add, modify)
        val scenes = mutator.mutate(original, targets, 42, strength = 2)
        val (removed, changed, added, repeated) = scenes
        assertEquals(scenes.reversed(), mutator.mutate(original, targets.reversed(), 42, strength = 2))
        assertEquals(listOf("root", "check"), removed.root!!.walk().map { it.id }.toList())
        assertNotEquals(original.requireElement("title"), changed.requireElement("title"))
        assertEquals(changed, repeated)
        assertNotSame(original.requireElement("item"), changed.requireElement("item"))
        assertSame(original.requireElement("item"), added.requireElement("item"))
        for (scene in scenes) {
            assertNotSame(original.root, scene.root)
            assertSame(original.requireElement("check"), scene.requireElement("check"))
        }
        assertEquals(fixture(), original)
    }

    @Test
    fun strengthAppliesToBothInsertionAndModification() {
        val original = fixture()
        val targets = listOf(add, modify)
        val (addedDefault, unchanged) = mutator.mutate(original, targets, seed = 42, strength = 0)
        val (addedChanged, modified) = mutator.mutate(original, targets, seed = 42, strength = 1)
        fun inserted(scene: UiScene) = (scene.root as UiColumn).children.single { it.id != "item" && it.id != "check" }
        val child = inserted(addedDefault)
        val changed = inserted(addedChanged)
        assertEquals(child.id, changed.id)
        assertNotEquals(child, changed)
        assertSame(original, unchanged)
        val before = original.requireElement("title") as UiText
        val after = modified.requireElement("title") as UiText
        assertEquals(1, differences(before, after))
    }

    @Test
    fun insertionVariesTypeAndPositionAndResolvesIdCollisions() {
        val original = fixture()
        val ids = original.root!!.walk().map { it.id }.toSet()
        val additions = (0L..100L).map { seed ->
            val scene = mutator.mutate(original, listOf(add), seed, strength = 2).single()
            val children = (scene.root as UiColumn).children
            assertEquals(listOf("item", "check"), children.map { it.id }.filter { it in ids })
            val new = children.single { it.id !in ids }
            children.indexOf(new) to new
        }
        assertEquals(setOf(0, 1, 2), additions.map { it.first }.toSet())
        assertTrue(additions.map { it.second::class }.distinct().size > 1)
        val occupied = additions.first().second.id
        val collision = UiScene(UiColumn("root", children = listOf(UiText(occupied))))
        val log = Events()
        val result = context(MutationScope(log)) {
            mutator.mutate(collision, listOf(add), 0, strength = 2).single()
        }
        val child = (result.root as UiColumn).children.single { it.id != occupied }
        assertEquals("startMutation ${child.id}", log.events.first())
        assertEquals("endMutation", log.events.last())
        assertEquals(1, log.events.count { it.startsWith("startMutation") })
        assertEquals(2, log.events.count { it.startsWith("startField") && !it.endsWith(".style") })
        assertEquals(result, mutator.mutate(collision, listOf(add), 0, strength = 2).single())
        assertEquals(3, result.root.walk().map { it.id }.toSet().size)
        assertEquals(collision.requireElement(occupied), result.requireElement(occupied))
    }

    @Test
    fun rootRemovalAndInvalidTargetsPreserveTheOriginal() {
        val original = fixture()
        val target = MutationTarget("root", Mutation.Remove)
        assertNull(mutator.mutate(original, listOf(target), 1, strength = 2).single().root)
        for (invalid in listOf(add.copy(targetId = "title"), remove.copy(targetId = "missing"))) {
            assertFailsWith<IllegalArgumentException> { mutator.mutate(original, listOf(modify, invalid), 1, strength = 2) }
        }
        assertEquals(fixture(), original)
    }

    @Test
    fun replacingANodeChecksIdsAndPreservesUnchangedBranches() {
        val scene = fixture()
        val title = scene.requireElement("title") as UiText
        assertSame(scene, scene.replace(title.id, title))
        assertFailsWith<IllegalArgumentException> { scene.replace("missing", null) }
        assertFailsWith<IllegalArgumentException> { scene.replace(title.id, title.copy(id = "new")) }
        assertFailsWith<IllegalArgumentException> { scene.replace(title.id, title.copy(maxLines = 0)) }
        assertFailsWith<IllegalArgumentException> {
            scene.replace("item", UiCard("item", children = listOf(UiText("check"))))
        }
        val removed = scene.replace(title.id, null)
        assertTrue((removed.requireElement("item") as UiCard).children.isEmpty())
        assertSame(scene.requireElement("check"), removed.requireElement("check"))
        assertEquals(fixture(), scene)
    }

    @Test
    fun eachTargetHasOneGroupIncludingNestedFields() {
        val original = fixture()
        val log = Events()
        val targets = listOf(modify, remove, add)
        val scenes = context(MutationScope(log)) {
            mutator.mutate(original, targets, seed = 42, strength = 13)
        }
        assertEquals(mutator.mutate(original, targets, seed = 42, strength = 13), scenes)
        val child = (scenes.last().root as UiColumn).children.single { it.id != "item" && it.id != "check" }
        assertEquals(
            listOf("startMutation title", "endMutation", "startMutation item", "endMutation",
                "startMutation ${child.id}", "endMutation"),
            log.events.filter { it.contains("Mutation") },
        )
        val title = log.events.takeWhile { it != "endMutation" }
        assertEquals(2, title.count { it == "startComposite" })
        assertEquals(2, title.count { it == "endComposite" })
        assertEquals(14, title.count { it.startsWith("startField") })
        assertEquals(14, title.count { it == "endField" })
        assertEquals(13, title.count { it == "startValue" })
        assertEquals(13, title.count { it == "endValue" })
        assertContains(title, "startField UiText.style")
        assertContains(title, "startField UiStyle.alpha")
    }

    @Test
    fun boxAndStyleBracketOnlyTheChangedAlphaValue() {
        val box = UiBox("header")
        val seed = (0L..100L).first { box.mutate(it, strength = 1).style.alpha != box.style.alpha }
        val log = Events()
        context(MutationScope(log)) {
            collectMutation(box.id) { box.mutate(seed, strength = 1) }
        }
        assertEquals(listOf(
            "startMutation header",
            "startComposite",
            "startField UiBox.style",
            "startComposite",
            "startField UiStyle.alpha", "startValue", "endValue", "endField",
            "endComposite",
            "endField",
            "endComposite",
            "endMutation",
        ), log.events)
    }

    @Test
    fun failedMutationPropagatesWithoutClosingTheInterruptedCalls() {
        val log = Events()
        context(MutationScope(log)) {
            assertFailsWith<IllegalArgumentException> {
                mutator.mutate(fixture(), listOf(remove, modify), seed = 42, strength = -1)
            }
        }
        assertEquals(listOf("startMutation item", "endMutation", "startMutation title", "startComposite"), log.events)
    }
}
