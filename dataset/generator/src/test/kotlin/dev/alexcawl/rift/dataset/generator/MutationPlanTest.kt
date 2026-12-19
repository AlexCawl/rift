package dev.alexcawl.rift.dataset.generator

import androidx.compose.ui.unit.dp
import dev.alexcawl.rift.dataset.domain.*
import dev.alexcawl.rift.dataset.domain.components.UiCard
import dev.alexcawl.rift.dataset.domain.components.UiColumn
import dev.alexcawl.rift.dataset.domain.components.UiText
import dev.alexcawl.rift.dataset.domain.components.UiTextMutator
import dev.alexcawl.rift.dataset.domain.components.mutate
import dev.alexcawl.rift.dataset.mutator.annotations.Mutation
import dev.alexcawl.rift.dataset.mutator.annotations.MutationScope
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import kotlin.test.*

class MutationPlanTest {
    private fun baseline() = UiScene(
        UiColumn("root", children = listOf(
            UiCard("a", children = listOf(UiText("name", text = "Original"))),
            UiCard("b", children = listOf(UiText("other"))),
        )),
    )

    @Test
    fun seededFactoryAndRegularConstructorWorkTogetherOutsideTheDomain() = context(MutationScope.Empty) {
        val title: UiText = UiText(seed = 42L, strength = 1)
        val copy: UiText = title.mutate(seed = 123L, strength = 2)
        val mutator: Mutator<UiText> = UiTextMutator
        assertEquals(copy, mutator.mutate(title, 123L, strength = 2))
        assertEquals(title.mutate(123L, 1), mutator.mutate(title, 123L, strength = 1))
        assertEquals(title.id, copy.id)
        assertNotEquals(title, copy)
        assertTrue(title.text.isNotBlank())
        assertEquals("manual", UiText(id = "manual").id)
    }

    @Test
    fun seedSurvivesSceneReorderingAndStructuralOptions() {
        val original = baseline()
        val catalogue = mutableMapOf("list" to original)
        val plan = MutationPlan(catalogue, 42)
        val expanded = MutationPlan(mapOf("extra" to baseline(), "list" to baseline()), 42, structure = true)
        catalogue.clear()
        val cases = plan.cases().toList()
        assertTrue(cases.first().control)
        assertTrue(cases.first().mutations.isEmpty())
        assertSame(original, cases.first().before)
        assertSame(original, cases.first().after)
        assertEquals(6, cases.size)
        val ids = listOf("a", "b", "name", "other", "root")
        for ((target, case) in ids.zip(cases.drop(1))) {
            val entry = case.mutations.single()
            assertEquals(target, entry.id)
            assertEquals(Mutation.Modify, entry.operation)
            assertEquals(3, entry.changes.size)
            assertEquals(3, case.probes.distinct().size)
            assertNotEquals(case.before.requireElement(target), case.after.requireElement(target))
        }
        val reordered = expanded.cases().filter { it.sceneKey == "list" }.take(cases.size)
        assertEquals(cases.map { it.after }, reordered.map { it.after }.toList())
    }

    @Test
    fun structuralSamplingAddsOneFreshNodeAndRemovesOneSubtree() {
        val plan = MutationPlan(mapOf("list" to baseline()), 42, structure = true)
        val cases = plan.cases().toList()
        assertEquals(8, cases.size)
        val (insert, removal) = cases.takeLast(2)
        val insertedNodes = insert.after.root!!.walk().toList()
        assertEquals(6, insertedNodes.size)
        assertEquals(3, removal.after.root!!.walk().count())
        val ids = insert.before.root!!.walk().map { it.id }.toSet()
        val inserted = insertedNodes.single { it.id !in ids }
        val addition = insert.mutations.single()
        assertEquals(Mutation.Add, addition.operation)
        assertEquals(inserted.id, addition.id)
        assertEquals(3, addition.changes.size)
        val deleted = removal.mutations.single()
        assertEquals(Mutation.Remove, deleted.operation)
        assertTrue(deleted.changes.isEmpty())
        assertTrue(removal.after.root!!.walk().none { it.id == deleted.id })
        assertTrue(insert.probes.isEmpty() && removal.probes.isEmpty())
        val style = inserted.style
        val restyled = insert.after.withStyle(inserted.id, style.copy(alpha = 0.25f))
        assertEquals(0.25f, restyled.requireElement(inserted.id).style.alpha)
        assertEquals(style, inserted.style)
        val replay = plan.case("list", insert.ordinal)
        assertEquals(style, replay.after.requireElement(inserted.id).style)
        assertEquals(baseline(), replay.before)
    }

    @Test
    fun eachProbeRestoresOneLeafAndPreservesOtherChanges() {
        val text = UiText("title", text = "Original")
        val original = UiScene(UiColumn("root", children = listOf(text, UiCard("sibling"))))
        val modified = text.copy(text = "Updated", style = text.style.copy(alpha = 0.5f, offsetX = 8.dp))
        val after = original.replace("title", modified)
        val probes = mutationProbes(original, after, "title")
        assertEquals(listOf(
            modified.copy(text = text.text),
            modified.copy(style = modified.style.copy(offsetX = text.style.offsetX)),
            modified.copy(style = modified.style.copy(alpha = text.style.alpha)),
        ), probes.map { it.requireElement("title") })
        for (probe in probes) assertSame(original.requireElement("sibling"), probe.requireElement("sibling"))
    }

    @Test
    fun emptySceneHasOnlyAControlAndInvalidKeysFailBeforeExport() {
        val plan = MutationPlan(mapOf("empty" to UiScene()), structure = true)
        assertTrue(plan.cases().single().control)
        assertFailsWith<IllegalArgumentException> { plan.case("empty", 1) }
        assertFailsWith<IllegalArgumentException> { MutationPlan(mapOf(".." to baseline())) }
    }
}
