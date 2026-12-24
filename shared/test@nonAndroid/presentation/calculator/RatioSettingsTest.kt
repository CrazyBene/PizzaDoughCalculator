package io.github.crazybene.pizzadoughcalculator.presentation.calculator

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import io.github.crazybene.pizzadoughcalculator.domain.Ratio
import io.github.crazybene.pizzadoughcalculator.domain.Ratios
import io.github.crazybene.pizzadoughcalculator.presentation.setContentAndLoadResources
import io.github.crazybene.pizzadoughcalculator.resources.Res
import io.github.crazybene.pizzadoughcalculator.resources.default_ratio_hint
import io.github.crazybene.pizzadoughcalculator.resources.reset_to_default
import io.github.crazybene.pizzadoughcalculator.resources.water_ratio
import kotlin.test.Test
import kotlin.test.assertEquals
import org.jetbrains.compose.resources.getString

class RatioSettingsTest {
    @Test
    fun `shows no hint or reset at the defaults`() = runComposeUiTest {
        showRatioSettings(Ratios()) {}

        onNodeWithText(getString(Res.string.water_ratio)).assertExists()
        onNodeWithText(getString(Res.string.default_ratio_hint, "57")).assertDoesNotExist()
        onNodeWithContentDescription(getString(Res.string.reset_to_default)).assertDoesNotExist()
    }

    @Test
    fun `shows the default as hint when a ratio differs`() = runComposeUiTest {
        showRatioSettings(Ratios(water = Ratio(65_00))) {}

        onNodeWithText(getString(Res.string.default_ratio_hint, "57")).assertExists()
    }

    @Test
    fun `reset puts the default back`() = runComposeUiTest {
        var changed: Ratios? = null
        showRatioSettings(Ratios(water = Ratio(65_00), salt = Ratio(3_00))) { changed = it }

        onAllNodesWithContentDescription(getString(Res.string.reset_to_default))[0].performClick()
        waitForIdle()

        assertEquals(Ratios(salt = Ratio(3_00)), changed)
        waterField().assertTextContains("57")
    }

    @Test
    fun `ratios that arrive late don't undo newer typing`() = runComposeUiTest {
        var ratios by mutableStateOf(Ratios())
        // The owner applies changes later, like on a slow frame.
        showRatioSettings({ ratios }) {}

        waterField().performTextReplacement("1")
        waterField().performTextInput("2")
        waitForIdle()
        ratios = Ratios(water = Ratio(1_00))
        waitForIdle()

        waterField().assertTextContains("12")
    }

    private fun ComposeUiTest.waterField() = onAllNodes(hasSetTextAction())[0]

    private suspend fun ComposeUiTest.showRatioSettings(
        ratios: Ratios,
        onRatiosChange: (Ratios) -> Unit,
    ) = showRatioSettings({ ratios }, onRatiosChange)

    private suspend fun ComposeUiTest.showRatioSettings(
        ratios: () -> Ratios,
        onRatiosChange: (Ratios) -> Unit,
    ) = setContentAndLoadResources { RatioSettings(ratios(), onRatiosChange) }
}
