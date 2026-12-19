package dev.alexcawl.rift.dataset.generator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.alexcawl.rift.dataset.domain.ElementMutation
import dev.alexcawl.rift.dataset.domain.PropertyChange
import dev.alexcawl.rift.dataset.mutator.annotations.Mutation
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class MutationJsonTest {
    @Test
    fun preservesElementIdsLeafKeysAndJsonTypes() {
        val log = listOf(
            ElementMutation("title", Mutation.Modify, listOf(
                PropertyChange("UiText.fontSize", 14.sp, 20.sp),
                PropertyChange("UiStyle.alpha", 1f, 0.5f),
                PropertyChange("UiStyle.padding", null, PaddingValues(8.dp)),
            )),
            ElementMutation("check", Mutation.Modify, listOf(PropertyChange("UiCheckbox.checked", false, true))),
        )
        val expected = Json.parseToJsonElement("""
            {"mutations": [
                {"id": "title", "changes": [
                    {"key": "UiText.fontSize", "before": "14.sp", "after": "20.sp"},
                    {"key": "UiStyle.alpha", "before": 1.0, "after": 0.5},
                    {"key": "UiStyle.padding", "before": null, "after": "PaddingValues(8.dp)"}
                ]},
                {"id": "check", "changes": [
                    {"key": "UiCheckbox.checked", "before": false, "after": true}
                ]}
            ]}
        """)
        assertEquals(expected, mutationJson(log))
    }

    @Test
    fun structuralEventsHaveStableValuesWithoutObjectIdentities() {
        val log = listOf(
            ElementMutation("image", Mutation.Add, listOf(
                PropertyChange("UiImage.contentScale", ContentScale.Fit, ContentScale.Crop),
            )),
            ElementMutation("old", Mutation.Remove, emptyList()),
            ElementMutation("body", Mutation.Modify, listOf(
                PropertyChange("UiColumn.arrangement", Arrangement.spacedBy(12.dp), Arrangement.Center),
            )),
        )
        val expected = Json.parseToJsonElement("""
            {"mutations": [
                {"id": "image", "operation": "Add", "changes": [
                    {"key": "UiImage.contentScale", "before": "ContentScale.Fit", "after": "ContentScale.Crop"}
                ]},
                {"id": "old", "operation": "Remove", "changes": []},
                {"id": "body", "changes": [
                    {"key": "UiColumn.arrangement", "before": "Arrangement.spacedBy(12.dp)", "after": "Arrangement.Center"}
                ]}
            ]}
        """)
        assertEquals(expected, mutationJson(log))
    }
}
