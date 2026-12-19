package dev.alexcawl.rift.dataset.mutator.annotations

interface Mutator<Value> {
    val capacity: Int get() = 1

    context(scope: MutationScope)
    fun mutate(original: Value, seed: Long, strength: Int): Value {
        scope.collector.startValue(original)
        val result = transform(original, seed, strength)
        scope.collector.endValue(result)
        return result
    }

    context(scope: MutationScope)
    fun transform(original: Value, seed: Long, strength: Int): Value
}
