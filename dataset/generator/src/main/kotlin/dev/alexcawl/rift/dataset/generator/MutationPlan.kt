package dev.alexcawl.rift.dataset.generator

import dev.alexcawl.rift.dataset.domain.DefaultSceneMutator
import dev.alexcawl.rift.dataset.domain.ElementMutation
import dev.alexcawl.rift.dataset.domain.UiScene
import dev.alexcawl.rift.dataset.domain.components.UiColumn
import dev.alexcawl.rift.dataset.domain.components.UiContainer
import dev.alexcawl.rift.dataset.domain.walk
import dev.alexcawl.rift.dataset.mutator.annotations.Mutation
import dev.alexcawl.rift.dataset.mutator.annotations.MutationScope
import dev.alexcawl.rift.dataset.mutator.annotations.MutationTarget
import kotlin.random.Random

class MutationPlan(
    scenes: Map<String, UiScene>,
    private val seed: Long = 0,
    structure: Boolean = false,
) {
    init {
        require(scenes.isNotEmpty()) { "Scene catalogue must not be empty" }
        require(scenes.keys.all { it.matches(Regex("[a-zA-Z0-9._-]+")) && it !in setOf(".", "..") }) { "Invalid scene key" }
    }

    private val mutator = DefaultSceneMutator()
    private val originals = scenes.toSortedMap()
    private val targets = originals.mapValues { (key, scene) -> scene.targets(sceneSeed(key), structure) }

    private fun sceneSeed(key: String) = key.fold(seed) { acc, c -> 31L * acc + c.code }

    fun cases(): Sequence<MutationCase> = targets.asSequence().flatMap { (key, targets) ->
        (0..targets.size).asSequence().map { case(key, it) }
    }

    fun case(sceneKey: String, ordinal: Int): MutationCase {
        val original = requireNotNull(originals[sceneKey]) { "Unknown scene: $sceneKey" }
        if (ordinal == 0) {
            return MutationCase(sceneKey, ordinal, original, original, control = true)
        }
        val target = requireNotNull(targets.getValue(sceneKey).getOrNull(ordinal - 1)) {
            "Unknown case: $sceneKey/$ordinal"
        }
        val collector = DatasetMutationCollector(target.mutation)
        val after = context(MutationScope(collector)) {
            mutator.mutate(original, listOf(target), sceneSeed(sceneKey), strength = 3).single()
        }
        val probes = if (target.mutation == Mutation.Modify) {
            mutationProbes(original, after, target.targetId)
        } else emptyList()
        return MutationCase(sceneKey, ordinal, original, after, probes, collector.mutations)
    }

    internal fun batches(budget: Int, profiles: Int) = sequence {
        var batch = mutableListOf<MutationCase>()
        var size = 0
        for (case in cases()) {
            val weight = profiles * case.maxRenderStates
            require(weight <= budget) { "One case exceeds render batch budget: ${case.id}, needs $weight" }
            if (size + weight > budget) {
                yield(batch)
                batch = mutableListOf()
                size = 0
            }
            batch += case
            size += weight
        }
        if (batch.isNotEmpty()) yield(batch)
    }
}

class MutationCase internal constructor(
    val sceneKey: String,
    val ordinal: Int,
    val before: UiScene,
    val after: UiScene,
    internal val probes: List<UiScene> = emptyList(),
    val mutations: List<ElementMutation> = emptyList(),
    val control: Boolean = false,
) {
    val id = "$sceneKey/${ordinal.toString().padStart(6, '0')}"
    internal val maxRenderStates: Int
        get() = if (control) 2 else 2 + before.nodeCount() + after.nodeCount() + probes.size
}

private fun UiScene.nodeCount() = root?.walk().orEmpty().count()

private fun UiScene.targets(seed: Long, structure: Boolean): List<MutationTarget> = buildList {
    val nodes = root?.walk().orEmpty().toList()
    nodes.sortedBy { it.id }.mapTo(this) { MutationTarget(it.id, Mutation.Modify) }
    if (!structure) return@buildList
    val parents = nodes.filterIsInstance<UiContainer>().filter { it.children.isNotEmpty() }
    val parent = parents.firstOrNull { it is UiColumn } ?: parents.firstOrNull() ?: return@buildList
    add(MutationTarget(parent.id, Mutation.Add))
    add(MutationTarget(parent.children.random(Random(seed)).id, Mutation.Remove))
}
