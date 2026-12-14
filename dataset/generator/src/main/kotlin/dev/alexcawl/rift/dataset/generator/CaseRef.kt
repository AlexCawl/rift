package dev.alexcawl.rift.dataset.generator

import kotlinx.serialization.Serializable

@Serializable
data class CaseRef(val sceneKey: String, val ordinal: Int, val key: String, val edits: List<String>)
