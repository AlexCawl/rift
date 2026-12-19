package dev.alexcawl.rift.dataset.domain

import dev.alexcawl.rift.dataset.mutator.annotations.Mutation

data class ElementMutation(val id: String, val operation: Mutation, val changes: List<PropertyChange>)

data class PropertyChange(val key: String, val before: Any?, val after: Any?)
