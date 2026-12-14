package dev.alexcawl.rift.dataset.generator

import androidx.compose.ui.layout.ContentScale
import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.core.ElementType
import dev.alexcawl.rift.dataset.core.Finding
import dev.alexcawl.rift.dataset.core.Sample
import dev.alexcawl.rift.dataset.domain.components.UiButton
import dev.alexcawl.rift.dataset.domain.components.UiCard
import dev.alexcawl.rift.dataset.domain.components.UiContainer
import dev.alexcawl.rift.dataset.domain.components.UiElement
import dev.alexcawl.rift.dataset.domain.components.UiIcon
import dev.alexcawl.rift.dataset.domain.components.UiImage
import dev.alexcawl.rift.dataset.domain.components.UiText
import java.util.BitSet

internal fun sizeChanged(model: UiElement, a: NodeGeometry, b: NodeGeometry): Boolean = when (model) {
    is UiCard, is UiButton -> resized(a, b)
    is UiImage, is UiIcon -> a.contentWidth != b.contentWidth || a.contentHeight != b.contentHeight
    else -> false
}

private fun cropChanged(model: UiImage, a: NodeGeometry, b: NodeGeometry): Boolean =
    model.contentScale == ContentScale.Crop &&
        a.contentWidth.toLong() * b.contentHeight != b.contentWidth.toLong() * a.contentHeight

internal fun shifted(a: NodeGeometry, b: NodeGeometry): Boolean = a.x != b.x || a.y != b.y
internal fun resized(a: NodeGeometry, b: NodeGeometry): Boolean = a.width != b.width || a.height != b.height
internal fun sameMotion(a: NodeGeometry, b: NodeGeometry, c: NodeGeometry, d: NodeGeometry): Boolean =
    b.x - a.x == d.x - c.x && b.y - a.y == d.y - c.y

private fun role(node: UiElement) = when (node) {
    is UiText -> ElementType.Text
    is UiIcon -> ElementType.Icon
    is UiImage -> ElementType.Image
    else -> ElementType.Widget
}

object AnnotationAssembler {
    fun assemble(case: MutationCase, captures: CaptureStore, density: Int): AnnotationResult {
        val beforeKey = beforeKey(case)
        val afterKey = afterKey(case)
        val before = CapturedRender(captures.image(beforeKey, density), captures.geometry(beforeKey, density))
        val after = CapturedRender(captures.image(afterKey, density), captures.geometry(afterKey, density))
        val a = PixelImage(before.image)
        val b = PixelImage(after.image)
        val delta = a.difference(b)
        if (case.control) return if (delta.isEmpty) AnnotationResult(Sample(2, "before.png", "after.png", emptyList()), "control") else AnnotationResult(null, "unstable-control")
        if (delta.isEmpty) return AnnotationResult(null, "no-visible-effect")
        val modelsBefore = case.before.nodes().associateBy { it.id }
        val modelsAfter = case.after.nodes().associateBy { it.id }
        val parentsBefore = parents(case.before)
        val parentsAfter = parents(case.after)
        val targets = visibilityTargets(case, before.geometry, after.geometry)
        class Visible(val geometry: NodeGeometry, val mask: BitSet, val signature: String)
        val cache = mutableMapOf<Pair<String, String>, Visible?>()
        fun visible(state: String, id: String): Visible? = cache.getOrPut(state to id) {
            val render = if (state == beforeKey) before else after
            val image = if (state == beforeKey) a else b
            val node = render.nodes[id] ?: return@getOrPut null
            if (!node.frame.hasArea()) return@getOrPut null
            val hidden = PixelImage(captures.image(hiddenKey(state, id), density))
            val mask = image.difference(hidden)
            if (mask.isEmpty) null else Visible(node, mask, image.signature(mask, node.x, node.y))
        }
        val beforeVisible = targets.associateWith { visible(beforeKey, it) }
        val afterVisible = targets.associateWith { visible(afterKey, it) }
        fun movedChildExplainsLayout(id: String, pixels: BitSet): Boolean {
            val child = (modelsAfter[id] as? UiContainer)?.children?.singleOrNull() ?: return false
            val old = beforeVisible[child.id] ?: return false
            val new = afterVisible[child.id] ?: return false
            if (!shifted(old.geometry, new.geometry) || resized(old.geometry, new.geometry)) return false
            val remaining = pixels.clone() as BitSet
            remaining.andNot(old.mask)
            remaining.andNot(new.mask)
            return remaining.isEmpty
        }

        val changes = mutableMapOf<String, MutableSet<Change>>()
        val counters = mutableMapOf<String, CaptureGeometry>()
        for ((effect, edits) in case.effects) {
            val id = edits.first().targetId
            val old = beforeVisible[id] ?: continue
            val new = afterVisible[id] ?: continue
            val change = edits.first().change
            val counterKey = counterKey(case, effect)
            val geometry = captures.geometry(counterKey, density)
            counters[effect] = geometry
            val effectPixels = b.difference(PixelImage(captures.image(counterKey, density)))
            val counterBounds = geometry.nodes.firstOrNull { it.id == id }?.frame
            val confirmed = effectPixels.intersects(new.geometry.frame, b.width, b.height) || counterBounds?.let { effectPixels.intersects(it, b.width, b.height) } == true
            if (!confirmed || !delta.intersects(old.mask) && !delta.intersects(new.mask)) continue
            if (change != Change.Layout && old.signature == new.signature) continue
            if (change == Change.Layout && !shifted(old.geometry, new.geometry) && !resized(old.geometry, new.geometry)) {
                if (movedChildExplainsLayout(id, effectPixels)) continue
            }
            changes.getOrPut(id) { mutableSetOf() } += change
        }
        val added = targets.filter { beforeVisible[it] == null && afterVisible[it] != null }.toSet()
        val removed = targets.filter { beforeVisible[it] != null && afterVisible[it] == null }.toSet()
        for (id in targets.sorted()) {
            val old = beforeVisible[id] ?: continue
            val new = afterVisible[id] ?: continue
            val model = modelsAfter[id] ?: continue
            if (ancestors(id, parentsAfter).any { it in added }) continue
            val own = changes.getOrPut(id) { mutableSetOf() }
            val hasSizeOrContentEdit = Change.Size in own || Change.Content in own
            if (sizeChanged(model, old.geometry, new.geometry) && old.signature != new.signature) {
                own += Change.Size
                if (model is UiImage && cropChanged(model, old.geometry, new.geometry)) own += Change.Content
            }
            if (!shifted(old.geometry, new.geometry)) continue
            val ownerMoves = ancestors(id, parentsAfter).any { parent ->
                val parentModel = modelsAfter[parent] ?: return@any false
                val x = before.nodes[parent] ?: return@any false
                val y = after.nodes[parent] ?: return@any false
                parentModel is UiContainer && shifted(x, y) && sameMotion(old.geometry, new.geometry, x, y)
            }
            if (ownerMoves) continue
            val ownedByLayout = ancestors(id, parentsAfter).any { parent ->
                if (changes[parent].orEmpty().none { it == Change.Layout || it == Change.Size }) return@any false
                val group = case.edits.firstOrNull { it.targetId == parent && (it.change == Change.Layout || it.change == Change.Size) } ?: return@any false
                val geometry = counters[group.effectKey] ?: return@any false
                val residual = geometry.nodes.firstOrNull { it.id == id } ?: return@any false
                !shifted(old.geometry, residual)
            }
            val stableSizeAnchor = hasSizeOrContentEdit && resized(old.geometry, new.geometry) &&
                (old.geometry.x == new.geometry.x || old.geometry.x + old.geometry.width == new.geometry.x + new.geometry.width || old.geometry.x + old.geometry.width / 2f == new.geometry.x + new.geometry.width / 2f) &&
                (old.geometry.y == new.geometry.y || old.geometry.y + old.geometry.height == new.geometry.y + new.geometry.height || old.geometry.y + old.geometry.height / 2f == new.geometry.y + new.geometry.height / 2f)
            if (!ownedByLayout && !stableSizeAnchor) own += Change.Layout
        }
        val findings = mutableListOf<Finding>()
        val unexplained = delta.clone() as BitSet
        fun cover(node: Visible?) {
            if (node == null) return
            val frame = node.geometry.frame
            val covered = BitSet(a.pixels.size)
            for (y in frame.top until frame.bottom) {
                covered.set(y * a.width + frame.start, y * a.width + frame.end)
            }
            covered.and(node.mask)
            unexplained.andNot(covered)
        }
        for (id in targets.sorted()) {
            if (id in added && ancestors(id, parentsAfter).none { it in added }) {
                findings += Finding.added(role(modelsAfter.getValue(id)), afterVisible.getValue(id)!!.geometry.frame)
                cover(afterVisible[id])
            } else if (id in removed && ancestors(id, parentsBefore).none { it in removed }) {
                findings += Finding.removed(role(modelsBefore.getValue(id)), beforeVisible.getValue(id)!!.geometry.frame)
                cover(beforeVisible[id])
            } else if (beforeVisible[id] != null && afterVisible[id] != null && changes[id].orEmpty().isNotEmpty()) {
                val labels = changes.getValue(id).sortedBy { it.ordinal }
                findings += Finding.modified(role(modelsAfter.getValue(id)), beforeVisible.getValue(id)!!.geometry.frame, afterVisible.getValue(id)!!.geometry.frame, labels.first(), *labels.drop(1).toTypedArray())
                cover(beforeVisible[id])
                cover(afterVisible[id])
            }
        }
        if (findings.isEmpty() || !unexplained.isEmpty) return AnnotationResult(null, "unverified")
        return AnnotationResult(Sample(2, "before.png", "after.png", findings), "accepted")
    }
}
