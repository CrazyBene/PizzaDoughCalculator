package io.github.crazybene.pizzadoughcalculator.data

import okio.Path.Companion.toPath
import kotlin.test.Test
import kotlin.test.assertEquals

class AppDataDirectoryTest {
    @Test
    fun `windows uses APPDATA`() {
        assertEquals(
            "C:/Users/me/AppData/Roaming/PizzaDoughCalculator".toPath(),
            appDataDirectory(
                osName = "Windows 11",
                home = "C:/Users/me",
                environment = mapOf("APPDATA" to "C:/Users/me/AppData/Roaming")::get,
            ),
        )
    }

    @Test
    fun `windows without APPDATA falls back to the roaming folder in home`() {
        assertEquals(
            "C:/Users/me/AppData/Roaming/PizzaDoughCalculator".toPath(),
            appDataDirectory(osName = "Windows 11", home = "C:/Users/me", environment = { null }),
        )
    }

    @Test
    fun `linux uses XDG_DATA_HOME`() {
        assertEquals(
            "/data/me/PizzaDoughCalculator".toPath(),
            appDataDirectory(
                osName = "Linux",
                home = "/home/me",
                environment = mapOf("XDG_DATA_HOME" to "/data/me")::get,
            ),
        )
    }

    @Test
    fun `linux without XDG_DATA_HOME uses local share in home`() {
        assertEquals(
            "/home/me/.local/share/PizzaDoughCalculator".toPath(),
            appDataDirectory(osName = "Linux", home = "/home/me", environment = { null }),
        )
    }

    @Test
    fun `empty or relative XDG_DATA_HOME is ignored`() {
        for (value in listOf("", "data")) {
            assertEquals(
                "/home/me/.local/share/PizzaDoughCalculator".toPath(),
                appDataDirectory(
                    osName = "Linux",
                    home = "/home/me",
                    environment = mapOf("XDG_DATA_HOME" to value)::get,
                ),
            )
        }
    }

    @Test
    fun `empty APPDATA is ignored`() {
        assertEquals(
            "C:/Users/me/AppData/Roaming/PizzaDoughCalculator".toPath(),
            appDataDirectory(
                osName = "Windows 11",
                home = "C:/Users/me",
                environment = mapOf("APPDATA" to "")::get,
            ),
        )
    }
}
