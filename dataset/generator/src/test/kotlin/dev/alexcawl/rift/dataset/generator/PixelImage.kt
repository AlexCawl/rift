package dev.alexcawl.rift.dataset.generator

import dev.alexcawl.rift.dataset.core.Frame
import java.awt.image.BufferedImage
import java.nio.ByteBuffer
import java.security.MessageDigest
import java.util.BitSet
import kotlin.math.roundToInt

internal class PixelImage(image: BufferedImage) {
    val width = image.width
    val height = image.height
    val pixels: IntArray = image.getRGB(0, 0, width, height, null, 0, width)
    fun difference(other: PixelImage): BitSet {
        require(width == other.width && height == other.height) { "Render dimensions differ" }
        return BitSet(pixels.size).apply { for (i in pixels.indices) if (pixels[i] != other.pixels[i]) set(i) }
    }
    fun signature(mask: BitSet, x: Float, y: Float): String {
        val data = ByteBuffer.allocate(mask.cardinality() * 12)
        var bit = mask.nextSetBit(0)
        while (bit >= 0) {
            data.putInt(bit % width - x.roundToInt()).putInt(bit / width - y.roundToInt()).putInt(pixels[bit])
            bit = mask.nextSetBit(bit + 1)
        }
        return digest(data.array())
    }
    fun hash(): String {
        val buffer = ByteBuffer.allocate(pixels.size * 4 + 8).putInt(width).putInt(height)
        pixels.forEach { buffer.putInt(it) }
        return digest(buffer.array())
    }
}

internal fun digest(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
internal fun Frame.hasArea(): Boolean = start < end && top < bottom
internal fun BitSet.intersects(frame: Frame, width: Int, height: Int): Boolean {
    for (y in frame.top.coerceAtLeast(0) until frame.bottom.coerceAtMost(height)) {
        val first = y * width + frame.start.coerceIn(0, width)
        val end = y * width + frame.end.coerceIn(0, width)
        val bit = nextSetBit(first)
        if (bit >= 0 && bit < end) return true
    }
    return false
}
