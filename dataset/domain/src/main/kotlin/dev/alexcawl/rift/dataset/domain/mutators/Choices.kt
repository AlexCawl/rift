package dev.alexcawl.rift.dataset.domain.mutators

import dev.alexcawl.rift.dataset.mutator.annotations.MutationScope
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import kotlin.random.Random

internal fun <T> choices(vararg values: T): Mutator<T> = object : Mutator<T> {
    context(scope: MutationScope)
    override fun transform(original: T, seed: Long, strength: Int): T {
        require(strength >= 0) { "Mutation strength must not be negative" }
        if (strength == 0) return original
        return values.filterNot { it == original }.random(Random(seed))
    }
}
