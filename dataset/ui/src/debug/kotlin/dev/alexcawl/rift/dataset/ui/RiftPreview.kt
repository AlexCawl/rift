package dev.alexcawl.rift.dataset.ui

import androidx.compose.ui.tooling.preview.Preview

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.ANNOTATION_CLASS)
@Retention(AnnotationRetention.BINARY)
@Preview(name = "mdpi", device = "spec:width=360px,height=800px,dpi=160", widthDp = 360, heightDp = 800, locale = "en-rUS")
@Preview(name = "xhdpi", device = "spec:width=720px,height=1600px,dpi=320", widthDp = 360, heightDp = 800, locale = "en-rUS")
annotation class RiftPreview
