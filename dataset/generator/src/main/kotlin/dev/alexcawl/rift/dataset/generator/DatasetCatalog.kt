package dev.alexcawl.rift.dataset.generator

import dev.alexcawl.rift.dataset.generator.scenes.cardScene

object DatasetCatalog {
    val scenes = mapOf("card" to ::cardScene)
}
