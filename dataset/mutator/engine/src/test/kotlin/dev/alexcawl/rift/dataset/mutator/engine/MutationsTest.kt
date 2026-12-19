package dev.alexcawl.rift.dataset.mutator.engine

import dev.alexcawl.rift.dataset.mutator.annotations.MutationCollector
import dev.alexcawl.rift.dataset.mutator.annotations.MutationScope
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import kotlin.test.*

class MutationsTest : MutationScope by MutationScope.Empty {
    private data class Point(val x: Int, val y: Int)
    private data class Shape(val origin: Point, val visible: Boolean)

    private class RecordingCollector : MutationCollector by MutationScope.Empty.collector {
        val events = mutableListOf<String>()

        override fun startComposite() { events += "startComposite" }
        override fun endComposite() { events += "endComposite" }
        override fun startField(key: String) { events += "startField $key" }
        override fun endField() { events += "endField" }
        override fun startValue(original: Any?) { events += "startValue $original" }
        override fun endValue(result: Any?) { events += "endValue $result" }
    }

    private val increment = object : Mutator<Int> {
        context(scope: MutationScope)
        override fun transform(original: Int, seed: Long, strength: Int): Int {
            assertEquals(1, strength)
            return original + 1
        }
    }
    private val flip = object : Mutator<Boolean> {
        context(scope: MutationScope)
        override fun transform(original: Boolean, seed: Long, strength: Int) = !original
    }
    private val x = MutationAccessor("Point.x", increment, Point::x) { copy(x = it) }
    private val y = MutationAccessor("Point.y", increment, Point::y) { copy(y = it) }
    private val point = object : CompositeMutator<Point>(listOf(x, y)) {}
    private val shape = object : CompositeMutator<Shape>(listOf(
        MutationAccessor("Shape.origin", point, Shape::origin) { copy(origin = it) },
        MutationAccessor("Shape.visible", flip, Shape::visible) { copy(visible = it) },
    )) {}

    @Test
    fun selectionUsesInputOrderAndSeed() {
        val reversed = object : CompositeMutator<Point>(listOf(y, x)) {}
        val original = Point(0, 0)
        for (seed in 0L..100L) {
            val result = point.mutate(original, seed, strength = 1)
            assertEquals(result, point.mutate(original, seed, strength = 1))
            assertNotEquals(result, reversed.mutate(original, seed, strength = 1))
        }
    }

    @Test
    fun capacityIsRecursiveAndStrengthIsChosenPerCall() {
        val original = Shape(Point(0, 0), true)
        val mutator: Mutator<Shape> = shape
        assertEquals(1, increment.capacity)
        assertEquals(2, point.capacity)
        assertEquals(3, mutator.capacity)
        val variants = (0L..100L).map { seed -> mutator.mutate(original, seed, strength = 2) }
        assertEquals(setOf(
            Shape(Point(1, 1), true),
            Shape(Point(1, 0), false),
            Shape(Point(0, 1), false),
        ), variants.toSet())
        assertSame(original, mutator.mutate(original, 42, strength = 0))
        assertEquals(Shape(Point(1, 1), false), mutator.mutate(original, 42, strength = Int.MAX_VALUE))
        assertFailsWith<IllegalArgumentException> { mutator.mutate(original, 42, strength = -1) }
    }

    @Test
    fun everyMutatorBracketsItsOwnTransformIncludingNestedValues() {
        val original = Shape(Point(4, 8), true)
        val records = RecordingCollector()
        val changed = context(MutationScope(records)) { shape.mutate(original, 42, strength = 3) }
        assertEquals(shape.mutate(original, 42, strength = 3), changed)
        assertEquals(listOf(
            "startComposite",
            "startField Shape.origin",
            "startComposite",
            "startField Point.x", "startValue 4", "endValue 5", "endField",
            "startField Point.y", "startValue 8", "endValue 9", "endField",
            "endComposite",
            "endField",
            "startField Shape.visible", "startValue true", "endValue false", "endField",
            "endComposite",
        ), records.events)
    }

    @Test
    fun zeroStrengthStillBracketsACompositeWithoutReportingItsValue() {
        val original = Point(4, 8)
        val records = RecordingCollector()
        val single = object : CompositeMutator<Point>(listOf(x)) {}
        val result = context(MutationScope(records)) { single.mutate(original, 42, strength = 0) }
        assertSame(original, result)
        assertEquals(listOf("startComposite", "endComposite"), records.events)
    }

    @Test
    fun unchangedValueDoesNotTriggerAnotherDraw() {
        val noop = object : Mutator<Int> {
            context(scope: MutationScope)
            override fun transform(original: Int, seed: Long, strength: Int) = original
        }
        val mutator = object : CompositeMutator<Point>(listOf(
            MutationAccessor("Point.x", noop, Point::x) { copy(x = it) },
            MutationAccessor("Point.y", noop, Point::y) { copy(y = it) },
        )) {}
        val records = RecordingCollector()
        context(MutationScope(records)) {
            mutator.mutate(Point(0, 0), 42, strength = 1)
        }
        assertEquals(1, records.events.count { it.startsWith("startField") })
    }

    @Test
    fun nestedMutatorsReceiveTheOriginalScope() {
        val expected = MutationScope(RecordingCollector())
        val checked = object : Mutator<Int> {
            context(scope: MutationScope)
            override fun transform(original: Int, seed: Long, strength: Int): Int {
                assertSame(expected, scope)
                return original + 1
            }
        }
        val origin = object : CompositeMutator<Point>(listOf(
            MutationAccessor("Point.x", checked, Point::x) { copy(x = it) },
        )) {}
        val nested = object : CompositeMutator<Shape>(listOf(
            MutationAccessor("Shape.origin", origin, Shape::origin) { copy(origin = it) },
        )) {}
        val result = context(expected) {
            nested.mutate(Shape(Point(0, 0), true), 42, strength = 1)
        }
        assertEquals(Shape(Point(1, 0), true), result)
    }

    @Test
    fun emptyCompositeKeepsTheOriginal() {
        val empty = object : CompositeMutator<Point>(emptyList()) {}
        val original = Point(2, 4)
        assertEquals(0, empty.capacity)
        assertSame(original, empty.mutate(original, 42, strength = 1))
    }
}
