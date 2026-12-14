package dev.alexcawl.rift.dataset.generator

import kotlinx.serialization.Serializable

@Serializable
data class DatasetManifest(val summary: PlanSummary, val batches: List<List<CaseRef>>)
