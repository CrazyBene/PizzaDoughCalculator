package io.github.crazybene.pizzadoughcalculator.presentation.components

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import io.github.crazybene.pizzadoughcalculator.domain.Ratio
import io.github.crazybene.pizzadoughcalculator.presentation.format.PercentFormat
import kotlin.test.Test
import kotlin.test.assertEquals

class NumberFieldTest {
    private val format = PercentFormat(decimalSeparator = ',')

    @Test
    fun `shows the text of its state`() = runComposeUiTest {
        showNumberField(TextFieldState("57,5"))

        onNodeWithTag("field").assertTextEquals("57,5", "%", includeEditableText = true)
    }

    @Test
    fun `valid input is passed on as a value`() = runComposeUiTest {
        val values = showNumberField(TextFieldState("0"))

        onNodeWithTag("field").performTextReplacement("65,5")
        waitForIdle()

        assertEquals(Ratio(65_50), values.last())
    }

    @Test
    fun `invalid keystrokes are rejected`() = runComposeUiTest {
        val values = showNumberField(TextFieldState("5"))

        onNodeWithTag("field").performTextInput("x")
        onNodeWithTag("field").performTextReplacement("0,765")
        waitForIdle()

        onNodeWithTag("field").assertTextEquals("5", "%", includeEditableText = true)
        assertEquals(listOf(Ratio(5_00)), values)
    }

    @Test
    fun `partial input stays while typing`() = runComposeUiTest {
        val values = showNumberField(TextFieldState("0"))

        onNodeWithTag("field").performTextReplacement("57,")
        waitForIdle()

        onNodeWithTag("field").assertTextEquals("57,", "%", includeEditableText = true)
        assertEquals(Ratio(57_00), values.last())
    }

    @Test
    fun `text set from outside is passed on like typing`() = runComposeUiTest {
        val state = TextFieldState("65")
        val values = showNumberField(state)

        state.setTextAndPlaceCursorAtEnd("57")
        waitForIdle()

        onNodeWithTag("field").assertTextEquals("57", "%", includeEditableText = true)
        assertEquals(Ratio(57_00), values.last())
    }

    /** Shows a field on [state] and returns every value it passes on. */
    private fun ComposeUiTest.showNumberField(state: TextFieldState): List<Ratio> {
        val values = mutableListOf<Ratio>()
        setContent {
            NumberField(
                state = state,
                format = format,
                onValueChange = { values += it },
                suffix = "%",
                modifier = Modifier.testTag("field"),
            )
        }
        return values
    }
}
