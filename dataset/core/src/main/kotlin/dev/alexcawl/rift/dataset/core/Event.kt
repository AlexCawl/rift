package dev.alexcawl.rift.dataset.core

import kotlinx.serialization.Serializable

@Serializable
enum class Event { Added, Removed, Modified }
