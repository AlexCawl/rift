package dev.alexcawl.rift.dataset.mutator.engine

import dev.alexcawl.rift.dataset.mutator.annotations.MutationScope
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import kotlin.random.Random

abstract class CompositeMutator<Owner>(
    val accessors: List<MutationAccessor<Owner, *>>,
) : Mutator<Owner> {
    final override val capacity = accessors.sumOf { it.mutator.capacity }

    context(scope: MutationScope)
    final override fun mutate(original: Owner, seed: Long, strength: Int): Owner {
        scope.collector.startComposite()
        val result = transform(original, seed, strength)
        scope.collector.endComposite()
        return result
    }

    context(scope: MutationScope)
    final override fun transform(original: Owner, seed: Long, strength: Int): Owner {
        require(strength >= 0) { "Mutation strength must not be negative" }
        if (strength == 0 || capacity == 0) return original

        val random = Random(seed)
        val allocated = distributeStrength(strength, random)
        var result = original
        for ((index, accessor) in accessors.withIndex()) {
            val count = allocated[index]
            if (count > 0) result = accessor.mutate(result, random.nextLong(), count)
        }
        return result
    }

    private fun distributeStrength(strength: Int, random: Random): IntArray {
        val allocated = IntArray(accessors.size)
        repeat(minOf(strength, capacity)) { used ->
            var draw = random.nextInt(capacity - used)
            for ((index, accessor) in accessors.withIndex()) {
                val remaining = accessor.mutator.capacity - allocated[index]
                if (draw < remaining) {
                    allocated[index]++
                    break
                }
                draw -= remaining
            }
        }
        return allocated
    }
}
