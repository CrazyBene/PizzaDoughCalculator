package io.github.crazybene.pizzadoughcalculator.data

import android.content.Context
import androidx.datastore.core.okio.OkioStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okio.FileSystem
import okio.Path.Companion.toOkioPath

/**
 * Saves to the app's private storage, next to where the old app kept its DataStore files. Create
 * only one per process, e.g. in the `Application` class.
 */
fun calculatorInputRepository(context: Context): CalculatorInputRepository =
    DataStoreCalculatorInputRepository(
        storage =
            OkioStorage(
                fileSystem = FileSystem.SYSTEM,
                serializer = CalculatorInputSerializer,
                producePath = {
                    context.filesDir
                        .resolve("datastore/${CalculatorInputSerializer.FILE_NAME}")
                        .toOkioPath()
                },
            ),
        scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
    )
