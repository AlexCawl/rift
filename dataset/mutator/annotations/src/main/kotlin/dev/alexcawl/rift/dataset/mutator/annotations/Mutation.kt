package dev.alexcawl.rift.dataset.mutator.annotations

sealed interface Mutation {
    data object Add : Mutation
    data object Remove : Mutation
    data object Modify : Mutation
}
