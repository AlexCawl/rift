package dev.alexcawl.rift.dataset.generator

import java.io.File
import kotlinx.serialization.json.Json

class DatasetRenderSource(private val work: File) {
    fun requests(plan: MutationPlan? = null): List<RenderRequest> {
        val active = Json.decodeFromString<ActiveBatch>(work.resolve("active.json").readText())
        val manifest = Json.decodeFromString<DatasetManifest>(work.resolve("plan.json").readText())
        val source = plan ?: with(manifest.summary) {
            MutationPlan(
                scenes = scenes.associate { it.key to DatasetCatalog.scenes.getValue(it.key)() },
                seed = seed,
                count = count,
                structure = structure,
            )
        }
        require(manifest.summary == source.summary) { "Incompatible dataset plan; prepare it again" }
        val cases = source.resolveCases(manifest.batches[active.index])
        if (active.phase == "base") return baseRenders(cases)
        val probes = work.resolve("probes-${active.index}.json")
        return probeRenders(cases, Json.decodeFromString(probes.readText()))
    }
}
