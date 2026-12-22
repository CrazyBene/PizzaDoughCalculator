package io.github.crazybene.pizzadoughcalculator.presentation.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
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
    fun `shows the value formatted`() = runComposeUiTest {
        setContent {
            NumberField(
                value = Ratio(57_50),
                format = format,
                onValueChange = {},
                suffix = "%",
                modifier = Modifier.testTag("field"),
            )
        }

        onNodeWithTag("field").assertTextEquals("57,5", "%", includeEditableText = true)
    }

    @Test
    fun `valid input is passed on as a value`() = runComposeUiTest {
        var value by mutableStateOf(Ratio(0))
        setContent {
            NumberField(
                value = value,
                format = format,
                onValueChange = { value = it },
                suffix = "%",
                modifier = Modifier.testTag("field"),
            )
        }

        onNodeWithTag("field").performTextReplacement("65,5")
        waitForIdle()

        assertEquals(Ratio(65_50), value)
    }

    @Test
    fun `invalid keystrokes are rejected`() = runComposeUiTest {
        var value by mutableStateOf(Ratio(5_00))
        setContent {
            NumberField(
                value = value,
                format = format,
                onValueChange = { value = it },
                suffix = "%",
                modifier = Modifier.testTag("field"),
            )
        }

        onNodeWithTag("field").performTextInput("x")
        onNodeWithTag("field").performTextReplacement("0,765")
        waitForIdle()

        onNodeWithTag("field").assertTextEquals("5", "%", includeEditableText = true)
        assertEquals(Ratio(5_00), value)
    }

    @Test
    fun `partial input stays while typing`() = runComposeUiTest {
        var value by mutableStateOf(Ratio(0))
        setContent {
            NumberField(
                value = value,
                format = format,
                onValueChange = { value = it },
                suffix = "%",
                modifier = Modifier.testTag("field"),
            )
        }

        onNodeWithTag("field").performTextReplacement("57,")
        waitForIdle()

        onNodeWithTag("field").assertTextEquals("57,", "%", includeEditableText = true)
        assertEquals(Ratio(57_00), value)
    }

    @Test
    fun `a value from outside replaces the text`() = runComposeUiTest {
        var value by mutableStateOf(Ratio(0))
        setContent {
            NumberField(
                value = value,
                format = format,
                onValueChange = { value = it },
                suffix = "%",
                modifier = Modifier.testTag("field"),
            )
        }

        onNodeWithTag("field").performTextReplacement("65")
        waitForIdle()
        value = Ratio(57_00)
        waitForIdle()

        onNodeWithTag("field").assertTextEquals("57", "%", includeEditableText = true)
    }
}
