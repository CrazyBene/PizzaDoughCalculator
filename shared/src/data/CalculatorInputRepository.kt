package io.github.crazybene.pizzadoughcalculator.data

import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Storage
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorInput
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow

interface CalculatorInputRepository {
    val input: Flow<CalculatorInput>

    suspend fun save(input: CalculatorInput)
}

/**
 * Keeps the input in a DataStore on [storage]. Create only one per storage: two DataStores on the
 * same file break each other.
 *
 * DataStore reads and writes in [scope] and holds the file until the scope is cancelled, so pass an
 * app-wide scope (not `viewModelScope`).
 *
 * A file that can't be read is replaced with the default input instead of crashing the app.
 */
internal class DataStoreCalculatorInputRepository(
    storage: Storage<CalculatorInput>,
    scope: CoroutineScope,
) : CalculatorInputRepository {
    private val dataStore =
        DataStoreFactory.create(
            storage = storage,
            corruptionHandler = ReplaceFileCorruptionHandler { CalculatorInput() },
            scope = scope,
        )

    override val input: Flow<CalculatorInput> = dataStore.data

    override suspend fun save(input: CalculatorInput) {
        dataStore.updateData { input }
    }
}
