package io.github.crazybene.pizzadoughcalculator.data

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

object TestDataSerializer : Serializer<TestData> {
    override val defaultValue = TestData(0)

    override suspend fun readFrom(input: InputStream) =
        try {
            Json.decodeFromString<TestData>(
                input.readBytes().decodeToString(),
            )
        } catch (serialization: SerializationException) {
            throw CorruptionException("Unable to read TestData", serialization)
        }

    override suspend fun writeTo(
        t: TestData,
        output: OutputStream,
    ) {
        output.write(
            Json.encodeToString(t).encodeToByteArray(),
        )
    }
}

val Context.dataStore: DataStore<TestData> by dataStore(
    fileName = "testData.json",
    serializer = TestDataSerializer,
)
