package dev.alexcawl.rift.dataset.mutator.engine

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.alexcawl.rift.dataset.domain.*
import dev.alexcawl.rift.dataset.domain.components.UiText
import dev.alexcawl.rift.dataset.domain.components.card
import dev.alexcawl.rift.dataset.domain.components.child
import dev.alexcawl.rift.dataset.domain.components.icon
import dev.alexcawl.rift.dataset.domain.components.image
import dev.alexcawl.rift.dataset.domain.components.text
import dev.alexcawl.rift.dataset.domain.mutators.ColorMutator
import kotlin.test.*

class GeneratedMutationTest {
    @Test
    fun seededSceneMutationUsesKotlinTypesAndCanReplayEachEdit() {
        val original = scene {
            card("card") {
                child { text("title") { color = Color.Black; fontSize = 16.sp } }
                child { text("subtitle") { text = "Before" } }
            }
        }
        val fields = mutationFields().filter { it.key in setOf("text.color", "text.fontSize", "text.maxLines") }
        val result = original.mutate("title", seed = 41L, count = 3, fields = fields)
        val title = result.value.requireElement("title") as UiText
        assertNotEquals(Color.Black, title.color)
        assertTrue(title.fontSize in listOf(14.sp, 18.sp))
        assertTrue(title.maxLines in setOf(1, 2))
        assertEquals(UiText("title", color = Color.Black), original.requireElement("title"))
        val replay = original.replay(result.mutations)
        assertEquals(result.value, replay)
        assertEquals(result.value, original.mutate("title", 41L, 3, fields.reversed()).value)
        (result.value.requireElement("subtitle") as UiText).text = "After"
        assertEquals("Before", (original.requireElement("subtitle") as UiText).text)
    }

    @Test
    fun fieldsOfAnImmutableStyleAreIndependentAndMetadataIsExcluded() {
        val node = image("logo") { contentDescription = "Cover" }
        val fields = mutationFields().filter { it.key in setOf("padding", "offsetX", "alpha") }
        val result = node.mutate(42, 3, fields)
        assertNotNull(result.value.style.padding)
        assertNotEquals(0.dp, result.value.style.offsetX)
        assertEquals(0.5f, result.value.style.alpha)
        assertEquals(UiStyle(), node.style)
        assertEquals(node.id, result.value.id)
        assertEquals(node.contentDescription, result.value.contentDescription)
        assertTrue(mutationFields().none { it.key.substringAfterLast('.') in setOf("id", "children", "style", "contentDescription") })
        assertFailsWith<IllegalArgumentException> { node.mutate(42, 4, fields) }
    }

    @Test
    fun onePaletteAppliesAcrossComponentsAndSkipsTheCurrentValue() {
        val palette = ColorMutator.alternatives(Color.Unspecified)
        val red = palette.getValue("red")
        val fields = mutationFields().filter { it.key in setOf("text.color", "card.color", "icon.tint") }
        val nodes = listOf(
            text("t") { color = red },
            card("c") { color = red },
            icon("i") { tint = red })
        for (node in nodes) {
            val edit = node.mutate(7, fields = fields).mutations.single()
            assertEquals(red, edit.before)
            assertEquals(palette.getValue("blue"), edit.after)
        }
    }
}
