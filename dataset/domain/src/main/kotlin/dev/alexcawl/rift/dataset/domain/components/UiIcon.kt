package dev.alexcawl.rift.dataset.domain.components

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import dev.alexcawl.rift.dataset.domain.R
import dev.alexcawl.rift.dataset.domain.UiStyle
import dev.alexcawl.rift.dataset.domain.mutators.ColorMutator
import dev.alexcawl.rift.dataset.domain.mutators.IconAssetMutator
import dev.alexcawl.rift.dataset.mutator.annotations.IgnoreMutation
import dev.alexcawl.rift.dataset.mutator.annotations.Mutatable
import dev.alexcawl.rift.dataset.mutator.annotations.MutateWith

@Mutatable
data class UiIcon(
    override val id: String,
    @DrawableRes @MutateWith(IconAssetMutator::class) var asset: Int = R.drawable.rift_star,
    override var style: UiStyle = UiStyle(),
    @MutateWith(ColorMutator::class) var tint: Color = Color.Unspecified,
    @IgnoreMutation var contentDescription: String? = null,
) : UiElement

inline fun icon(id: String, block: UiIcon.() -> Unit = {}): UiIcon = UiIcon(id).apply(block)
