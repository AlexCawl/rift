package dev.alexcawl.rift.dataset.generator

import dev.alexcawl.rift.dataset.domain.*
import dev.alexcawl.rift.dataset.domain.components.UiElement

internal fun UiScene.nodes(): List<UiElement> = root?.walk()?.toList().orEmpty()
internal fun keyOf(vararg parts: String): String = parts.joinToString("") { "${it.length}:$it" }
