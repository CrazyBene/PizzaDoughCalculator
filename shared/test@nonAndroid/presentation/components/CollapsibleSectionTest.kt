package io.github.crazybene.pizzadoughcalculator.presentation.components

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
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

    @Test
    fun `header tells screen readers whether it is open`() = runComposeUiTest {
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
        val header = onNode(hasText("Ratios").and(hasClickAction()))
        header.assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Expand))
        header.assert(SemanticsMatcher.keyNotDefined(SemanticsActions.Collapse))

        header.performSemanticsAction(SemanticsActions.Expand)

        onNodeWithText("Content").assertExists()
        header.assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse))
        header.assert(SemanticsMatcher.keyNotDefined(SemanticsActions.Expand))
    }
}
