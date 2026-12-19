package dev.alexcawl.rift.dataset.generator

import java.nio.ByteBuffer
import java.security.MessageDigest
import java.util.BitSet

class PixelImage(val width: Int, val height: Int, val pixels: IntArray) {
    init {
        require(width > 0 && height > 0 && width * height == pixels.size) { "Invalid image size" }
    }

    internal fun difference(other: PixelImage): BitSet {
        require(width == other.width && height == other.height) { "Render dimensions differ" }
        return BitSet(pixels.size).apply {
            for (i in pixels.indices) if (pixels[i] != other.pixels[i]) set(i)
        }
    }

    internal fun hash(): String {
        val buffer = ByteBuffer.allocate(pixels.size * 4 + 8).putInt(width).putInt(height)
        buffer.asIntBuffer().put(pixels)
        return MessageDigest.getInstance("SHA-256").digest(buffer.array()).toHexString()
    }
}
