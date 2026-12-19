package dev.alexcawl.rift.dataset.mutator.annotations

interface MutationCollector {
    fun startMutation(id: String)
    fun endMutation()

    fun startComposite()
    fun endComposite()

    fun startField(key: String)
    fun endField()

    fun startValue(original: Any?)
    fun endValue(result: Any?)
}
