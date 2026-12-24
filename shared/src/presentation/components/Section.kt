package io.github.crazybene.pizzadoughcalculator.presentation.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.crazybene.pizzadoughcalculator.presentation.theme.PizzaDoughCalculatorTheme
import org.jetbrains.compose.reload.DevelopmentEntryPoint

@Composable
fun Section(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    ElevatedCard(modifier = modifier) {
        SectionTitle(title, modifier = Modifier.padding(16.dp))
        HorizontalDivider()
        content()
    }
}

@Composable
internal fun SectionTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        modifier = modifier.semantics { heading() },
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    )
}

@DevelopmentEntryPoint
@Composable
internal fun SectionPreview() {
    PizzaDoughCalculatorTheme {
        Surface {
            Section(title = "Section", modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text(text = "Content", modifier = Modifier.padding(16.dp))
            }
        }
    }
}
