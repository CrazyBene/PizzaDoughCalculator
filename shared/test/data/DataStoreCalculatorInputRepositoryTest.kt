package io.github.crazybene.pizzadoughcalculator.data

import androidx.datastore.core.okio.OkioStorage
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorInput
import io.github.crazybene.pizzadoughcalculator.domain.DoughBalls
import io.github.crazybene.pizzadoughcalculator.domain.grams
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import okio.Path.Companion.toPath
import okio.fakefilesystem.FakeFileSystem
import kotlin.test.Test
import kotlin.test.assertEquals

class DataStoreCalculatorInputRepositoryTest {
    private val fileSystem = FakeFileSystem()
    private val path = "/data/${CalculatorInputSerializer.FILE_NAME}".toPath()

    /** Lives in the test's background scope, so the file is released when the test ends. */
    private fun TestScope.repository() =
        DataStoreCalculatorInputRepository(
            OkioStorage(fileSystem, CalculatorInputSerializer, producePath = { path }),
            backgroundScope,
        )

    @Test
    fun `without a file the input is the default`() = runTest {
        assertEquals(CalculatorInput(), repository().input.first())
    }

    @Test
    fun `saved input is read back`() = runTest {
        val input = CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 4))
        val repository = repository()

        repository.save(input)

        assertEquals(input, repository.input.first())
    }

    @Test
    fun `saved input is written to the file`() = runTest {
        val input = CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 4))

        repository().save(input)

        assertEquals(input, CalculatorInputJson.decode(fileSystem.read(path) { readUtf8() }))
    }

    @Test
    fun `unreadable file is replaced with the default input`() = runTest {
        fileSystem.createDirectories(path.parent!!)
        fileSystem.write(path) { writeUtf8("{not json") }

        assertEquals(CalculatorInput(), repository().input.first())
    }
}
