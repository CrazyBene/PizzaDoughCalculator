package io.github.crazybene.pizzadoughcalculator.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.crazybene.pizzadoughcalculator.R
import io.github.crazybene.pizzadoughcalculator.domain.MixingRatioSettings
import io.github.crazybene.pizzadoughcalculator.ui.theme.PizzaDoughCalculatorTheme
import java.math.BigDecimal
import java.text.DecimalFormatSymbols
import java.text.NumberFormat

@Composable
fun AdvancedSettings(
    mixingRatioSettings: MixingRatioSettings,
    onWaterRatioChange: (BigDecimal) -> Unit,
    onSaltRatioChange: (BigDecimal) -> Unit,
    onYeastRatioChange: (BigDecimal) -> Unit,
    onOilRatioChange: (BigDecimal) -> Unit,
    onSugarRatioChange: (BigDecimal) -> Unit,
    startExpanded: Boolean = false,
) {
    var isExpanded by remember { mutableStateOf(startExpanded) }
    val defaultSettings = MixingRatioSettings()

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
    ) {
        Column {
            val rotationAngle by animateFloatAsState(if (isExpanded) 180f else 0f)

            Row(
                modifier =
                    Modifier
                        .clickable { isExpanded = !isExpanded }
                        .padding(24.dp)
                        .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.advanced_settings_title),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    painter = painterResource(R.drawable.keyboard_arrow_down),
                    contentDescription = stringResource(R.string.expand_advanced_settings),
                    modifier = Modifier.rotate(rotationAngle),
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    MixingRatioSetting(
                        name = stringResource(R.string.water_ratio),
                        value = mixingRatioSettings.waterRatio,
                        defaultValue = defaultSettings.waterRatio,
                        onValueChange = onWaterRatioChange,
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        MixingRatioSetting(
                            modifier = Modifier.weight(1f),
                            name = stringResource(R.string.salt_ratio),
                            value = mixingRatioSettings.saltRatio,
                            defaultValue = defaultSettings.saltRatio,
                            onValueChange = onSaltRatioChange,
                        )
                        MixingRatioSetting(
                            modifier = Modifier.weight(1f),
                            name = stringResource(R.string.yeast_ratio),
                            value = mixingRatioSettings.yeastRatio,
                            defaultValue = defaultSettings.yeastRatio,
                            onValueChange = onYeastRatioChange,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        MixingRatioSetting(
                            modifier = Modifier.weight(1f),
                            name = stringResource(R.string.oil_ratio),
                            value = mixingRatioSettings.oilRatio,
                            defaultValue = defaultSettings.oilRatio,
                            onValueChange = onOilRatioChange,
                        )
                        MixingRatioSetting(
                            modifier = Modifier.weight(1f),
                            name = stringResource(R.string.sugar_ratio),
                            value = mixingRatioSettings.sugarRatio,
                            defaultValue = defaultSettings.sugarRatio,
                            onValueChange = onSugarRatioChange,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MixingRatioSetting(
    modifier: Modifier = Modifier,
    name: String,
    value: BigDecimal,
    defaultValue: BigDecimal,
    onValueChange: (BigDecimal) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val numberFormat = remember { NumberFormat.getInstance() }

    val valueAsPercent = value.multiply(BigDecimal(100))
    var valueText by remember { mutableStateOf(numberFormat.format(valueAsPercent)) }

    val isDefault = value.compareTo(defaultValue) == 0

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium,
                ).padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = valueText,
                onValueChange = { newText ->
                    val ratio = parsePercentInput(newText, DecimalFormatSymbols.getInstance().decimalSeparator)
                    if (ratio != null) {
                        valueText = newText
                        onValueChange(ratio)
                    }
                },
                textStyle =
                    MaterialTheme.typography.bodyMedium.copy(
                        textAlign = TextAlign.End,
                    ),
                suffix = {
                    Text(
                        text = stringResource(R.string.percent_unit),
                    )
                },
                supportingText = {
                    if (!isDefault) {
                        val formattedDefault =
                            numberFormat.format(defaultValue.multiply(BigDecimal(100)))
                        Text(
                            text = stringResource(R.string.default_ratio_hint, formattedDefault),
                            maxLines = 1,
                        )
                    }
                },
                leadingIcon = {
                    if (!isDefault) {
                        IconButton(onClick = {
                            valueText = numberFormat.format(defaultValue.multiply(BigDecimal(100)))
                            onValueChange(defaultValue)
                        }) {
                            Icon(
                                painter = painterResource(R.drawable.restart_alt),
                                contentDescription = stringResource(R.string.reset_to_default),
                            )
                        }
                    }
                },
                keyboardOptions =
                    KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done,
                    ),
                keyboardActions =
                    KeyboardActions(onDone = { focusManager.clearFocus() }),
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
            )
        }
    }
}

/**
 * Parses what the user typed into a ratio field (a percentage) into a ratio, e.g. "0,76" -> 0.0076.
 * Returns null for input that isn't a number with at most two decimals, so the keystroke is ignored.
 * Empty input and a lone separator count as 0, so the field can be cleared and retyped.
 */
internal fun parsePercentInput(
    text: String,
    decimalSeparator: Char,
): BigDecimal? {
    val separator = Regex.escape(decimalSeparator.toString())
    if (!Regex("""\d*(?:$separator\d{0,2})?""").matches(text)) return null

    val digits = text.replace(decimalSeparator, '.')
    if (digits.isEmpty() || digits == ".") return BigDecimal.ZERO
    return BigDecimal(digits).movePointLeft(2)
}

@Preview(showBackground = true, locale = "de")
@Composable
private fun AdvancedSettingsPreview() {
    PizzaDoughCalculatorTheme {
        AdvancedSettings(
            mixingRatioSettings = MixingRatioSettings(),
            onWaterRatioChange = {},
            onSaltRatioChange = {},
            onYeastRatioChange = {},
            onOilRatioChange = {},
            onSugarRatioChange = {},
            startExpanded = true,
        )
    }
}
