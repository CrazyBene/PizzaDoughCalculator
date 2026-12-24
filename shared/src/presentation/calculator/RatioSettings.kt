package io.github.crazybene.pizzadoughcalculator.presentation.calculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.crazybene.pizzadoughcalculator.domain.Ratio
import io.github.crazybene.pizzadoughcalculator.domain.Ratios
import io.github.crazybene.pizzadoughcalculator.presentation.components.NumberField
import io.github.crazybene.pizzadoughcalculator.presentation.components.Section
import io.github.crazybene.pizzadoughcalculator.presentation.format.rememberFormats
import io.github.crazybene.pizzadoughcalculator.presentation.theme.PizzaDoughCalculatorTheme
import io.github.crazybene.pizzadoughcalculator.resources.Res
import io.github.crazybene.pizzadoughcalculator.resources.default_ratio_hint
import io.github.crazybene.pizzadoughcalculator.resources.ic_restart
import io.github.crazybene.pizzadoughcalculator.resources.oil_ratio
import io.github.crazybene.pizzadoughcalculator.resources.ratios_title
import io.github.crazybene.pizzadoughcalculator.resources.reset_to_default
import io.github.crazybene.pizzadoughcalculator.resources.salt_ratio
import io.github.crazybene.pizzadoughcalculator.resources.sugar_ratio
import io.github.crazybene.pizzadoughcalculator.resources.water_ratio
import io.github.crazybene.pizzadoughcalculator.resources.yeast_ratio
import org.jetbrains.compose.reload.DevelopmentEntryPoint
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val defaults = Ratios()

@Composable
fun RatioSettings(ratios: Ratios, onRatiosChange: (Ratios) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        RatioField(
            name = Res.string.water_ratio,
            value = ratios.water,
            default = defaults.water,
            onValueChange = { onRatiosChange(ratios.copy(water = it)) },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            RatioField(
                name = Res.string.salt_ratio,
                value = ratios.salt,
                default = defaults.salt,
                onValueChange = { onRatiosChange(ratios.copy(salt = it)) },
                modifier = Modifier.weight(1f),
            )
            RatioField(
                name = Res.string.yeast_ratio,
                value = ratios.yeast,
                default = defaults.yeast,
                onValueChange = { onRatiosChange(ratios.copy(yeast = it)) },
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            RatioField(
                name = Res.string.oil_ratio,
                value = ratios.oil,
                default = defaults.oil,
                onValueChange = { onRatiosChange(ratios.copy(oil = it)) },
                modifier = Modifier.weight(1f),
            )
            RatioField(
                name = Res.string.sugar_ratio,
                value = ratios.sugar,
                default = defaults.sugar,
                onValueChange = { onRatiosChange(ratios.copy(sugar = it)) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun RatioField(
    name: StringResource,
    value: Ratio,
    default: Ratio,
    onValueChange: (Ratio) -> Unit,
    modifier: Modifier = Modifier,
) {
    val format = rememberFormats().percent
    val state = rememberTextFieldState(initialText = format.format(value))
    val isDefault = value == default
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(name),
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
        )
        NumberField(
            state = state,
            format = format,
            onValueChange = onValueChange,
            suffix = "%",
            modifier = Modifier.fillMaxWidth(),
            keyboardType = KeyboardType.Decimal,
            leadingIcon =
                if (isDefault) null
                else {
                    {
                        IconButton(
                            onClick = { state.setTextAndPlaceCursorAtEnd(format.format(default)) },
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_restart),
                                contentDescription = stringResource(Res.string.reset_to_default),
                            )
                        }
                    }
                },
            // Always laid out so the field keeps its height; only hidden at the default.
            supportingText = {
                Text(
                    text = stringResource(Res.string.default_ratio_hint, format.format(default)),
                    modifier =
                        Modifier.fillMaxWidth()
                            .then(
                                if (isDefault) Modifier.alpha(0f).clearAndSetSemantics {}
                                else Modifier,
                            ),
                    textAlign = TextAlign.End,
                    maxLines = 1,
                )
            },
        )
    }
}

@DevelopmentEntryPoint
@Composable
internal fun RatioSettingsPreview() {
    var ratios by remember { mutableStateOf(Ratios(water = Ratio(65_00))) }
    PizzaDoughCalculatorTheme {
        Surface {
            Section(
                title = stringResource(Res.string.ratios_title),
                modifier = Modifier.fillMaxWidth().padding(16.dp),
            ) {
                RatioSettings(
                    ratios = ratios,
                    onRatiosChange = { ratios = it },
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}
