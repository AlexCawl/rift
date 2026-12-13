package dev.alexcawl.rift.dataset.core

import kotlinx.serialization.Serializable

@Serializable
data class Sample(
    val schemaVersion: Int,
    val before: String,
    val after: String,
    val elements: List<Finding>,
) {
    init {
        require(schemaVersion == 2) { "Unsupported schema version: $schemaVersion" }
        require(before == "before.png" && after == "after.png") { "Invalid image references" }
    }
}
