package io.github.crazybene.pizzadoughcalculator.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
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
import io.github.crazybene.pizzadoughcalculator.domain.Dough
import java.text.NumberFormat

@Composable
fun DoughRow(
    modifier: Modifier = Modifier,
    dough: Dough,
    doughName: String,
    onWeightChange: ((Int) -> Unit)? = null,
    onAmountChange: (Int) -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    val focusManager = LocalFocusManager.current

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onDelete == null || onWeightChange == null) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        doughName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    )

                    Text(
                        stringResource(R.string.weight_in_grams, dough.weight.toString()),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            } else {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    FilledIconButton(
                        onClick = onDelete,
                        shape = MaterialTheme.shapes.small,
                        colors =
                            IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            ),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.delete),
                            contentDescription = stringResource(R.string.delete_dough_row),
                            modifier = Modifier.size(24.dp),
                        )
                    }

                    var valueText by remember(dough.weight) {
                        mutableStateOf(if (dough.weight == 0) "" else dough.weight.toString())
                    }

                    OutlinedTextField(
                        modifier = Modifier.weight(1f),
                        value = valueText,
                        onValueChange = { value ->
                            if (value.isEmpty()) {
                                valueText = value
                                onWeightChange(0)
                            } else {
                                val nf = NumberFormat.getInstance()
                                val parsedInt = nf.parse(value)?.toInt()
                                if (parsedInt != null) {
                                    valueText = value
                                    onWeightChange(parsedInt)
                                }
                            }
                        },
                        keyboardOptions =
                            KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done,
                            ),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        textStyle =
                            MaterialTheme.typography.bodyMedium.copy(
                                textAlign = TextAlign.End,
                            ),
                        suffix = {
                            Text(
                                stringResource(R.string.gram_unit),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        },
                        shape = MaterialTheme.shapes.medium,
                        singleLine = true,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FilledIconButton(
                    onClick = { onAmountChange(dough.amount - 1) },
                    shape = MaterialTheme.shapes.small,
                    colors =
                        IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        ),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.remove),
                        contentDescription = stringResource(R.string.decrease_amount),
                        modifier = Modifier.size(24.dp),
                    )
                }

                Text(
                    "${dough.amount}",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(min = 48.dp),
                )

                FilledIconButton(
                    onClick = { onAmountChange(dough.amount + 1) },
                    shape = MaterialTheme.shapes.small,
                    colors =
                        IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.add),
                        contentDescription = stringResource(R.string.increase_amount),
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewDoughRow() {
    DoughRow(
        dough = Dough(180, 2),
        doughName = "Test",
        onAmountChange = {},
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewDoughRowCustom() {
    DoughRow(
        dough = Dough(180, 2),
        doughName = "Test",
        onWeightChange = {},
        onAmountChange = {},
        onDelete = {},
    )
}
