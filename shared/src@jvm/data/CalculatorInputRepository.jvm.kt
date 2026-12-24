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
    fun absolute(name: String): Path? = environment(name)?.toPath()?.takeIf { it.isAbsolute }
    val dataHome =
        if (osName.startsWith("Windows")) {
            absolute("APPDATA") ?: "$home/AppData/Roaming".toPath()
        } else {
            absolute("XDG_DATA_HOME") ?: "$home/.local/share".toPath()
        }
    return dataHome / "PizzaDoughCalculator"
}
