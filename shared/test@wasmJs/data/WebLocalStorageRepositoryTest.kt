package io.github.crazybene.pizzadoughcalculator.data

import androidx.datastore.core.okio.WebLocalStorage
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorInput
import io.github.crazybene.pizzadoughcalculator.domain.DoughBalls
import io.github.crazybene.pizzadoughcalculator.domain.grams
import kotlin.io.encoding.Base64
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest

class WebLocalStorageRepositoryTest {
    private val key = "calculator-input-test.json"

    @BeforeTest
    @AfterTest
    fun clearStorage() {
        removeLocalStorageItem(key)
    }

    private fun TestScope.repository() =
        DataStoreCalculatorInputRepository(
            WebLocalStorage(CalculatorInputSerializer, name = key),
            backgroundScope,
        )

    @Test
    fun `without a stored item the input is the default`() = runTest {
        assertEquals(CalculatorInput(), repository().input.first())
    }

    @Test
    fun `saved input is in local storage`() = runTest {
        val input = CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 4))

        val repository = repository()

        repository.save(input)
        repository.flush()

        // DataStore keeps the bytes Base64-encoded, because localStorage only holds text.
        val stored = assertNotNull(localStorageItem(key))
        assertEquals(input, CalculatorInputJson.decode(Base64.decode(stored).decodeToString()))
    }

    @Test
    fun `a stored item is read back`() = runTest {
        val input = CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 4))
        val json = CalculatorInputJson.encode(input)
        setLocalStorageItem(key, Base64.encode(json.encodeToByteArray()))

        assertEquals(input, repository().input.first())
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun localStorageItem(key: String): String = js("localStorage.getItem(key)")

@OptIn(ExperimentalWasmJsInterop::class)
private fun setLocalStorageItem(key: String, value: String): Unit =
    js("localStorage.setItem(key, value)")

@OptIn(ExperimentalWasmJsInterop::class)
private fun removeLocalStorageItem(key: String): Unit = js("localStorage.removeItem(key)")
