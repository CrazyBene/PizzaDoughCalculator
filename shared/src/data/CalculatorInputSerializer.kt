package io.github.crazybene.pizzadoughcalculator.data

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.okio.OkioSerializer
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorInput
import okio.BufferedSink
import okio.BufferedSource

/** Reads and writes [CalculatorInput] for DataStore. An empty file is the default input. */
object CalculatorInputSerializer : OkioSerializer<CalculatorInput> {
    const val FILE_NAME = "calculator-input.json"

    override val defaultValue = CalculatorInput()

    override suspend fun readFrom(source: BufferedSource): CalculatorInput {
        val text = source.readUtf8()
        if (text.isEmpty()) return defaultValue
        return try {
            CalculatorInputJson.decode(text)
        } catch (e: IllegalArgumentException) {
            throw CorruptionException("Cannot read $FILE_NAME", e)
        }
    }

    override suspend fun writeTo(t: CalculatorInput, sink: BufferedSink) {
        sink.writeUtf8(CalculatorInputJson.encode(t))
        sink.flush()
    }
}
