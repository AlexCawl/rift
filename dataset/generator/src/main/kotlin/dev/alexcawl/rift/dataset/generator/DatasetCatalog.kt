package dev.alexcawl.rift.dataset.generator

import dev.alexcawl.rift.dataset.generator.scenes.cardScene

object DatasetCatalog {
    val scenes = mapOf("card" to ::cardScene)

    val plan by lazy {
        val selected = System.getProperty("dataset.scenes")?.split(',') ?: scenes.keys
        MutationPlan(
            scenes = selected.associateWith { scenes.getValue(it)() },
            seed = datasetOption("seed", "0").toLong(),
            count = datasetOption("count", "1").toInt(),
            structure = datasetOption("structure", "false").toBooleanStrict(),
        )
    }
}
