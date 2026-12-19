package io.github.crazybene.pizzadoughcalculator.data

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorState
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

class CalculatorStateRepository(
    private val context: Context,
) {
    private val Context.dataStore: DataStore<CalculatorState> by dataStore(
        fileName = "calculator-state.json",
        serializer = CalculatorStateSerializer,
    )

    val calculatorState: Flow<CalculatorState> = context.dataStore.data

    suspend fun save(calculatorState: CalculatorState) {
        context.dataStore.updateData {
            calculatorState
        }
    }
}

internal object CalculatorStateSerializer : Serializer<CalculatorState> {
    override val defaultValue: CalculatorState = CalculatorState()

    private val json = Json { encodeDefaults = true }

    override suspend fun readFrom(input: InputStream): CalculatorState {
        try {
            val jsonString = input.readBytes().decodeToString()
            if (jsonString.isEmpty()) {
                return defaultValue
            }
            return json.decodeFromString(CalculatorState.serializer(), jsonString)
        } catch (e: SerializationException) {
            throw CorruptionException("Cannot read json.", e)
        }
    }

    override suspend fun writeTo(
        t: CalculatorState,
        output: OutputStream,
    ) {
        output.write(
            json.encodeToString(CalculatorState.serializer(), t).encodeToByteArray(),
        )
    }
}
