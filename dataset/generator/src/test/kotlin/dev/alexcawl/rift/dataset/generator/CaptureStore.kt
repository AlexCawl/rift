package dev.alexcawl.rift.dataset.generator

import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import kotlinx.serialization.json.Json

class CaptureStore(val directory: File) {
    private val slots = linkedMapOf<Pair<String, Int>, String>()
    init {
        val index = File(directory, "index.json")
        if (index.exists()) Json.decodeFromString<List<CaptureEntry>>(index.readText()).forEach { slots[it.key to it.density] = it.slot }
    }
    fun save() { File(directory, "index.json").writeText(Json.encodeToString(slots.map { CaptureEntry(it.key.first, it.key.second, it.value) })) }
    fun register(key: String, density: Int, slot: String) { slots[key to density] = slot }
    fun image(key: String, density: Int): BufferedImage = requireNotNull(ImageIO.read(file(key, density))) { "Unreadable PNG: $key" }
    fun file(key: String, density: Int): File = File(directory, "${slots.getValue(key to density)}.png")
    fun geometry(key: String, density: Int): CaptureGeometry = Json.decodeFromString(File(directory, "${slots.getValue(key to density)}.json").readText())
    fun keys(): Set<Pair<String, Int>> = slots.keys
}
