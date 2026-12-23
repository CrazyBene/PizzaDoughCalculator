package io.github.crazybene.pizzadoughcalculator.data

import androidx.datastore.core.okio.OkioStorage
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorInput
import io.github.crazybene.pizzadoughcalculator.domain.DoughBalls
import io.github.crazybene.pizzadoughcalculator.domain.grams
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import okio.FileHandle
import okio.FileSystem
import okio.ForwardingFileSystem
import okio.IOException
import okio.Path
import okio.Path.Companion.toPath
import okio.Source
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
    fun `without a delay a save is written at once`() = runTest {
        val input = CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 4))
        val repository =
            DataStoreCalculatorInputRepository(
                OkioStorage(fileSystem, CalculatorInputSerializer, producePath = { path }),
                backgroundScope,
                saveDelay = Duration.ZERO,
            )

        repository.save(input)
        runCurrent()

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

    @Test
    fun `a failed write doesn't crash and is retried with the next flush`() = runTest {
        val disk = BrokenFileSystem(fileSystem)
        val repository =
            DataStoreCalculatorInputRepository(
                OkioStorage(disk, CalculatorInputSerializer, producePath = { path }),
                backgroundScope,
            )
        val input = CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 4))

        disk.broken = true
        repository.save(input)
        advanceTimeBy(401.milliseconds)
        repository.flush()
        disk.broken = false
        repository.flush()

        assertEquals(input, storedInput())
    }

    @Test
    fun `an unreadable file gives the default input instead of failing`() = runTest {
        val disk = BrokenFileSystem(fileSystem)
        val repository =
            DataStoreCalculatorInputRepository(
                OkioStorage(disk, CalculatorInputSerializer, producePath = { path }),
                backgroundScope,
            )
        fileSystem.createDirectories(path.parent!!)
        fileSystem.write(path) { writeUtf8("{}") }

        disk.broken = true

        assertEquals(CalculatorInput(), repository.input.first())
    }

    /** Fails every read and write while [broken], like a full disk or a folder without access. */
    private class BrokenFileSystem(delegate: FileSystem) : ForwardingFileSystem(delegate) {
        var broken = false

        override fun source(file: Path): Source {
            if (broken) throw IOException("No access")
            return super.source(file)
        }

        override fun openReadOnly(file: Path): FileHandle {
            if (broken) throw IOException("No access")
            return super.openReadOnly(file)
        }

        override fun openReadWrite(
            file: Path,
            mustCreate: Boolean,
            mustExist: Boolean,
        ): FileHandle {
            if (broken) throw IOException("Disk full")
            return super.openReadWrite(file, mustCreate, mustExist)
        }
    }
}
