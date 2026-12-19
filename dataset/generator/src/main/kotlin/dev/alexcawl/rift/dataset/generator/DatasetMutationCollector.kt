package dev.alexcawl.rift.dataset.generator

import dev.alexcawl.rift.dataset.domain.ElementMutation
import dev.alexcawl.rift.dataset.domain.PropertyChange
import dev.alexcawl.rift.dataset.mutator.annotations.Mutation
import dev.alexcawl.rift.dataset.mutator.annotations.MutationCollector

internal class DatasetMutationCollector(private val operation: Mutation) : MutationCollector {
    private sealed interface Frame
    private object Composite : Frame
    private class Field(val key: String) : Frame
    private class Value(val original: Any?) : Frame

    private val completed = mutableListOf<ElementMutation>()
    private val changes = mutableListOf<PropertyChange>()
    private val stack = ArrayDeque<Frame>()
    private var activeId: String? = null

    val mutations: List<ElementMutation> get() = completed.toList()

    override fun startMutation(id: String) {
        check(activeId == null) { "Mutation already active for '$activeId'" }
        activeId = id
    }

    override fun endMutation() {
        val id = checkNotNull(activeId) { "No active mutation" }
        check(stack.isEmpty()) { "Unfinished mutation for '$id'" }
        if (operation != Mutation.Modify || changes.isNotEmpty()) {
            completed += ElementMutation(id, operation, changes.toList())
        }
        activeId = null
        changes.clear()
    }

    override fun startComposite() = startMutator(Composite)

    override fun endComposite() {
        pop<Composite>()
    }

    override fun startField(key: String) {
        check(stack.lastOrNull() === Composite) { "No active composite for '$key'" }
        stack.addLast(Field(key))
    }

    override fun endField() {
        pop<Field>()
    }

    override fun startValue(original: Any?) = startMutator(Value(original))

    override fun endValue(result: Any?) {
        val original = pop<Value>().original
        val field = stack.lastOrNull() as? Field ?: return
        if (original != result) {
            changes += PropertyChange(field.key, original, result)
        }
    }

    private fun startMutator(frame: Frame) {
        check(activeId != null) { "No active mutation" }
        check(stack.isEmpty() || stack.last() is Field) { "Nested mutator without a field" }
        stack.addLast(frame)
    }

    private inline fun <reified T : Frame> pop(): T {
        val frame = stack.lastOrNull()
        check(frame is T) { "Expected ${T::class.simpleName} at the end of the mutation stack" }
        stack.removeLast()
        return frame
    }
}
