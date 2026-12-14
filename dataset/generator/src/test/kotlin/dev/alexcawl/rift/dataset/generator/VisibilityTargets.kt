package dev.alexcawl.rift.dataset.generator

import dev.alexcawl.rift.dataset.domain.components.UiContainer

fun visibilityTargets(case: MutationCase, before: CaptureGeometry, after: CaptureGeometry): Set<String> {
    val a = before.nodes.associateBy { it.id }
    val b = after.nodes.associateBy { it.id }
    val result = case.edits.map { it.targetId }.toMutableSet()
    val beforeParents = parents(case.before)
    val afterParents = parents(case.after)
    val added = b.keys - a.keys
    val removed = a.keys - b.keys
    result += added.filter { afterParents[it] !in added }
    result += removed.filter { beforeParents[it] !in removed }
    val models = case.after.nodes().associateBy { it.id }
    for (id in a.keys.intersect(b.keys)) {
        val x = a.getValue(id); val y = b.getValue(id)
        val model = models[id] ?: continue
        val parentMoves = ancestors(id, afterParents).any { parent ->
            val m = models[parent] ?: return@any false
            val p = a[parent] ?: return@any false
            val q = b[parent] ?: return@any false
            m is UiContainer && p.frame.hasArea() && q.frame.hasArea() && shifted(p, q) && sameMotion(x, y, p, q)
        }
        if (shifted(x, y) && !parentMoves || sizeChanged(model, x, y)) result += id
    }
    return result
}
