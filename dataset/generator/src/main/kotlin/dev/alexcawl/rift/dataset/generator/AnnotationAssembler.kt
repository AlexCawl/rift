package dev.alexcawl.rift.dataset.generator

import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.core.Finding
import dev.alexcawl.rift.dataset.core.Sample
import dev.alexcawl.rift.dataset.domain.UiScene
import dev.alexcawl.rift.dataset.domain.withStyle
import java.util.BitSet

internal data class AnnotationResult(val sample: Sample?, val reason: String)

internal fun annotate(
    case: MutationCase,
    before: CapturedRender,
    after: CapturedRender,
    render: (UiScene) -> CapturedRender,
): AnnotationResult {
    val delta = before.image.difference(after.image)
    fun sample(findings: List<Finding>) = Sample(2, "before.png", "after.png", findings)
    if (case.control) {
        check(delta.isEmpty) { "Identical control rendered differently: ${case.id}" }
        return AnnotationResult(sample(emptyList()), "control")
    }
    if (delta.isEmpty) return AnnotationResult(null, "no-visible-effect")

    val structural = before.nodes.keys != after.nodes.keys
    val ids = (before.nodes.keys + after.nodes.keys).filter { before.nodes[it] != after.nodes[it] }
    val old = ids.associateWith { before.visible(case.before, it, render) }
    val new = ids.associateWith { after.visible(case.after, it, render) }
    val confirmed = confirmChanges(case, after, old, new, render)
    val unexplained = delta.clone() as BitSet
    val findings = mutableListOf<Finding>()

    for (id in ids) {
        val a = old[id]
        val b = new[id]
        if (a == null && b == null) continue
        if (!structural && a?.mask?.intersects(delta) != true && b?.mask?.intersects(delta) != true) continue
        val finding = when {
            a == null -> {
                val node = requireNotNull(b).node
                if (after.ancestors(node).any { old[it] == null && new[it] != null }) continue
                Finding.added(node.type, node.frame)
            }
            b == null -> {
                if (before.ancestors(a.node).any { old[it] != null && new[it] == null }) continue
                Finding.removed(a.node.type, a.node.frame)
            }
            else -> {
                val changes = b.node.changesFrom(a.node)
                if (case.probes.isNotEmpty()) changes.retainAll(confirmed[id].orEmpty())
                if (after.movedIndependently(before, id, structural, changes)) changes += Change.Layout
                if (changes.isEmpty()) continue
                Finding.modified(b.node.type, a.node.frame, b.node.frame, changes.first(), *changes.drop(1).toTypedArray())
            }
        }
        findings += finding
        a?.cover(unexplained, before.image.width)
        b?.cover(unexplained, after.image.width)
    }
    if (!unexplained.isEmpty) return AnnotationResult(null, "unverified")
    return AnnotationResult(sample(findings), "accepted")
}

private class Visible(val node: RenderedNode, val mask: BitSet) {
    fun cover(unexplained: BitSet, width: Int) {
        val frame = node.frame
        val covered = BitSet()
        for (y in frame.top until frame.bottom) {
            covered.set(y * width + frame.start, y * width + frame.end)
        }
        covered.and(mask)
        unexplained.andNot(covered)
    }
}

private fun CapturedRender.visible(scene: UiScene, id: String, render: (UiScene) -> CapturedRender): Visible? {
    val node = nodes[id] ?: return null
    if (node.frame.start >= node.frame.end || node.frame.top >= node.frame.bottom) return null
    val hidden = scene.withStyle(id, scene.requireElement(id).style.copy(alpha = 0f))
    val mask = image.difference(render(hidden).image)
    return if (mask.isEmpty) null else Visible(node, mask)
}

private fun confirmChanges(
    case: MutationCase,
    after: CapturedRender,
    old: Map<String, Visible?>,
    new: Map<String, Visible?>,
    render: (UiScene) -> CapturedRender,
): Map<String, Set<Change>> {
    val confirmed = mutableMapOf<String, MutableSet<Change>>()
    for (probe in case.probes) {
        val counter = render(probe)
        val effect = after.image.difference(counter.image)
        if (effect.isEmpty) continue
        for ((id, current) in new) {
            if (current == null) continue
            val previous = counter.nodes[id] ?: continue
            if (effect.intersects(current.mask) || old[id]?.mask?.intersects(effect) == true) {
                confirmed.getOrPut(id) { mutableSetOf() } += current.node.changesFrom(previous)
            }
        }
    }
    return confirmed
}
