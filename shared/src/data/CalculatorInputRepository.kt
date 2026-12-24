package io.github.crazybene.pizzadoughcalculator.data

import androidx.datastore.core.DataStore
import androidx.datastore.core.Storage
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorInput
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okio.IOException

interface CalculatorInputRepository {
    val input: Flow<CalculatorInput>

    fun save(input: CalculatorInput)

    suspend fun flush()
}

/**
 * Keeps the input in a DataStore on [storage]. Create only one per storage: two DataStores on the
 * same file break each other.
 *
 * DataStore reads and writes in [scope] and holds the file until the scope is canceled, so pass an
 * app-wide scope (not `viewModelScope`).
 *
 * A file that can't be read is replaced with the default input instead of crashing the app.
 */
internal class DataStoreCalculatorInputRepository(
    storage: Storage<CalculatorInput>,
    private val scope: CoroutineScope,
    private val saveDelay: Duration = 400.milliseconds,
) : CalculatorInputRepository {
    private val dataStore =
        DataStore.Builder(storage, scope.coroutineContext)
            .setCorruptionHandler(
                ReplaceFileCorruptionHandler { CalculatorInputSerializer.defaultValue },
            )
            .build()

    private val waiting = MutableStateFlow<CalculatorInput?>(null)
    private val writeLock = Mutex()

    init {
        scope.launch {
            waiting.filterNotNull().collectLatest {
                delay(saveDelay)
                writeWaiting()
            }
        }
    }

    override val input: Flow<CalculatorInput> =
        dataStore.data.catch {
            if (it !is IOException) throw it
            emit(CalculatorInputSerializer.defaultValue)
        }

    override fun save(input: CalculatorInput) {
        waiting.value = input
    }

    override suspend fun flush() {
        scope.launch { writeWaiting() }.join()
    }

    private suspend fun writeWaiting() {
        writeLock.withLock {
            val input = waiting.value ?: return
            try {
                dataStore.updateData { input }
            } catch (e: IOException) {
                return
            }
            waiting.compareAndSet(expect = input, update = null)
        }
    }
}
