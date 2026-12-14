package dev.alexcawl.rift.dataset.mutator.annotations

import dev.alexcawl.rift.dataset.core.Change

interface Mutator<T> {
    val change: Change
    fun alternatives(value: T): Map<String, T>
}

fun <T> choices(change: Change, vararg values: Pair<String, T>): Mutator<T> = object : Mutator<T> {
    override val change = change
    private val alternatives = mapOf(*values)
    override fun alternatives(value: T) = alternatives
}
