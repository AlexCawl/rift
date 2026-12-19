package dev.alexcawl.rift.dataset.generator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import dev.alexcawl.rift.dataset.domain.ElementMutation
import dev.alexcawl.rift.dataset.domain.UiDimension
import dev.alexcawl.rift.dataset.mutator.annotations.Mutation
import kotlinx.serialization.json.*

internal fun mutationJson(mutations: List<ElementMutation>) = buildJsonObject {
    putJsonArray("mutations") {
        for (mutation in mutations) addJsonObject {
            put("id", mutation.id)
            when (mutation.operation) {
                Mutation.Add -> put("operation", "Add")
                Mutation.Remove -> put("operation", "Remove")
                Mutation.Modify -> Unit
            }
            putJsonArray("changes") {
                for (change in mutation.changes) addJsonObject {
                    put("key", change.key)
                    put("before", mutationValue(change.before))
                    put("after", mutationValue(change.after))
                }
            }
        }
    }
}

private fun mutationValue(value: Any?): JsonPrimitive = when (value) {
    null -> JsonNull
    is Boolean -> JsonPrimitive(value)
    is Number -> JsonPrimitive(value)
    is FontWeight -> JsonPrimitive(value.weight)
    else -> JsonPrimitive(describe(value))
}

private fun describe(value: Any): String = when (value) {
    Color.Unspecified -> "Color.Unspecified"
    is Color -> "#" + value.toArgb().toUInt().toString(16).padStart(8, '0').uppercase()
    is Dp -> value.toString().replace(".0.dp", ".dp")
    is TextUnit -> value.toString().replace(".0.sp", ".sp")
    is UiDimension.Fixed -> "Fixed(${describe(value.value)})"
    is PaddingValues -> {
        val padding = value.calculateTopPadding()
        if (value == PaddingValues(padding)) "PaddingValues(${describe(padding)})" else value.toString()
    }
    CircleShape -> "CircleShape"
    ContentScale.Crop -> "ContentScale.Crop"
    ContentScale.Fit -> "ContentScale.Fit"
    ContentScale.FillBounds -> "ContentScale.FillBounds"
    ContentScale.FillHeight -> "ContentScale.FillHeight"
    ContentScale.FillWidth -> "ContentScale.FillWidth"
    ContentScale.Inside -> "ContentScale.Inside"
    ContentScale.None -> "ContentScale.None"
    is Arrangement.HorizontalOrVertical -> when (value) {
        Arrangement.Center -> "Arrangement.Center"
        Arrangement.SpaceAround -> "Arrangement.SpaceAround"
        Arrangement.SpaceBetween -> "Arrangement.SpaceBetween"
        Arrangement.SpaceEvenly -> "Arrangement.SpaceEvenly"
        else -> "Arrangement.spacedBy(${describe(value.spacing)})"
    }
    else -> value.toString()
}
