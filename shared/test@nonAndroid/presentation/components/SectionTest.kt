package io.github.crazybene.pizzadoughcalculator.presentation.components

import androidx.compose.material3.Text
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test

class SectionTest {
    @Test
    fun `shows title as heading above its content`() = runComposeUiTest {
        setContent { Section(title = "Dough") { Text("Content") } }

        onNodeWithText("Dough").assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        onNodeWithText("Content").assertExists()
    }
}
