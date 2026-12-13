package dev.alexcawl.rift.dataset.core

import kotlinx.serialization.Serializable

@Serializable
@ConsistentCopyVisibility
data class Finding private constructor(
    val type: ElementType,
    val event: Event,
    val changes: List<Change>,
    val beforeBox: Frame?,
    val afterBox: Frame?,
) {
    companion object {
        fun added(type: ElementType, afterBox: Frame): Finding =
            Finding(type, Event.Added, emptyList(), null, afterBox)

        fun removed(type: ElementType, beforeBox: Frame): Finding =
            Finding(type, Event.Removed, emptyList(), beforeBox, null)

        fun modified(type: ElementType, beforeBox: Frame, afterBox: Frame,
            change: Change, vararg changes: Change): Finding =
            Finding(type, Event.Modified, (listOf(change) + changes).distinct().sortedBy(Change::ordinal), beforeBox, afterBox)
    }
}
