package io.github.crazybene.pizzadoughcalculator.data

import androidx.datastore.core.CorruptionException
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorInput
import io.github.crazybene.pizzadoughcalculator.domain.DoughBalls
import io.github.crazybene.pizzadoughcalculator.domain.grams
import kotlinx.coroutines.test.runTest
import okio.Buffer
import okio.Sink
import okio.buffer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CalculatorInputSerializerTest {
    @Test
    fun `written input can be read back`() = runTest {
        val input = CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 4))
        val buffer = Buffer()

        CalculatorInputSerializer.writeTo(input, buffer)

        assertEquals(input, CalculatorInputSerializer.readFrom(buffer))
    }

    @Test
    fun `written input reaches the file without waiting for DataStore to flush`() = runTest {
        val input = CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 4))
        val file = Buffer()

        CalculatorInputSerializer.writeTo(input, (file as Sink).buffer())

        assertEquals(input, CalculatorInputSerializer.readFrom(file))
    }

    @Test
    fun `empty file is the default input`() = runTest {
        assertEquals(CalculatorInput(), CalculatorInputSerializer.readFrom(Buffer()))
    }

    @Test
    fun `unreadable file is reported as corruption`() = runTest {
        assertFailsWith<CorruptionException> {
            CalculatorInputSerializer.readFrom(Buffer().writeUtf8("{not json"))
        }
    }
}
