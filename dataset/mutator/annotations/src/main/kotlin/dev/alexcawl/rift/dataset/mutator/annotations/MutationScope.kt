package dev.alexcawl.rift.dataset.mutator.annotations

interface MutationScope {
    val collector: MutationCollector

    object Empty : MutationScope {
        override val collector = object : MutationCollector {
            override fun startMutation(id: String) = Unit
            override fun endMutation() = Unit
            override fun startComposite() = Unit
            override fun endComposite() = Unit
            override fun startField(key: String) = Unit
            override fun endField() = Unit
            override fun startValue(original: Any?) = Unit
            override fun endValue(result: Any?) = Unit
        }
    }
}

fun MutationScope(collector: MutationCollector): MutationScope = object : MutationScope {
    override val collector = collector
}

context(scope: MutationScope)
inline fun <Result> collectMutation(id: String, crossinline block: () -> Result): Result {
    scope.collector.startMutation(id)
    val result = block()
    scope.collector.endMutation()
    return result
}
