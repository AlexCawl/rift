package dev.alexcawl.rift.dataset.domain

import dev.alexcawl.rift.dataset.domain.mutators.BooleanMutator
import dev.alexcawl.rift.dataset.mutator.annotations.Mutatable
import dev.alexcawl.rift.dataset.mutator.annotations.MutateWith
import dev.alexcawl.rift.dataset.mutator.annotations.MutationScope
import kotlin.test.*

@Mutatable
data class Flags(
    @MutateWith(BooleanMutator::class) val first: Boolean = false,
    @MutateWith(BooleanMutator::class) val second: Boolean = false,
    @MutateWith(BooleanMutator::class) val third: Boolean = false,
) {
    fun count() = listOf(first, second, third).count { it }
}

@Mutatable
data class Groups(
    val a: Flags = Flags(),
    val b: Flags = Flags(),
    val c: Flags = Flags(),
)

class StrengthTest : MutationScope by MutationScope.Empty {
    @Test
    fun nestedFieldsReceiveTheirAllocatedStrength() {
        assertEquals(3, FlagsMutator.capacity)
        assertEquals(9, GroupsMutator.capacity)
        assertEquals(1, Flags(seed = 42, strength = 1).count())
        assertEquals(3, Flags().mutate(seed = 42, strength = 3).count())
        val allocations = (0L..200L).map { seed ->
            val groups = Groups(seed, strength = 3)
            listOf(groups.a.count(), groups.b.count(), groups.c.count()).sortedDescending()
        }
        assertEquals(setOf(listOf(3, 0, 0), listOf(2, 1, 0), listOf(1, 1, 1)), allocations.toSet())
    }
}
