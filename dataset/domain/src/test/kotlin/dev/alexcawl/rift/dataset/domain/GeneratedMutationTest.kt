package dev.alexcawl.rift.dataset.domain

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import dev.alexcawl.rift.dataset.domain.components.*
import dev.alexcawl.rift.dataset.domain.mutators.AlphaMutator
import dev.alexcawl.rift.dataset.domain.mutators.BooleanMutator
import dev.alexcawl.rift.dataset.domain.mutators.ColorMutator
import dev.alexcawl.rift.dataset.domain.mutators.FontSizeMutator
import dev.alexcawl.rift.dataset.domain.mutators.choices
import dev.alexcawl.rift.dataset.mutator.annotations.MutationScope
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator
import kotlin.test.*

class GeneratedMutationTest : MutationScope by MutationScope.Empty {
    @Test
    fun factoriesAndMutationsKeepConcreteTypes() {
        val seed = 42L
        val title: UiText = UiText(seed = seed, strength = 2)
        val changed: UiText = title.mutate(seed, strength = 1)
        assertTrue(title.text.isNotBlank())
        assertEquals(title.id, changed.id)
        assertNotEquals(title, changed)
        assertEquals(title, UiText(seed, 2))
        val nodes = listOf(
            UiBox(seed, 2).mutate(seed, 1), UiButton(seed, 2).mutate(seed, 1), UiCard(seed, 2).mutate(seed, 1),
            UiCheckbox(seed, 2).mutate(seed, 1), UiColumn(seed, 2).mutate(seed, 1), UiIcon(seed, 2).mutate(seed, 1),
            UiImage(seed, 2).mutate(seed, 1), UiRow(seed, 2).mutate(seed, 1), UiSwitch(seed, 2).mutate(seed, 1), changed,
        )
        assertEquals(10, nodes.map { it::class }.distinct().size)
        assertEquals(nodes.size, nodes.map { it.id }.distinct().size)
    }

    @Test
    fun strengthControlsTheExactNumberOfDistinctEdits() {
        val original = UiText("title", text = "Original")
        assertEquals(13, UiTextMutator.capacity)
        for (seed in 0L..30L) {
            for (strength in 0..14) {
                val modified = original.mutate(seed, strength)
                assertEquals(modified, UiTextMutator.mutate(original, seed, strength))
                assertEquals("title", modified.id)
                assertEquals(minOf(strength, 13), differences(original, modified))
            }
        }
        assertEquals(UiText("title", text = "Original"), original)
    }

    @Test
    fun nestedStyleReceivesItsShareOfTheParentStrength() {
        assertEquals(1, BooleanMutator.capacity)
        assertEquals(8, UiStyleMutator.capacity)
        assertEquals(9, UiBoxMutator.capacity)
        assertEquals(10, UiIconMutator.capacity)
        val box = UiBox("root")
        val partitions = (0L..100L).map { seed ->
            val changed = box.mutate(seed, strength = 3)
            val styleCount = styleDifferences(box.style, changed.style)
            val alignmentCount = if (box.alignment != changed.alignment) 1 else 0
            alignmentCount to styleCount
        }
        assertEquals(setOf(0 to 3, 1 to 2), partitions.toSet())
        assertEquals(8, styleDifferences(box.style, box.mutate(42, strength = 9).style))
        assertEquals(2, styleDifferences(UiStyle(), UiStyle(seed = 42, strength = 2)))
        assertSame(box, box.mutate(42, strength = 0))
    }

    @Test
    fun styleWeightDecreasesAfterEachDraw() {
        val icon = UiIcon("star")
        val seeds = 0L until 2000L
        val first = seeds.count { seed -> icon.mutate(seed, 1).style != icon.style }
        val both = seeds.count { seed -> styleDifferences(icon.style, icon.mutate(seed, 2).style) == 2 }
        assertEquals(8.0 / 10, first.toDouble() / seeds.count(), 0.05)
        assertEquals(7.0 / 9, both.toDouble() / first, 0.05)
    }

    @Test
    fun positiveStrengthRequiresAnAlternative() {
        val onlyOriginal = choices(true)
        assertTrue(onlyOriginal.mutate(true, 42, strength = 0))
        assertFailsWith<NoSuchElementException> { onlyOriginal.mutate(true, 42, strength = 1) }
    }

    @Test
    fun containerMutationsReuseChildrenAndRespectIgnoredProperties() {
        val icon = UiIcon("star", contentDescription = "Saved")
        val original = UiCard("parent", children = listOf(icon))
        val copy = original.mutate(Long.MIN_VALUE, strength = 2)
        assertNotEquals(original, copy)
        assertSame(original.children, copy.children)
        assertSame(icon, copy.children.single())
        for (seed in 0L..50L) assertEquals("Saved", icon.mutate(seed, strength = 2).contentDescription)
    }

    @Test
    fun booleansAlwaysFlipAndAlphaUsesThreeLevels() {
        val booleans: Mutator<Boolean> = BooleanMutator
        val alpha: Mutator<Float> = AlphaMutator
        assertTrue(booleans.mutate(false, 0, strength = 1))
        assertFalse(booleans.mutate(true, 42, strength = 1))
        val levels = setOf(0f, 0.5f, 1f)
        for (original in levels) {
            val actual = (0L..32L).map { alpha.mutate(original, it, strength = 1) }.toSet()
            assertEquals(levels - original, actual)
        }
    }

    @Test
    fun colorsAndFontSizesComeFromComposeValuesAndExcludeTheOriginal() {
        val color: Mutator<Color> = ColorMutator
        val fontSize: Mutator<TextUnit> = FontSizeMutator
        val colors = setOf(
            Color.Black, Color.DarkGray, Color.Gray, Color.LightGray, Color.White,
            Color.Red, Color.Green, Color.Blue, Color.Yellow, Color.Cyan, Color.Magenta,
        )
        val sizes = setOf(12.sp, 14.sp, 16.sp, 18.sp, 20.sp, 24.sp)
        val seeds = 0L..255L
        assertEquals(colors, seeds.map { color.mutate(Color.Unspecified, it, strength = 1) }.toSet())
        assertEquals(colors - Color.Blue, seeds.map { color.mutate(Color.Blue, it, strength = 1) }.toSet())
        assertEquals(sizes, seeds.map { fontSize.mutate(TextUnit.Unspecified, it, strength = 1) }.toSet())
        assertEquals(sizes - 16.sp, seeds.map { fontSize.mutate(16.sp, it, strength = 1) }.toSet())
    }
}

internal fun differences(a: UiText, b: UiText): Int {
    fun values(t: UiText) = with(t.style) {
        listOf(t.text, t.color, t.fontSize, t.fontWeight, t.maxLines,
            width, height, padding, offsetX, offsetY, alpha, background, clip)
    }
    return values(a).zip(values(b)).count { (x, y) -> x != y }
}

private fun styleDifferences(a: UiStyle, b: UiStyle): Int {
    fun values(style: UiStyle) = with(style) { listOf(width, height, padding, offsetX, offsetY, alpha, background, clip) }
    return values(a).zip(values(b)).count { (x, y) -> x != y }
}
