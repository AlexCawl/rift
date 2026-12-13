package dev.alexcawl.rift.dataset.core

import kotlinx.serialization.Serializable

@Serializable(with = FrameSerializer::class)
data class Frame(val start: Int, val top: Int, val end: Int, val bottom: Int)
