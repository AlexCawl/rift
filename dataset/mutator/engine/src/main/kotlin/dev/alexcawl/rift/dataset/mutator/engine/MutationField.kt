package dev.alexcawl.rift.dataset.mutator.engine

import dev.alexcawl.rift.dataset.domain.components.UiElement
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

class MutationField<E : UiElement, V>(
    val key: String,
    val type: Class<E>,
    private val read: (E) -> V,
    private val mutator: Mutator<V>,
    private val write: E.(V) -> Unit,
) {
    fun choices(node: UiElement): List<PropertyEdit> {
        if (!type.isInstance(node)) return emptyList()
        val element = type.cast(node)!!
        val before = read(element)
        val values = mutator.alternatives(before)
        require(values.keys.none { it.isBlank() }) { "Empty value key for '$key'" }
        require(values.values.distinct().size == values.size) { "Duplicate values for '$key'" }
        return values.toSortedMap().mapNotNull { (name, value) ->
            if (value == before) return@mapNotNull null
            PropertyEdit(node.id, key, name, mutator.change, before, value) {
                require(type.isInstance(this)) { "Target '$id' must be ${type.simpleName}" }
                write(type.cast(this)!!, value)
            }
        }
    }
}
