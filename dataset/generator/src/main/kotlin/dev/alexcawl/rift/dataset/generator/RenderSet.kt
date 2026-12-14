package dev.alexcawl.rift.dataset.generator

import dev.alexcawl.rift.dataset.domain.UiScene
import dev.alexcawl.rift.dataset.domain.components.UiContainer
import dev.alexcawl.rift.dataset.mutator.engine.copyScene
import kotlinx.serialization.Serializable

@Serializable
data class VisibilityProbe(val stateKey: String, val nodeId: String)

internal fun beforeKey(case: MutationCase) = keyOf(case.ref.sceneKey, "before")
internal fun afterKey(case: MutationCase) = keyOf(case.ref.key, "after")
internal fun counterKey(case: MutationCase, effect: String) = if (case.revertsToBaseline(effect)) beforeKey(case) else keyOf(case.ref.key, "counter", effect)
internal fun hiddenKey(state: String, id: String) = keyOf(state, "hidden", id)

fun baseRenders(cases: List<MutationCase>): List<RenderRequest> {
    val requests = linkedMapOf<String, RenderRequest>()
    for (case in cases) {
        requests.putIfAbsent(beforeKey(case), RenderRequest(beforeKey(case), case.before))
        requests[afterKey(case)] = RenderRequest(afterKey(case), case.after)
        for (effect in case.effects.keys) {
            val key = counterKey(case, effect)
            if (key !in requests) requests[key] = RenderRequest(key, case.counterfactual(effect))
        }
    }
    return requests.values.toList()
}

fun probeRenders(cases: List<MutationCase>, probes: List<VisibilityProbe>): List<RenderRequest> {
    val states = baseRenders(cases).associateBy { it.key }
    return probes.map { probe ->
        val source = states.getValue(probe.stateKey).scene
        val hidden = copyScene(source)
        hidden.requireElement(probe.nodeId).apply { style = style.copy(alpha = 0f) }
        RenderRequest(hiddenKey(probe.stateKey, probe.nodeId), hidden)
    }
}

internal fun parents(scene: UiScene): Map<String, String> = scene.nodes().filterIsInstance<UiContainer>().flatMap { parent -> parent.children.map { it.id to parent.id } }.toMap()
internal fun ancestors(id: String, parents: Map<String, String>): Sequence<String> = generateSequence(parents[id]) { parents[it] }
