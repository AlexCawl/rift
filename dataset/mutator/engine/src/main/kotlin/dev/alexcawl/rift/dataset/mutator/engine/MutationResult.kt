package dev.alexcawl.rift.dataset.mutator.engine

data class MutationResult<T>(
    val value: T,
    val mutations: List<PropertyEdit>,
)
