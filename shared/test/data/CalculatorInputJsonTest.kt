package io.github.crazybene.pizzadoughcalculator.data

import io.github.crazybene.pizzadoughcalculator.domain.CalculatorInput
import io.github.crazybene.pizzadoughcalculator.domain.CustomSize
import io.github.crazybene.pizzadoughcalculator.domain.DoughBalls
import io.github.crazybene.pizzadoughcalculator.domain.Ratio
import io.github.crazybene.pizzadoughcalculator.domain.Ratios
import io.github.crazybene.pizzadoughcalculator.domain.Weight
import io.github.crazybene.pizzadoughcalculator.domain.grams
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CalculatorInputJsonTest {
    private val storedInput =
        CalculatorInput(
            normalSize = DoughBalls(weight = 180.grams, amount = 4),
            bigSize = DoughBalls(weight = 200.grams, amount = 2),
            smallSheetSize = DoughBalls(weight = 250.grams, amount = 1),
            customSizes =
                listOf(
                    CustomSize(id = 0, DoughBalls(weight = Weight(300_500), amount = 1)),
                    CustomSize(id = 3, DoughBalls()),
                ),
            ratios = Ratios(water = Ratio(65_00), oil = Ratio(0)),
        )

    private val storedJson =
        """
        {
          "normalSize": { "weight": 180000, "amount": 4 },
          "bigSize": { "weight": 200000, "amount": 2 },
          "smallSheetSize": { "weight": 250000, "amount": 1 },
          "customSizes": [
            { "id": 0, "balls": { "weight": 300500, "amount": 1 } },
            { "id": 3, "balls": { "weight": 0, "amount": 0 } }
          ],
          "ratios": { "water": 6500, "salt": 200, "yeast": 76, "oil": 0, "sugar": 100 }
        }
        """
            .trimIndent()

    @Test
    fun `default input round-trips`() {
        val input = CalculatorInput()

        assertEquals(input, CalculatorInputJson.decode(CalculatorInputJson.encode(input)))
    }

    @Test
    fun `input with custom sizes and ratios round-trips`() {
        assertEquals(
            storedInput,
            CalculatorInputJson.decode(CalculatorInputJson.encode(storedInput)),
        )
    }

    @Test
    fun `decodes the stored format`() {
        assertEquals(storedInput, CalculatorInputJson.decode(storedJson))
    }

    @Test
    fun `encodes the stored format`() {
        assertEquals(
            Json.parseToJsonElement(storedJson),
            Json.parseToJsonElement(CalculatorInputJson.encode(storedInput)),
        )
    }

    @Test
    fun `rejects invalid json`() {
        assertFailsWith<IllegalArgumentException> { CalculatorInputJson.decode("{not json") }
    }

    @Test
    fun `missing fields get their default`() {
        assertEquals(
            CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 3)),
            CalculatorInputJson.decode(
                """
                {
                  "normalSize": { "weight": 180000, "amount": 3 }
                }
                """,
            ),
        )
    }

    @Test
    fun `unknown fields are skipped`() {
        assertEquals(
            CalculatorInput(),
            CalculatorInputJson.decode(
                """
                {
                  "removedSetting": true
                }
                """,
            ),
        )
    }

    @Test
    fun `rejects values the domain doesn't allow`() {
        assertFailsWith<IllegalArgumentException> {
            CalculatorInputJson.decode(
                """
                {
                  "normalSize": { "weight": 180000, "amount": -1 }
                }
                """,
            )
        }
    }

    @Test
    fun `rejects duplicate custom size ids`() {
        assertFailsWith<IllegalArgumentException> {
            CalculatorInputJson.decode(
                """
                {
                  "customSizes": [
                    { "id": 0, "balls": { "weight": 100000, "amount": 1 } },
                    { "id": 0, "balls": { "weight": 200000, "amount": 1 } }
                  ]
                }
                """,
            )
        }
    }
}
