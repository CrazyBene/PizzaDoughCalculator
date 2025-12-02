package io.github.crazybene.pizzadoughcalculator.data

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TestDataRepository(
    val dataStore: DataStore<TestData>,
) {
    fun counterFlow(): Flow<Int> =
        dataStore.data.map { testData ->
            testData.counter
        }

    suspend fun incrementCounter() {
        dataStore.updateData { testData ->
            testData.copy(counter = testData.counter + 1)
        }
    }
}
