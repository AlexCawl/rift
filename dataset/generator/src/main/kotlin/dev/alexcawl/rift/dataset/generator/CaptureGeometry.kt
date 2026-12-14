package dev.alexcawl.rift.dataset.generator

import kotlinx.serialization.Serializable

@Serializable
data class CaptureGeometry(
    val width: Int,
    val height: Int,
    val density: Float,
    val nodes: List<NodeGeometry>,
)
