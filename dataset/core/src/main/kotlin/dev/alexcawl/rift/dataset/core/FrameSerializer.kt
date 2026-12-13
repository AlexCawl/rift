package dev.alexcawl.rift.dataset.core

import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive

object FrameSerializer : KSerializer<Frame> {
    private val coordinates = ListSerializer(Int.serializer())
    override val descriptor = coordinates.descriptor

    override fun serialize(encoder: Encoder, value: Frame) {
        encoder.encodeSerializableValue(coordinates, listOf(value.start, value.top, value.end, value.bottom))
    }

    override fun deserialize(decoder: Decoder): Frame {
        val values = if (decoder is JsonDecoder) {
            decoder.decodeJsonElement().jsonArray.map {
                val value = it.jsonPrimitive
                require(!value.isString) { "Coordinate must be an integer" }
                value.int
            }
        } else decoder.decodeSerializableValue(coordinates)
        require(values.size == 4) { "Box must contain start, top, end, bottom" }
        return Frame(values[0], values[1], values[2], values[3])
    }
}
