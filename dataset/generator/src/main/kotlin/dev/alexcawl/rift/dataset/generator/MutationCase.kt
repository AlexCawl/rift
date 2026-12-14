package dev.alexcawl.rift.dataset.generator

import dev.alexcawl.rift.dataset.domain.UiDimension
import dev.alexcawl.rift.dataset.domain.UiScene
import dev.alexcawl.rift.dataset.domain.components.UiText
import dev.alexcawl.rift.dataset.mutator.engine.PropertyEdit
import dev.alexcawl.rift.dataset.mutator.engine.SceneEdit
import dev.alexcawl.rift.dataset.mutator.engine.copyScene
import dev.alexcawl.rift.dataset.mutator.engine.replay

class MutationCase internal constructor(
    internal val ref: CaseRef,
    original: UiScene,
    private val mutations: List<SceneEdit>,
) {
    val id = "${ref.sceneKey}/${ref.ordinal.toString().padStart(6, '0')}"
    val before = copyScene(original)
    val after = original.replay(mutations)
    val control = mutations.isEmpty()
    val edits = mutations.filterIsInstance<PropertyEdit>()
    internal val effects = edits.filterNot {
        it.after is UiDimension && before.requireElement(it.targetId) is UiText
    }.groupBy { it.effectKey }

    internal fun counterfactual(effectKey: String) = before.replay(mutations - effects.getValue(effectKey).toSet())
    internal fun revertsToBaseline(effectKey: String) = effects.getValue(effectKey).size == mutations.size
}

internal val PropertyEdit.effectKey get() = keyOf(targetId, change.name)
