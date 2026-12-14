package dev.alexcawl.rift.dataset.generator

import kotlinx.serialization.Serializable

@Serializable
internal data class ActiveBatch(val index: Int, val phase: String)
