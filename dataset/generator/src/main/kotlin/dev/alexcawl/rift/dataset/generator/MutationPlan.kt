package dev.alexcawl.rift.dataset.generator

import dev.alexcawl.rift.dataset.domain.UiScene
import dev.alexcawl.rift.dataset.mutator.engine.*

class MutationPlan(
    scenes: Map<String, UiScene>,
    seed: Long = 0,
    count: Int = 1,
    fields: List<MutationField<*, *>> = mutationFields(),
    structure: Boolean = false,
) {
    init {
        require(scenes.isNotEmpty()) { "Scene catalogue must not be empty" }
        require(scenes.keys.all { it.matches(Regex("[a-zA-Z0-9._-]+")) && it !in setOf(".", "..") }) { "Invalid scene key" }
    }

    private val originals = scenes.toSortedMap().mapValues { copyScene(it.value) }
    private val variants = originals.mapValues { (key, scene) ->
        listOf(emptyList<SceneEdit>()) + scene.variants(key, seed, count, fields, structure)
    }
    private val name = "rift-seeded-$seed-$count" + if (structure) "-structure" else ""
    internal val summary = PlanSummary(seed, count, structure, 8, variants.map { (key, cases) -> SceneSummary(key, cases.size, 0) })

    fun cases(): Sequence<MutationCase> = variants.asSequence().flatMap { (key, cases) ->
        cases.indices.asSequence().map { case(key, it) }
    }

    fun case(sceneKey: String, ordinal: Int): MutationCase {
        val edits = requireNotNull(variants[sceneKey]?.getOrNull(ordinal)) { "Unknown case: $sceneKey/$ordinal" }
        val keys = edits.map {
            val mutation = it.mutation
            when {
                it is PropertyEdit -> it.key
                mutation is AddElement -> keyOf("insert", it.targetId, it.index.toString(), mutation.element.id)
                mutation === RemoveElement -> keyOf("remove", it.targetId)
                else -> error("Unsupported mutation: $it")
            }
        }
        val key = keyOf(name, summary.version.toString(), sceneKey, *keys.toTypedArray())
        return MutationCase(CaseRef(sceneKey, ordinal, key, keys), originals.getValue(sceneKey), edits)
    }

    internal fun resolveCases(references: List<CaseRef>) = references.map { ref ->
        case(ref.sceneKey, ref.ordinal).also { require(it.ref == ref) { "Dataset case changed: ${it.id}" } }
    }
}
