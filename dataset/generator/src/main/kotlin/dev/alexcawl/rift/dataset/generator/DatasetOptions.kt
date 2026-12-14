package dev.alexcawl.rift.dataset.generator

internal fun datasetOption(key: String, default: String): String = System.getProperty("dataset.$key") ?: default
