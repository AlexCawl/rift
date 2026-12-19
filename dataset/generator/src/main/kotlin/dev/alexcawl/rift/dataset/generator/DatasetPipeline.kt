package dev.alexcawl.rift.dataset.generator

import dev.alexcawl.rift.dataset.domain.UiScene
import java.io.File
import kotlinx.serialization.json.Json

fun MutationPlan.generate(
    output: File,
    maxRenderStates: Int = 512,
    densities: List<Int> = listOf(1, 2),
    writePng: (PixelImage, File) -> Unit,
    render: (UiScene, Int) -> CapturedRender,
): Map<String, String> {
    require(output.mkdirs() || output.list()?.isEmpty() == true) { "Expected empty staging directory: $output" }
    val writer = DatasetWriter(output, writePng)
    for (batch in batches(maxRenderStates, densities.size)) for (density in densities) {
        val profile = if (density == 1) "mdpi" else "xhdpi"
        val baselines = mutableMapOf<String, CapturedRender>()
        for (case in batch) {
            val before = baselines.getOrPut(case.sceneKey) { render(case.before, density) }
            val after = render(case.after, density)
            val result = annotate(case, before, after) { render(it, density) }
            writer.record(profile, case, result, before.image, after.image)
        }
    }
    check("control" in writer.results.values) { "No verified dataset examples" }
    return writer.results
}

private class DatasetWriter(private val output: File, private val writePng: (PixelImage, File) -> Unit) {
    private val json = Json { prettyPrint = true }
    private val groups = mutableMapOf<String, MutableList<String>>()
    val results = sortedMapOf<String, String>()

    fun record(profile: String, case: MutationCase, result: AnnotationResult, before: PixelImage, after: PixelImage) {
        val path = "$profile/${case.id}"
        results[path] = result.reason
        val sample = result.sample ?: return
        val canonical = sample.copy(elements = sample.elements.sortedBy { Json.encodeToString(it) })
        val annotation = json.encodeToString(canonical) + "\n"
        val paths = groups.getOrPut(before.hash() + after.hash()) { mutableListOf() }
        paths += path
        val first = paths.first()
        val directory = output.resolve(first)
        val file = directory.resolve("annotation.json")
        when {
            paths.size == 1 -> {
                check(directory.mkdirs()) { "Cannot create example: $path" }
                writePng(before, directory.resolve(sample.before))
                writePng(after, directory.resolve(sample.after))
                file.writeText(annotation)
                directory.resolve("mutation.json").writeText(json.encodeToString(mutationJson(case.mutations)) + "\n")
            }
            results[first] == "ambiguous-labels" -> results[path] = "ambiguous-labels"
            file.readText() == annotation -> results[path] = "duplicate"
            else -> {
                check(directory.deleteRecursively()) { "Cannot discard conflicting examples" }
                paths.forEach { results[it] = "ambiguous-labels" }
            }
        }
    }
}
