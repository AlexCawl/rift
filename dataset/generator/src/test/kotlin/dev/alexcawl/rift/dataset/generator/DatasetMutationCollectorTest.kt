package dev.alexcawl.rift.dataset.generator

import dev.alexcawl.rift.dataset.domain.DefaultSceneMutator
import dev.alexcawl.rift.dataset.domain.PropertyChange
import dev.alexcawl.rift.dataset.domain.UiScene
import dev.alexcawl.rift.dataset.domain.components.UiBox
import dev.alexcawl.rift.dataset.domain.components.mutate
import dev.alexcawl.rift.dataset.mutator.annotations.Mutation
import dev.alexcawl.rift.dataset.mutator.annotations.MutationCollector
import dev.alexcawl.rift.dataset.mutator.annotations.MutationScope
import dev.alexcawl.rift.dataset.mutator.annotations.MutationTarget
import dev.alexcawl.rift.dataset.mutator.annotations.collectMutation
import kotlin.test.*

class DatasetMutationCollectorTest {
    @Test
    fun factoryAndNestedMutatorsShareOneScope() {
        val collector = DatasetMutationCollector(Mutation.Modify)
        context(MutationScope(collector)) {
            val box = collectMutation("UiBox-42") { UiBox(seed = 42, strength = 3) }
            val changed = collectMutation(box.id) { box.mutate(seed = 123, strength = 9) }
            val (factory, update) = collector.mutations
            assertEquals(box.id, factory.id)
            assertEquals(3, factory.changes.size)
            assertEquals(box.id, update.id)
            assertEquals(9, update.changes.size)
            assertEquals(8, update.changes.count { it.key.startsWith("UiStyle.") })
            assertContains(update.changes, PropertyChange("UiStyle.alpha", box.style.alpha, changed.style.alpha))
            assertContains(update.changes, PropertyChange("UiBox.alignment", box.alignment, changed.alignment))
            collectMutation(box.id) { box.mutate(seed = 123, strength = 0) }
            assertEquals(2, collector.mutations.size)
        }
    }

    @Test
    fun failurePropagatesWithoutPublishingAnIncompleteMutation() {
        val collector = DatasetMutationCollector(Mutation.Modify)
        val scene = UiScene(UiBox("root"))
        val mutator = DefaultSceneMutator()
        val targets = listOf(MutationTarget("root", Mutation.Modify))
        val failure = IllegalStateException("Recording failed")
        val failing = object : MutationCollector by collector {
            override fun endField() {
                collector.endField()
                throw failure
            }
        }
        context(MutationScope(collector)) { mutator.mutate(scene, targets, seed = 12, strength = 2) }
        val completed = collector.mutations
        val error = assertFailsWith<IllegalStateException> {
            context(MutationScope(failing)) { mutator.mutate(scene, targets, seed = 32, strength = 9) }
        }
        assertSame(failure, error)
        assertEquals(completed, collector.mutations)
    }

    @Test
    fun recordsRequireAnActiveElementAndRemainPrivateUntilEnd() {
        val collector = DatasetMutationCollector(Mutation.Modify)
        assertFailsWith<IllegalStateException> { collector.startComposite() }
        assertFailsWith<IllegalStateException> { collector.startValue(1f) }
        assertFailsWith<IllegalStateException> { collector.endMutation() }
        collector.startMutation("header")
        collector.startComposite()
        collector.startField("UiBox.style")
        collector.startComposite()
        collector.startField("UiStyle.padding")
        collector.startValue(null)
        assertFailsWith<IllegalStateException> { collector.endComposite() }
        collector.endValue("8.dp")
        collector.endField()
        collector.startField("UiStyle.alpha")
        collector.startValue(1f)
        collector.endValue(1f)
        collector.endField()
        collector.endComposite()
        collector.endField()
        assertFailsWith<IllegalStateException> { collector.endMutation() }
        assertFailsWith<IllegalStateException> { collector.endValue("changed") }
        collector.endComposite()
        assertFailsWith<IllegalStateException> { collector.startMutation("other") }
        assertTrue(collector.mutations.isEmpty())
        collector.endMutation()
        assertEquals("header", collector.mutations.single().id)
        assertEquals(listOf(PropertyChange("UiStyle.padding", null, "8.dp")), collector.mutations.single().changes)
    }
}
