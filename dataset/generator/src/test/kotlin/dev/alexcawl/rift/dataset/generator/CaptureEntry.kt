package dev.alexcawl.rift.dataset.generator

import kotlinx.serialization.Serializable

@Serializable
internal data class CaptureEntry(val key: String, val density: Int, val slot: String)
