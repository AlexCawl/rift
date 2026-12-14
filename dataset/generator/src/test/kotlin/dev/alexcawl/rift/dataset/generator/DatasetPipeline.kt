package dev.alexcawl.rift.dataset.generator

import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.core.Sample
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlinx.serialization.json.Json

class DatasetPipeline(
    private val plan: MutationPlan,
    private val work: File,
    private val output: File,
    private val maxRenderStates: Int = 512,
    private val densities: List<Int> = listOf(1, 2),
) {
    private val json = Json { prettyPrint = true }
    private val manifestFile get() = File(work, "plan.json")
    private val activeFile get() = File(work, "active.json")
    private val rendered = work.resolve("rendered")
    private val staging get() = File(work, "staging")
    private fun manifest(): DatasetManifest = json.decodeFromString<DatasetManifest>(manifestFile.readText()).also {
        require(it.summary == plan.summary) { "Incompatible dataset plan; prepare it again" }
    }
    private fun active(): ActiveBatch = json.decodeFromString(activeFile.readText())
    private fun cases(index: Int): List<MutationCase> = plan.resolveCases(manifest().batches[index])
    private fun store(index: Int) = CaptureStore(File(work, "captures/$index").apply { mkdirs() })

    fun prepare() {
        require(maxRenderStates > 0) { "Render batch size must be positive" }
        val batches = mutableListOf<List<CaseRef>>()
        var batch = mutableListOf<CaseRef>()
        var size = 0
        for (case in plan.cases()) {
            val base = baseRenders(listOf(case)).size
            val stableLayout = case.edits.isNotEmpty() && case.edits.all { it.change == Change.Color || it.change == Change.Shape }
            val probes = when {
                case.control -> 0
                stableLayout -> case.edits.map { it.targetId }.distinct().size * 2
                else -> case.before.nodes().size + case.after.nodes().size
            }
            val weight = (base + probes) * densities.size
            require(weight <= maxRenderStates) { "One case exceeds render batch budget: ${case.id}, needs $weight" }
            if (size + weight > maxRenderStates && batch.isNotEmpty()) { batches += batch; batch = mutableListOf(); size = 0 }
            batch += case.ref
            size += weight
        }
        if (batch.isNotEmpty()) batches += batch
        work.mkdirs()
        work.listFiles()?.filter { it.name.startsWith("completed-") || it.name.startsWith("probes-") }?.forEach { it.delete() }
        for (name in listOf("captures", "geometry", "staging")) File(work, name).deleteRecursively()
        staging.mkdirs()
        File(work, "duplicates.json").writeText("[]")
        File(work, "results.json").writeText("{}")
        manifestFile.writeText(json.encodeToString(DatasetManifest(plan.summary, batches)))
        println("Planned ${plan.summary.candidates} cases in ${batches.size} batches")
    }

    fun begin(index: Int) {
        require(index in manifest().batches.indices) { "Unknown dataset batch: $index" }
        preparePhase(ActiveBatch(index, "base"))
    }

    private fun preparePhase(active: ActiveBatch) {
        File(work, "geometry").deleteRecursively()
        rendered.deleteRecursively()
        activeFile.writeText(json.encodeToString(active))
    }

    fun requests(): List<RenderRequest> = DatasetRenderSource(work).requests(plan)

    private fun ingest() {
        val active = active()
        val store = store(active.index)
        val files = rendered.walkTopDown().filter { it.isFile && it.extension == "png" }.toList()
        for ((index, request) in requests().withIndex()) for (density in densities) {
            val name = "r${index.toString().padStart(6, '0')}"
            val profile = if (density == 1) "mdpi" else "xhdpi"
            val png = files.filter { it.name.startsWith("DatasetPreview_${profile}_") && it.name.endsWith("_$name.png") }.singleOrNull()
            requireNotNull(png) { "Missing or ambiguous preview PNG: $name/$profile" }
            val geometry = File(work, "geometry/$index-$density.json")
            require(geometry.isFile) { "Missing render geometry: $name/$profile" }
            val slot = "${active.phase}-$index-$density"
            png.copyTo(File(store.directory, "$slot.png"), overwrite = true)
            geometry.copyTo(File(store.directory, "$slot.json"), overwrite = true)
            store.register(request.key, density, slot)
            CapturedRender(store.image(request.key, density), store.geometry(request.key, density))
        }
        store.save()
    }

    fun prepareProbes() {
        val active = active()
        require(active.phase == "base") { "Base renders are required before probes" }
        ingest()
        val store = store(active.index)
        val probes = linkedSetOf<VisibilityProbe>()
        val cases = cases(active.index)
        for (case in cases) {
            val targets = densities.flatMap { density -> visibilityTargets(case, store.geometry(beforeKey(case), density), store.geometry(afterKey(case), density)) }.toSet()
            for ((key, scene) in listOf(beforeKey(case) to case.before, afterKey(case) to case.after)) {
                for (id in scene.nodes().map { it.id }.filter { it in targets }) probes += VisibilityProbe(key, id)
            }
        }
        require((baseRenders(cases).size + probes.size) * densities.size <= maxRenderStates) { "Actual render dependencies exceed batch budget" }
        File(work, "probes-${active.index}.json").writeText(json.encodeToString(probes.toList()))
        preparePhase(ActiveBatch(active.index, "probes"))
    }

    fun exportBatch() {
        val active = active()
        require(active.phase == "probes") { "Visibility probes must be rendered first" }
        ingest()
        val store = store(active.index)
        val registryFile = File(work, "duplicates.json")
        val registry = json.decodeFromString<List<DuplicateGroup>>(registryFile.readText()).associateBy { it.hash }.toMutableMap()
        val resultsFile = File(work, "results.json")
        val results = json.decodeFromString<Map<String, String>>(resultsFile.readText()).toMutableMap()
        for (case in cases(active.index)) for (density in densities) {
            val profile = if (density == 1) "mdpi" else "xhdpi"
            val path = "$profile/${case.id}"
            val result = AnnotationAssembler.assemble(case, store, density)
            require(result.reason != "unstable-control") { "Identical control rendered differently: ${case.id}/$profile" }
            val sample = result.sample
            if (sample == null) { results[path] = result.reason; continue }
            val canonical = sample.copy(elements = sample.elements.sortedBy { Json.encodeToString(it) })
            val annotation = json.encodeToString(canonical)
            val hash = PixelImage(store.image(beforeKey(case), density)).hash() + PixelImage(store.image(afterKey(case), density)).hash()
            val existing = registry[hash]
            if (existing != null && (existing.conflict || existing.annotation != annotation)) {
                File(staging, existing.path).deleteRecursively()
                results[existing.path] = "ambiguous-labels"
                results[path] = "ambiguous-labels"
                registry[hash] = existing.copy(conflict = true)
                continue
            }
            if (existing != null && existing.key <= case.ref.key) { results[path] = "duplicate"; continue }
            if (existing != null) { File(staging, existing.path).deleteRecursively(); results[existing.path] = "duplicate" }
            val directory = File(staging, path).apply { mkdirs() }
            store.file(beforeKey(case), density).copyTo(File(directory, "before.png"))
            store.file(afterKey(case), density).copyTo(File(directory, "after.png"))
            File(directory, "annotation.json").writeText(annotation + "\n")
            registry[hash] = DuplicateGroup(hash, annotation, path, case.ref.key)
            results[path] = result.reason
        }
        registryFile.writeText(json.encodeToString(registry.values.sortedBy { it.hash }))
        resultsFile.writeText(json.encodeToString<Map<String, String>>(results.toSortedMap()))
        File(work, "completed-${active.index}").writeText("complete")
        store.directory.deleteRecursively()
        println("Batch ${active.index + 1}/${manifest().batches.size}: ${results.values.groupingBy { it }.eachCount()}")
    }

    fun finish() {
        val manifest = manifest()
        require(manifest.batches.indices.all { File(work, "completed-$it").isFile }) { "Dataset run is incomplete" }
        val examples = staging.walkTopDown().filter { it.isFile && it.name == "annotation.json" }.toList()
        require(examples.isNotEmpty()) { "No verified dataset examples" }
        if (output.exists()) {
            require(!Files.isSymbolicLink(output.toPath())) { "Output must not be a symlink" }
            val files = output.walkTopDown().filter { it.isFile }.toList()
            require(files.all { it.name in setOf("before.png", "after.png", "annotation.json") }) { "Output contains unrelated files: $output" }
            for (directory in files.map { requireNotNull(it.parentFile) }.distinct()) {
                require(directory.listFiles()?.map { it.name }?.toSet() == setOf("before.png", "after.png", "annotation.json")) { "Output contains an incomplete example: $directory" }
                val sample = json.decodeFromString<Sample>(File(directory, "annotation.json").readText())
                require(File(directory, sample.before).isFile && File(directory, sample.after).isFile) { "Missing existing images: $directory" }
            }
        }
        val parent = requireNotNull(output.parentFile)
        parent.mkdirs()
        val backup = File(parent, ".${output.name}-previous")
        require(!backup.exists()) { "Previous output backup exists: $backup" }
        if (output.exists()) Files.move(output.toPath(), backup.toPath(), StandardCopyOption.ATOMIC_MOVE)
        try {
            Files.move(staging.toPath(), output.toPath(), StandardCopyOption.ATOMIC_MOVE)
        } catch (error: Exception) {
            if (backup.exists()) Files.move(backup.toPath(), output.toPath(), StandardCopyOption.ATOMIC_MOVE)
            throw error
        }
        backup.deleteRecursively()
        println("Published ${examples.size} examples to $output")
    }
}
