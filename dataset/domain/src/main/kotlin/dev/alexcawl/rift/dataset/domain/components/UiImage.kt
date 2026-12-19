package dev.alexcawl.rift.dataset.domain.components

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import dev.alexcawl.rift.dataset.domain.R
import dev.alexcawl.rift.dataset.domain.UiStyle
import dev.alexcawl.rift.dataset.domain.mutators.ColorMutator
import dev.alexcawl.rift.dataset.domain.mutators.ContentScaleMutator
import dev.alexcawl.rift.dataset.domain.mutators.ImageAssetMutator
import dev.alexcawl.rift.dataset.mutator.annotations.IgnoreMutation
import dev.alexcawl.rift.dataset.mutator.annotations.Mutatable
import dev.alexcawl.rift.dataset.mutator.annotations.MutateWith

@Mutatable
data class UiImage(
    @IgnoreMutation override val id: String,
    @DrawableRes @MutateWith(ImageAssetMutator::class) val asset: Int = R.drawable.rift_mountain,
    override val style: UiStyle = UiStyle(),
    @MutateWith(ContentScaleMutator::class) val contentScale: ContentScale = ContentScale.Fit,
    @MutateWith(ColorMutator::class) val tint: Color = Color.Unspecified,
    @IgnoreMutation val contentDescription: String? = null,
) : UiElement
