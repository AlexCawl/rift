package dev.alexcawl.rift.dataset.mutator.annotations

import kotlin.reflect.KClass

@Target(AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.BINARY)
annotation class MutateWith(val value: KClass<out Mutator<*>>)
