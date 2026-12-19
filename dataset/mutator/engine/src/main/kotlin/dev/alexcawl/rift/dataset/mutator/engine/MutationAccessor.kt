package dev.alexcawl.rift.dataset.mutator.engine

import dev.alexcawl.rift.dataset.mutator.annotations.MutationScope
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

class MutationAccessor<Owner, Value>(
    val key: String,
    val mutator: Mutator<Value>,
    val read: (Owner) -> Value,
    val write: Owner.(Value) -> Owner,
) {
    context(scope: MutationScope)
    fun mutate(original: Owner, seed: Long, strength: Int): Owner {
        scope.collector.startField(key)
        val before = read(original)
        val after = mutator.mutate(before, seed, strength)
        val result = if (before == after) original else write(original, after)
        scope.collector.endField()
        return result
    }
}
