package io.github.crazybene.pizzadoughcalculator.presentation.calculator

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import io.github.crazybene.pizzadoughcalculator.domain.Ratio
import io.github.crazybene.pizzadoughcalculator.domain.Ratios
import io.github.crazybene.pizzadoughcalculator.presentation.setContentAndLoadResources
import kotlin.test.Test
import kotlin.test.assertEquals

class RatioSettingsTest {
    @Test
    fun `shows no hint or reset at the defaults`() = runComposeUiTest {
        showRatioSettings(Ratios()) {}

        onNodeWithText("Water ratio").assertExists()
        onNodeWithText("Default: 57 %").assertDoesNotExist()
        onNodeWithContentDescription("Reset to default").assertDoesNotExist()
    }

    @Test
    fun `shows the default as hint when a ratio differs`() = runComposeUiTest {
        showRatioSettings(Ratios(water = Ratio(65_00))) {}

        onNodeWithText("Default: 57 %").assertExists()
    }

    @Test
    fun `reset puts the default back`() = runComposeUiTest {
        var changed: Ratios? = null
        showRatioSettings(Ratios(water = Ratio(65_00), salt = Ratio(3_00))) { changed = it }

        onAllNodesWithContentDescription("Reset to default")[0].performClick()

        assertEquals(Ratios(salt = Ratio(3_00)), changed)
    }

    private suspend fun ComposeUiTest.showRatioSettings(
        ratios: Ratios,
        onRatiosChange: (Ratios) -> Unit,
    ) = setContentAndLoadResources { RatioSettings(ratios, onRatiosChange) }
}
