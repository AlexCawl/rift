package dev.alexcawl.rift.dataset.generator

import dev.alexcawl.rift.dataset.domain.UiScene
import dev.alexcawl.rift.dataset.domain.components.*
import dev.alexcawl.rift.dataset.domain.replace
import dev.alexcawl.rift.dataset.mutator.engine.CompositeMutator
import dev.alexcawl.rift.dataset.mutator.engine.MutationAccessor

internal fun mutationProbes(before: UiScene, after: UiScene, id: String): List<UiScene> {
    val current = after.requireElement(id)
    val variants = when (val original = before.requireElement(id)) {
        is UiBox -> UiBoxMutator.restoreEach(original, current as UiBox)
        is UiButton -> UiButtonMutator.restoreEach(original, current as UiButton)
        is UiCard -> UiCardMutator.restoreEach(original, current as UiCard)
        is UiCheckbox -> UiCheckboxMutator.restoreEach(original, current as UiCheckbox)
        is UiColumn -> UiColumnMutator.restoreEach(original, current as UiColumn)
        is UiIcon -> UiIconMutator.restoreEach(original, current as UiIcon)
        is UiImage -> UiImageMutator.restoreEach(original, current as UiImage)
        is UiRow -> UiRowMutator.restoreEach(original, current as UiRow)
        is UiSwitch -> UiSwitchMutator.restoreEach(original, current as UiSwitch)
        is UiText -> UiTextMutator.restoreEach(original, current as UiText)
    }
    if (variants.size < 2) return emptyList()
    return variants.map { after.replace(id, it) }
}

private fun <Owner> CompositeMutator<Owner>.restoreEach(before: Owner, after: Owner): List<Owner> =
    accessors.flatMap { it.restoreEach(before, after) }

private fun <Owner, Value> MutationAccessor<Owner, Value>.restoreEach(before: Owner, after: Owner): List<Owner> {
    val old = read(before)
    val current = read(after)
    if (old == current) return emptyList()
    val child = mutator
    if (child is CompositeMutator<Value>) {
        return child.restoreEach(old, current).map { write(after, it) }
    }
    return listOf(write(after, old))
}
