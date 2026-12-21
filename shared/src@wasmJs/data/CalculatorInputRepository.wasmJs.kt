package io.github.crazybene.pizzadoughcalculator.data

import androidx.datastore.core.okio.WebLocalStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

/**
 * Saves to the browser's `localStorage`, kept per site until the user clears it. Create only one
 * per page, e.g. in `main`.
 */
fun calculatorInputRepository(): CalculatorInputRepository =
    DataStoreCalculatorInputRepository(
        storage =
            WebLocalStorage(
                serializer = CalculatorInputSerializer,
                name = CalculatorInputSerializer.FILE_NAME,
            ),
        scope = CoroutineScope(SupervisorJob()),
    )
