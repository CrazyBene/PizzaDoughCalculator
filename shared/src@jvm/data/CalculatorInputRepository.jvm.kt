package io.github.crazybene.pizzadoughcalculator.data

import androidx.datastore.core.okio.OkioStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath

/**
 * Saves to the user's app data folder: `%APPDATA%` on Windows, `~/.local/share` on Linux. Create
 * only one per process, e.g. in `main`.
 */
fun calculatorInputRepository(): CalculatorInputRepository =
    DataStoreCalculatorInputRepository(
        storage =
            OkioStorage(
                fileSystem = FileSystem.SYSTEM,
                serializer = CalculatorInputSerializer,
                producePath = {
                    appDataDirectory(
                        osName = System.getProperty("os.name"),
                        home = System.getProperty("user.home"),
                        environment = System::getenv,
                    ) / CalculatorInputSerializer.FILE_NAME
                },
            ),
        scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
    )

internal fun appDataDirectory(
    osName: String,
    home: String,
    environment: (String) -> String?,
): Path {
    val dataHome =
        if (osName.startsWith("Windows")) {
            environment("APPDATA") ?: "$home/AppData/Roaming"
        } else {
            environment("XDG_DATA_HOME") ?: "$home/.local/share"
        }
    return dataHome.toPath() / "PizzaDoughCalculator"
}
