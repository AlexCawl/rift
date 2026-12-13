package dev.alexcawl.rift.dataset.core

import kotlinx.serialization.Serializable

@Serializable
enum class Change { Color, Size, Shape, Content, Layout }
