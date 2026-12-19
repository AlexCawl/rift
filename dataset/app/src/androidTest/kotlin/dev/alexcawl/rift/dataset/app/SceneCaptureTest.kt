package dev.alexcawl.rift.dataset.app

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.alexcawl.rift.dataset.core.Frame
import dev.alexcawl.rift.dataset.domain.components.UiText
import dev.alexcawl.rift.dataset.domain.replace
import dev.alexcawl.rift.dataset.domain.withStyle
import dev.alexcawl.rift.dataset.generator.scenes.cardScene
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SceneCaptureTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun capturesRenderedPropertiesAndMovementOutsideTheMutationTarget() = compose.withSceneCapture { renderer ->
        for (density in 1..2) {
            val scene = cardScene()
            val before = renderer.capture(scene, density).nodes
            assertEquals(7, before.size)
            assertEquals(Frame(0, 0, 360 * density, 800 * density), before.getValue("root").frame)
            assertEquals("body", before.getValue("title").parent)
            assertEquals(20.sp, before.getValue("title").fontSize)
            assertEquals(listOf(Color(0xFF2459A6)), before.getValue("favorite").colors)
            assertEquals(ContentScale.Crop, before.getValue("cover").scale)
            assertTrue(before.getValue("card").shapes.isNotEmpty())
            val title = scene.requireElement("title") as UiText
            val changed = scene.replace(title.id, title.copy(fontSize = 32.sp))
            val after = renderer.capture(changed, density).nodes
            assertEquals(32.sp, after.getValue("title").fontSize)
            assertTrue(after.getValue("description").position.y > before.getValue("description").position.y)
        }
    }

    @Test
    fun opacityDoesNotIntroduceAContour() = compose.withSceneCapture { renderer ->
        val scene = cardScene()
        val title = scene.requireElement("title")
        for (alpha in listOf(0f, 0.5f, 1f)) {
            val changed = scene.withStyle(title.id, title.style.copy(alpha = alpha))
            val captured = renderer.capture(changed, 1).nodes.getValue("title")
            assertEquals(alpha, captured.alpha, 0f)
            assertTrue(captured.shapes.isEmpty())
        }
        val clipped = scene.withStyle(title.id, title.style.copy(clip = CircleShape, alpha = 0.5f))
        assertEquals(listOf(CircleShape), renderer.capture(clipped, 1).nodes.getValue("title").shapes)
    }
}
