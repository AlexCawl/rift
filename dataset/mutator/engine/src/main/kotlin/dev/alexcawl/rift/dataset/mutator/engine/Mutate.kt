package dev.alexcawl.rift.dataset.mutator.engine

import dev.alexcawl.rift.dataset.domain.*
import dev.alexcawl.rift.dataset.domain.components.UiColumn
import dev.alexcawl.rift.dataset.domain.components.UiContainer
import dev.alexcawl.rift.dataset.domain.components.UiElement
import java.util.Random

private val defaults by lazy { mutationFields() }

fun <T : UiElement> T.mutate(seed: Long, count: Int = 1, fields: List<MutationField<*, *>> = defaults): MutationResult<T> {
    val result = UiScene(this).mutate(id, seed, count, fields)
    return MutationResult(requireNotNull(javaClass.cast(result.value.root)), result.mutations)
}

fun UiScene.mutate(
    targetId: String,
    seed: Long,
    count: Int = 1,
    fields: List<MutationField<*, *>> = defaults,
): MutationResult<UiScene> {
    require(count >= 0) { "Mutation count must be non-negative" }
    val target = requireElement(targetId)
    if (count == 0) return MutationResult(copyScene(this), emptyList())
    val selected = requireNotNull(target.sample(fields, seed, count)) {
        "No available fields for '$targetId'"
    }
    return MutationResult(replay(selected), selected)
}

private fun UiElement.sample(fields: List<MutationField<*, *>>, seed: Long, count: Int): List<PropertyEdit>? {
    val keys = fields.map { it.key }
    require(keys.toSet().size == keys.size && keys.none(String::isBlank)) { "Duplicate or empty mutation field" }
    val options = fields.flatMap { it.choices(this) }.groupBy { it.property }.toSortedMap().values.toMutableList()
    if (options.isEmpty()) return null
    require(count <= options.size) { "Requested $count distinct fields for '$id', available: ${options.size}" }
    val random = Random(seed)
    return List(count) {
        val values = options.removeAt(random.nextInt(options.size))
        values[random.nextInt(values.size)]
    }.sortedBy { it.property }
}

fun UiScene.variants(
    sceneKey: String,
    seed: Long,
    count: Int = 1,
    fields: List<MutationField<*, *>> = defaults,
    structure: Boolean = false,
): List<List<SceneEdit>> = buildList {
    require(count > 0) { "Mutation count must be positive" }
    fun seedFor(id: String) = "${sceneKey.length}:$sceneKey${id.length}:$id".fold(seed) { n, c -> 31L * n + c.code }
    val nodes = root?.walk().orEmpty().toList()
    nodes.sortedBy { it.id }.mapNotNullTo(this) { it.sample(fields, seedFor(it.id), count) }
    if (!structure) return@buildList
    val parents = nodes.filterIsInstance<UiContainer>().filter { it.children.isNotEmpty() }
    val parent = parents.firstOrNull { it is UiColumn } ?: parents.firstOrNull() ?: return@buildList
    val random = Random(seedFor(""))
    val repeated = parent.children.groupBy { it.javaClass }.values.maxBy { it.size }
    val siblings = if (repeated.size > 1) repeated else parent.children
    val child = siblings[random.nextInt(siblings.size)]
    val anchor = siblings[random.nextInt(siblings.size)]
    var prefix = "__rift__"
    while (nodes.any { it.id.startsWith(prefix) }) prefix += "_"
    val clone = child.copyTree { prefix + it }
    add(listOf(SceneEdit(parent.id, AddElement(clone), parent.children.indexOf(anchor))))
    add(listOf(SceneEdit(child.id, RemoveElement)))
}
