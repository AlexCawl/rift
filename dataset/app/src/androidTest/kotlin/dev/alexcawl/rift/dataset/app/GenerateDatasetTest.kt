package dev.alexcawl.rift.dataset.app

import android.graphics.Bitmap
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.alexcawl.rift.dataset.generator.DatasetCatalog
import dev.alexcawl.rift.dataset.generator.MutationPlan
import dev.alexcawl.rift.dataset.generator.PixelImage
import dev.alexcawl.rift.dataset.generator.generate
import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GenerateDatasetTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun generateDataset() {
        val args = InstrumentationRegistry.getArguments()
        val catalog = DatasetCatalog.scenes
        val selected = args.getString("scenes")?.split(',') ?: catalog.keys
        val plan = MutationPlan(
            scenes = selected.associateWith { catalog.getValue(it)() },
            seed = args.getString("seed", "0").toLong(),
            structure = args.getString("structure", "false").toBooleanStrict(),
        )
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val work = checkNotNull(context.getExternalFilesDir(null)).resolve("rift-export")
        check(work.deleteRecursively()) { "Cannot clear previous captures" }
        compose.withSceneCapture { renderer ->
            val results = plan.generate(
                work.resolve("samples"),
                maxRenderStates = args.getString("batchStates", "512").toInt(),
                writePng = ::writePng,
                render = renderer::capture,
            )
            work.resolve("results.json").writeText(Json.encodeToString(results))
        }
    }
}

private fun writePng(image: PixelImage, file: File) {
    val bitmap = Bitmap.createBitmap(image.pixels, image.width, image.height, Bitmap.Config.ARGB_8888)
    file.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    bitmap.recycle()
}
