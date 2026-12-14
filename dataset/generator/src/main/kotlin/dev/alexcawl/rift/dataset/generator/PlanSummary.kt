package dev.alexcawl.rift.dataset.generator

import kotlinx.serialization.Serializable

@Serializable
data class SceneSummary(val key: String, val candidates: Int, val rejected: Long)

@Serializable
data class PlanSummary(
    val seed: Long,
    val count: Int,
    val structure: Boolean,
    val version: Int,
    val scenes: List<SceneSummary>,
) {
    val candidates: Long get() = scenes.sumOf { it.candidates.toLong() }
}
