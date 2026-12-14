package dev.alexcawl.rift.dataset.generator

import java.awt.image.BufferedImage

class CapturedRender(val image: BufferedImage, val geometry: CaptureGeometry) {
    val nodes = geometry.nodes.associateBy { it.id }
    init {
        require(image.width == geometry.width && image.height == geometry.height) { "PNG and geometry dimensions differ" }
        require(nodes.size == geometry.nodes.size) { "Duplicate captured node ID" }
        require(geometry.density.isFinite() && geometry.density > 0) { "Invalid captured density" }
        for (node in geometry.nodes) {
            val frame = node.frame
            require(node.x.isFinite() && node.y.isFinite() && node.width >= 0 && node.height >= 0) { "Invalid captured layout: ${node.id}" }
            require(frame.start in 0..geometry.width && frame.end in frame.start..geometry.width && frame.top in 0..geometry.height && frame.bottom in frame.top..geometry.height) { "Captured frame is outside PNG: ${node.id}" }
        }
    }
}
