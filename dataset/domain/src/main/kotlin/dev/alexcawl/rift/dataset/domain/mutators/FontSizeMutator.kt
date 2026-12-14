package dev.alexcawl.rift.dataset.domain.mutators

import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import dev.alexcawl.rift.dataset.core.Change
import dev.alexcawl.rift.dataset.mutator.annotations.Mutator

object FontSizeMutator : Mutator<TextUnit> {
    override val change = Change.Size

    override fun alternatives(value: TextUnit): Map<String, TextUnit> {
        val size = value.value.takeIf { it.isFinite() && it > 0 } ?: 16f
        return mapOf("smaller" to (size - 2f).coerceAtLeast(1f).sp, "larger" to (size + 2f).sp)
    }
}
