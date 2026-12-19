package dev.alexcawl.rift.dataset.generator.scenes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.alexcawl.rift.dataset.domain.R
import dev.alexcawl.rift.dataset.domain.UiDimension.Fill
import dev.alexcawl.rift.dataset.domain.UiDimension.Fixed
import dev.alexcawl.rift.dataset.domain.UiScene
import dev.alexcawl.rift.dataset.domain.UiStyle
import dev.alexcawl.rift.dataset.domain.components.*

fun cardScene(): UiScene {
    val body = UiColumn(
        id = "body",
        style = UiStyle(width = Fill, padding = PaddingValues(16.dp)),
        arrangement = Arrangement.spacedBy(12.dp),
        children = listOf(
            UiImage(
                id = "cover",
                style = UiStyle(width = Fill, height = Fixed(112.dp)),
                asset = R.drawable.rift_mountain,
                contentScale = ContentScale.Crop,
            ),
            UiText(
                id = "title",
                text = "Weekend in the mountains",
                color = Color(0xFF202124),
                fontSize = 20.sp,
            ),
            UiText(id = "description", text = "A quiet place to explore.", color = Color(0xFF454A52)),
            UiIcon(id = "favorite", asset = R.drawable.rift_star, tint = Color(0xFF2459A6)),
        ),
    )
    val card = UiCard(
        id = "card",
        style = UiStyle(width = Fill, height = Fixed(280.dp)),
        color = Color(0xFFEDF2FA),
        children = listOf(body),
    )
    val root = UiBox(
        id = "root",
        style = UiStyle(width = Fill, height = Fill, padding = PaddingValues(24.dp), background = Color(0xFFF9FAFC)),
        children = listOf(card),
    )
    return UiScene(root)
}
