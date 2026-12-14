package dev.alexcawl.rift.dataset.generator

import dev.alexcawl.rift.dataset.domain.*
import dev.alexcawl.rift.dataset.domain.components.UiText
import dev.alexcawl.rift.dataset.domain.components.card
import dev.alexcawl.rift.dataset.domain.components.child
import dev.alexcawl.rift.dataset.domain.components.column
import dev.alexcawl.rift.dataset.domain.components.text
import dev.alexcawl.rift.dataset.mutator.engine.mutationFields
import kotlin.test.*

class GenerationTest {
    private fun baseline() = scene {
        column("root") {
            child { card("a") { child { text("name") { text = "Original" } } } }
            child { card("b") { child { text("other") } } }
        }
    }

    @Test
    fun sameSeedSurvivesSceneAndFieldReorderingAndBatchReplay() {
        val original = baseline()
        val plan = MutationPlan(mapOf("list" to original), 42, 3)
        val expanded = MutationPlan(mapOf("extra" to baseline(), "list" to baseline()), 42, 3, mutationFields().reversed())
        (original.requireElement("name") as UiText).text = "Changed outside"
        val cases = plan.cases().toList()
        assertEquals(6, cases.size)
        assertTrue(cases.first().control)
        assertEquals(cases.first().before, cases.first().after)
        for (case in cases.drop(1)) {
            assertEquals(3, case.edits.map { it.property }.distinct().size)
            assertEquals(1, case.edits.map { it.targetId }.distinct().size)
            assertEquals(baseline(), case.before)
        }
        val replay = expanded.resolveCases(cases.map { it.ref }.reversed())
        assertEquals(cases.map { it.after }.reversed(), replay.map { it.after })
        assertFailsWith<IllegalArgumentException> { plan.resolveCases(listOf(cases.last().ref.copy(key = "stale"))) }
    }

    @Test
    fun structuralSamplingAddsOnlyTwoVariantsAndCopiesEveryInsertedChild() {
        val plan = MutationPlan(mapOf("list" to baseline()), 42, structure = true)
        val cases = plan.cases().toList()
        assertEquals(8, cases.size)
        val (insert, removal) = cases.takeLast(2)
        assertEquals(7, insert.after.nodes().size)
        assertEquals(3, removal.after.nodes().size)
        val inserted = insert.after.nodes().filterIsInstance<UiText>().single { it.id !in setOf("name", "other") }
        val value = inserted.text
        inserted.text = "Changed after generation"
        val replay = plan.case("list", insert.ref.ordinal)
        assertEquals(value, (replay.after.requireElement(inserted.id) as UiText).text)
        assertEquals(baseline(), replay.before)
    }

    @Test
    fun fieldsApplyOnlyToEligibleNodes() {
        val fields = mutationFields().filter { it.key == "text.text" }
        val cases = MutationPlan(mapOf("list" to baseline()), fields = fields).cases().toList()
        assertEquals(listOf("name", "other"), cases.drop(1).map { it.edits.single().targetId })
    }

    @Test
    fun invalidCountAndUnsafeSceneNamesFailBeforeExport() {
        assertFailsWith<IllegalArgumentException> { MutationPlan(mapOf("list" to baseline()), count = 0) }
        assertFailsWith<IllegalArgumentException> { MutationPlan(mapOf("list" to baseline()), count = 99) }
        assertFailsWith<IllegalArgumentException> { MutationPlan(mapOf(".." to baseline())) }
    }
}
