package io.github.crazybene.pizzadoughcalculator.data

import androidx.datastore.core.okio.OkioStorage
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorInput
import io.github.crazybene.pizzadoughcalculator.domain.DoughBalls
import io.github.crazybene.pizzadoughcalculator.domain.grams
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import okio.Path.Companion.toPath
import okio.fakefilesystem.FakeFileSystem

@OptIn(ExperimentalCoroutinesApi::class)
class DataStoreCalculatorInputRepositoryTest {
    private val fileSystem = FakeFileSystem()
    private val path = "/data/${CalculatorInputSerializer.FILE_NAME}".toPath()

    /** Lives in the test's background scope, so the file is released when the test ends. */
    private fun TestScope.repository() =
        DataStoreCalculatorInputRepository(
            OkioStorage(fileSystem, CalculatorInputSerializer, producePath = { path }),
            backgroundScope,
        )

    private fun storedInput(): CalculatorInput =
        CalculatorInputJson.decode(fileSystem.read(path) { readUtf8() })

    @Test
    fun `without a file the input is the default`() = runTest {
        assertEquals(CalculatorInput(), repository().input.first())
    }

    @Test
    fun `saved input is read back`() = runTest {
        val input = CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 4))
        val repository = repository()

        repository.save(input)
        repository.flush()

        assertEquals(input, repository.input.first())
    }

    @Test
    fun `saved input is written to the file`() = runTest {
        val input = CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 4))

        val repository = repository()

        repository.save(input)
        repository.flush()

        assertEquals(input, storedInput())
    }

    @Test
    fun `a save is written after the delay`() = runTest {
        val input = CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 4))
        val repository = repository()

        repository.save(input)
        advanceTimeBy(399.milliseconds)
        assertFalse(fileSystem.exists(path))
        advanceTimeBy(2.milliseconds)

        assertEquals(input, storedInput())
    }

    @Test
    fun `quick saves are written once, with the last one`() = runTest {
        val repository = repository()

        repository.save(CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 1)))
        advanceTimeBy(300.milliseconds)
        repository.save(CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 2)))
        advanceTimeBy(300.milliseconds)
        assertFalse(fileSystem.exists(path))
        advanceTimeBy(101.milliseconds)

        assertEquals(
            CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 2)),
            storedInput(),
        )
    }

    @Test
    fun `flush writes a waiting save without the delay`() = runTest {
        val input = CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 4))
        val repository = repository()

        repository.save(input)
        repository.flush()

        assertEquals(input, storedInput())
    }

    @Test
    fun `flush without a waiting save writes nothing`() = runTest {
        repository().flush()

        assertFalse(fileSystem.exists(path))
    }

    @Test
    fun `unreadable file is replaced with the default input`() = runTest {
        fileSystem.createDirectories(path.parent!!)
        fileSystem.write(path) { writeUtf8("{not json") }

        assertEquals(CalculatorInput(), repository().input.first())
    }
}
