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
    @IgnoreMutation override val id: String,
    @DrawableRes @MutateWith(IconAssetMutator::class) val asset: Int = R.drawable.rift_star,
    override val style: UiStyle = UiStyle(),
    @MutateWith(ColorMutator::class) val tint: Color = Color.Unspecified,
    @IgnoreMutation val contentDescription: String? = null,
) : UiElement
