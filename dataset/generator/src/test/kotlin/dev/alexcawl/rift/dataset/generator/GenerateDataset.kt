package dev.alexcawl.rift.dataset.generator

import java.io.File

fun main() {
    val plan = DatasetCatalog.plan
    val work = File("app/build/dataset")
    val output = File(datasetOption("output", "dataset-output")).absoluteFile
    val pipeline = DatasetPipeline(plan, work, output, datasetOption("batchStates", "512").toInt())
    when (val action = datasetOption("action", "plan")) {
        "plan" -> pipeline.prepare()
        "base" -> pipeline.begin(datasetOption("batch", "0").toInt())
        "probes" -> pipeline.prepareProbes()
        "export" -> pipeline.exportBatch()
        "finish" -> pipeline.finish()
        else -> error("Unknown dataset action: $action")
    }
}
