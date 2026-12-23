package io.github.crazybene.pizzadoughcalculator.data

import androidx.datastore.core.okio.WebLocalStorage
import kotlin.time.Duration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

/**
 * Saves to the browser's `localStorage`, kept per site until the user clears it. Create only one
 * per page, e.g. in `main`.
 *
 * Saves without a delay: a closed tab gives no chance to write a waiting change, and `localStorage`
 * writes are cheap.
 */
fun calculatorInputRepository(): CalculatorInputRepository =
    DataStoreCalculatorInputRepository(
        storage =
            WebLocalStorage(
                serializer = CalculatorInputSerializer,
                name = CalculatorInputSerializer.FILE_NAME,
            ),
        scope = CoroutineScope(SupervisorJob()),
        saveDelay = Duration.ZERO,
    )
