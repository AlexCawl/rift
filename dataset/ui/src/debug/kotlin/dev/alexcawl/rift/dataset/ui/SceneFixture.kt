package dev.alexcawl.rift.dataset.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.alexcawl.rift.dataset.domain.R
import dev.alexcawl.rift.dataset.domain.UiDimension.Fill
import dev.alexcawl.rift.dataset.domain.UiDimension.Fixed
import dev.alexcawl.rift.dataset.domain.UiScene
import dev.alexcawl.rift.dataset.domain.UiStyle
import dev.alexcawl.rift.dataset.domain.components.*

private val heading = UiRow(
    id = "heading",
    style = UiStyle(width = Fill, height = Fixed(32.dp)),
    arrangement = Arrangement.spacedBy(8.dp),
    alignment = Alignment.CenterVertically,
    children = listOf(
        UiIcon(
            id = "icon",
            style = UiStyle(width = Fixed(24.dp), height = Fixed(24.dp)),
            asset = R.drawable.rift_star,
            tint = Color(0xFF254D43),
        ),
        UiText(id = "title", text = "Rift", fontWeight = FontWeight.Bold),
    ),
)

private val contents = UiColumn(
    id = "contents",
    style = UiStyle(width = Fill, padding = PaddingValues(12.dp)),
    arrangement = Arrangement.spacedBy(8.dp),
    children = listOf(
        UiImage(
            id = "photo",
            style = UiStyle(width = Fill, height = Fixed(80.dp)),
            asset = R.drawable.rift_mountain,
            contentScale = ContentScale.Crop,
        ),
        heading,
        UiButton(
            id = "action",
            style = UiStyle(width = Fill, height = Fixed(48.dp)),
            color = Color(0xFF254D43),
            contentColor = Color.White,
            children = listOf(UiText(id = "action-label", text = "Save")),
        ),
    ),
)

private val controls = UiRow(
    id = "controls",
    style = UiStyle(width = Fill, height = Fixed(60.dp)),
    arrangement = Arrangement.SpaceBetween,
    alignment = Alignment.CenterVertically,
    children = listOf(
        UiCheckbox(id = "checkbox-on", checked = true),
        UiCheckbox(id = "checkbox-off"),
        UiSwitch(id = "switch-on", checked = true),
        UiSwitch(id = "switch-off", enabled = false),
    ),
)

private val centered = UiText(
    id = "centered",
    style = UiStyle(padding = PaddingValues(4.dp), background = Color(0xFF254D43), clip = RoundedCornerShape(8.dp)),
    text = "Center",
    color = Color.White,
)

private val overflow = UiBox(
    id = "overflow",
    style = UiStyle(
        width = Fixed(40.dp), height = Fixed(30.dp),
        offsetX = 48.dp, offsetY = 20.dp, background = Color.Blue,
    ),
)

private val column = UiColumn(
    id = "column",
    style = UiStyle(
        width = Fixed(320.dp), padding = PaddingValues(8.dp),
        offsetX = 16.dp, offsetY = 24.dp, background = Color.White,
    ),
    arrangement = Arrangement.spacedBy(12.dp),
    children = listOf(
        UiCard(
            id = "card",
            style = UiStyle(width = Fill, height = Fixed(240.dp)),
            color = Color(0xFFE0EAE5),
            children = listOf(contents),
        ),
        controls,
        UiBox(
            id = "aligned",
            style = UiStyle(width = Fill, height = Fixed(80.dp), background = Color(0xFFECEFF1)),
            alignment = Alignment.Center,
            children = listOf(centered),
        ),
        UiCard(
            id = "empty",
            style = UiStyle(width = Fill, height = Fixed(24.dp)),
            color = Color(0xFFB33D3D),
            shape = RectangleShape,
        ),
        UiBox(
            id = "clipper",
            style = UiStyle(width = Fixed(60.dp), height = Fixed(40.dp), clip = RectangleShape),
            children = listOf(overflow),
        ),
    ),
)

private val tinyButton = UiButton(
    id = "tiny-button",
    style = UiStyle(width = Fixed(12.dp), height = Fixed(12.dp), offsetX = 340.dp, offsetY = 760.dp),
    contentPadding = PaddingValues(0.dp),
    color = Color.Red,
    shape = RectangleShape,
)

internal val sceneFixture = UiScene(
    root = UiBox(
        id = "root",
        style = UiStyle(width = Fill, height = Fill, background = Color.White),
        children = listOf(column, tinyButton),
    ),
)
