package com.financeapp.common.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import java.util.UUID

@JvmInline
@Serializable(with = IdSerializer::class)
value class Id<T>(val value: String) {

    companion object {
        fun <T> generate(): Id<T> = Id(UUID.randomUUID().toString())
        fun <T> fromString(value: String): Id<T> = Id(value)
    }

    override fun toString(): String = value
}

class IdSerializer<T> : KSerializer<Id<T>> {
    override val descriptor = PrimitiveSerialDescriptor("Id", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Id<T>) {
        encoder.encodeString(value.value)
    }

    override fun deserialize(decoder: Decoder): Id<T> {
        return Id.fromString(decoder.decodeString())
    }
}
