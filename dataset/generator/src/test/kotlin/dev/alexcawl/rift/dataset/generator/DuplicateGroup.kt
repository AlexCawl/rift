package dev.alexcawl.rift.dataset.generator

import kotlinx.serialization.Serializable

@Serializable
internal data class DuplicateGroup(val hash: String, val annotation: String, val path: String, val key: String, val conflict: Boolean = false)
