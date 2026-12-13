package dev.alexcawl.rift.dataset.domain

data class UiScene(val root: UiElement) {
    init {
        val ids = mutableSetOf<String>()
        root.walk().forEach {
            require(it.id.isNotBlank()) { "Node ID must not be blank" }
            require(ids.add(it.id)) { "Duplicate node ID: ${it.id}" }
            require(it.offsetX.value.isFinite() && it.offsetY.value.isFinite()) { "Offsets must be finite" }
            require(it.alpha.isFinite() && it.alpha in 0f..1f) { "Alpha must be between 0 and 1" }
            if (it is UiText) require(it.maxLines > 0) { "maxLines must be positive" }
        }
    }
}

inline fun scene(root: () -> UiElement): UiScene = UiScene(root())
