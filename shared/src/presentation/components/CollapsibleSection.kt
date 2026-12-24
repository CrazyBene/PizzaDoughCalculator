package io.github.crazybene.pizzadoughcalculator.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.crazybene.pizzadoughcalculator.presentation.theme.PizzaDoughCalculatorTheme
import io.github.crazybene.pizzadoughcalculator.resources.Res
import io.github.crazybene.pizzadoughcalculator.resources.collapse_section
import io.github.crazybene.pizzadoughcalculator.resources.expand_section
import io.github.crazybene.pizzadoughcalculator.resources.ic_expand_more
import org.jetbrains.compose.reload.DevelopmentEntryPoint
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun CollapsibleSection(
    title: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val chevronRotation by animateFloatAsState(if (expanded) 180f else 0f)
    ElevatedCard(modifier = modifier) {
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .clickable(
                        onClickLabel =
                            stringResource(
                                if (expanded) Res.string.collapse_section
                                else Res.string.expand_section,
                            ),
                        role = Role.Button,
                    ) {
                        onExpandedChange(!expanded)
                    }
                    .semantics {
                        if (expanded) {
                            collapse {
                                onExpandedChange(false)
                                true
                            }
                        } else {
                            expand {
                                onExpandedChange(true)
                                true
                            }
                        }
                    }
                    .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionTitle(title, modifier = Modifier.weight(1f))
            Icon(
                painter = painterResource(Res.drawable.ic_expand_more),
                contentDescription = null,
                modifier = Modifier.rotate(chevronRotation),
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column {
                HorizontalDivider()
                content()
            }
        }
    }
}

@DevelopmentEntryPoint
@Composable
internal fun CollapsibleSectionPreview() {
    var expanded by remember { mutableStateOf(false) }
    PizzaDoughCalculatorTheme {
        Surface {
            Column(modifier = Modifier.padding(16.dp)) {
                CollapsibleSection(
                    title = "Section",
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                ) {
                    Text(text = "Content", modifier = Modifier.padding(16.dp))
                }
                Text(text = "Below", modifier = Modifier.padding(top = 16.dp))
            }
        }
    }
}
