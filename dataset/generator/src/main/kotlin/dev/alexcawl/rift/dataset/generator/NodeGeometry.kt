package dev.alexcawl.rift.dataset.generator

import dev.alexcawl.rift.dataset.core.Frame
import kotlinx.serialization.Serializable

@Serializable
data class NodeGeometry(
    val id: String,
    val frame: Frame,
    val x: Float,
    val y: Float,
    val width: Int,
    val height: Int,
    val contentWidth: Int = width,
    val contentHeight: Int = height,
)
