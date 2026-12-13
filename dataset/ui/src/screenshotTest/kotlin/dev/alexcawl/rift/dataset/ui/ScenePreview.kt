package dev.alexcawl.rift.dataset.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.node.RootForTest
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import com.android.tools.screenshot.PreviewTest
import dev.alexcawl.rift.dataset.domain.walk
import kotlin.math.abs

@PreviewTest
@RiftPreview
@Composable
fun ScenePreview() {
    val root = LocalView.current as RootForTest
    val density = LocalDensity.current.density
    Box(Modifier.onGloballyPositioned {
        val nodes = root.semanticsOwner.getAllSemanticsNodes(mergingEnabled = false)
            .mapNotNull { node -> node.config.getOrNull(SemanticsProperties.TestTag)?.let { it to node } }
        check(nodes.map { it.first }.distinct().size == nodes.size) { "Duplicate testTag" }
        val byId = nodes.toMap()
        check(byId.keys == sceneFixture.root.walk().map { it.id }.toSet()) { "Missing nested element IDs" }

        fun bounds(id: String): Rect = byId.getValue(id).boundsInWindow
        fun expect(id: String, x: Float, y: Float, width: Float, height: Float) {
            val expected = Rect(x * density, y * density, (x + width) * density, (y + height) * density)
            check(bounds(id) == expected) { "$id: ${bounds(id)}, expected $expected" }
        }
        expect("root", 0f, 0f, 360f, 800f)
        expect("card", 24f, 32f, 304f, 240f)
        expect("photo", 36f, 44f, 280f, 80f)
        expect("heading", 36f, 132f, 280f, 32f)
        expect("icon", 36f, 136f, 24f, 24f)
        expect("action", 36f, 172f, 280f, 48f)
        expect("empty", 24f, 448f, 304f, 24f)
        expect("overflow", 72f, 504f, 12f, 20f)
        expect("tiny-button", 340f, 760f, 12f, 12f)
        check(abs(bounds("aligned").center.x - bounds("centered").center.x) <= 1f)
        check(abs(bounds("aligned").center.y - bounds("centered").center.y) <= 1f)
        check(bounds("action").contains(bounds("action-label").center))
        for ((id, state) in mapOf("checkbox-on" to ToggleableState.On, "checkbox-off" to ToggleableState.Off,
            "switch-on" to ToggleableState.On, "switch-off" to ToggleableState.Off)) {
            check(byId.getValue(id).config.getOrNull(SemanticsProperties.ToggleableState) == state) { "Unexpected state for $id" }
        }
        check(byId.getValue("switch-off").config.contains(SemanticsProperties.Disabled))
        val tiny = byId.getValue("tiny-button")
        check(tiny.touchBoundsInRoot.width > tiny.boundsInRoot.width) { "Touch target must exceed visual bounds" }
    }) {
        RiftTheme(painterResolver = fixturePainterResolver) {
            RiftTheme {
                check(LocalPainterResolver.current === fixturePainterResolver) { "Nested theme must inherit PainterResolver" }
                Render(sceneFixture)
            }
        }
    }
}
