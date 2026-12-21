package io.github.crazybene.pizzadoughcalculator.data

import io.github.crazybene.pizzadoughcalculator.domain.CalculatorInput
import kotlinx.serialization.json.Json

/**
 * The saved file format of [CalculatorInput].
 *
 * Fields missing from a file get their default, and unknown fields are skipped, so files keep
 * loading after a field is added or removed. Renaming a property changes the format: keep the old
 * name with `@SerialName`.
 */
object CalculatorInputJson {
    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    fun encode(input: CalculatorInput): String =
        json.encodeToString(CalculatorInput.serializer(), input)

    /** @throws IllegalArgumentException if [text] isn't valid JSON or not a valid input. */
    fun decode(text: String): CalculatorInput =
        json.decodeFromString(CalculatorInput.serializer(), text)
}
