package io.github.crazybene.pizzadoughcalculator.presentation.components

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import io.github.crazybene.pizzadoughcalculator.presentation.setContentAndLoadResources
import kotlin.test.Test

class CollapsibleSectionTest {
    @Test
    fun `header click shows and hides the content`() = runComposeUiTest {
        setContentAndLoadResources {
            var expanded by remember { mutableStateOf(false) }
            CollapsibleSection(
                title = "Ratios",
                expanded = expanded,
                onExpandedChange = { expanded = it },
            ) {
                Text("Content")
            }
        }
        onNodeWithText("Content").assertDoesNotExist()

        onNodeWithText("Ratios").performClick()
        onNodeWithText("Content").assertExists()

        onNodeWithText("Ratios").performClick()
        onNodeWithText("Content").assertDoesNotExist()
    }
}
