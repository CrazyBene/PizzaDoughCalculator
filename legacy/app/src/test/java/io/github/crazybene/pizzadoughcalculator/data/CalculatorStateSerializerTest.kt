package io.github.crazybene.pizzadoughcalculator.data

import androidx.datastore.core.CorruptionException
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorState
import io.github.crazybene.pizzadoughcalculator.domain.Dough
import io.github.crazybene.pizzadoughcalculator.domain.MixingRatioSettings
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.math.BigDecimal

class CalculatorStateSerializerTest {
    private val customState =
        CalculatorState(
            normalSize = Dough(weight = 180, amount = 4),
            bigSize = Dough(weight = 200, amount = 2),
            smallSheetSize = Dough(weight = 250, amount = 1),
            doughRows = listOf(Dough(weight = 300, amount = 1), Dough(weight = 0, amount = 0)),
            mixingRatioSettings =
                MixingRatioSettings(
                    waterRatio = BigDecimal("0.65"),
                    yeastRatio = BigDecimal("0.0076"),
                    oilRatio = BigDecimal("0"),
                ),
        )

    private val storedJson =
        """
        {
          "normalSize": {"weight": 180, "amount": 4},
          "bigSize": {"weight": 200, "amount": 2},
          "smallSheetSize": {"weight": 250, "amount": 1},
          "doughRows": [{"weight": 300, "amount": 1}, {"weight": 0, "amount": 0}],
          "mixingRatioSettings": {
            "flourRatio": "1.0",
            "waterRatio": "0.65",
            "saltRatio": "0.02",
            "yeastRatio": "0.0076",
            "oilRatio": "0",
            "sugarRatio": "0.01"
          }
        }
        """.trimIndent()

    @Test
    fun `write then read returns the same state`() {
        assertEquals(customState, read(write(customState)))
    }

    @Test
    fun `default state round-trips`() {
        assertEquals(CalculatorState(), read(write(CalculatorState())))
    }

    @Test
    fun `reads the stored file format`() {
        assertEquals(customState, read(storedJson))
    }

    @Test
    fun `writes defaults and BigDecimals as plain strings`() {
        val json = Json.parseToJsonElement(write(CalculatorState())).jsonObject
        val ratios = json.getValue("mixingRatioSettings").jsonObject

        assertEquals(
            setOf("normalSize", "bigSize", "smallSheetSize", "doughRows", "mixingRatioSettings"),
            json.keys,
        )
        assertEquals("180", (json.getValue("normalSize") as JsonObject).getValue("weight").jsonPrimitive.content)
        assertEquals("0.0076", ratios.getValue("yeastRatio").jsonPrimitive.content)
        assertEquals(true, ratios.getValue("yeastRatio").jsonPrimitive.isString)
    }

    @Test
    fun `missing fields fall back to defaults`() {
        assertEquals(
            CalculatorState(normalSize = Dough(weight = 180, amount = 3)),
            read("""{"normalSize": {"weight": 180, "amount": 3}}"""),
        )
    }

    @Test
    fun `empty file reads as default state`() {
        assertEquals(CalculatorState(), read(""))
    }

    @Test
    fun `invalid json is reported as corruption`() {
        assertThrows(CorruptionException::class.java) { read("{not json") }
    }

    @Test
    fun `BigDecimal serializer keeps exact value and scale`() {
        val values = listOf("0.0076", "1.0", "0", "0.57", "12345.6789")
        for (value in values) {
            val encoded = Json.encodeToString(BigDecimalSerializer, BigDecimal(value))
            assertEquals("\"$value\"", encoded)
            assertEquals(BigDecimal(value), Json.decodeFromString(BigDecimalSerializer, encoded))
        }
    }

    private fun write(state: CalculatorState): String {
        val output = ByteArrayOutputStream()
        runBlocking { CalculatorStateSerializer.writeTo(state, output) }
        return output.toByteArray().decodeToString()
    }

    private fun read(json: String): CalculatorState =
        runBlocking { CalculatorStateSerializer.readFrom(ByteArrayInputStream(json.encodeToByteArray())) }
}
