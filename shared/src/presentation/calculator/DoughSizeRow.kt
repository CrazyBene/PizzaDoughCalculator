package io.github.crazybene.pizzadoughcalculator.presentation.calculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.crazybene.pizzadoughcalculator.domain.DoughBalls
import io.github.crazybene.pizzadoughcalculator.domain.Weight
import io.github.crazybene.pizzadoughcalculator.domain.grams
import io.github.crazybene.pizzadoughcalculator.presentation.components.NumberField
import io.github.crazybene.pizzadoughcalculator.presentation.format.WholeGramsFormat
import io.github.crazybene.pizzadoughcalculator.presentation.theme.PizzaDoughCalculatorTheme
import io.github.crazybene.pizzadoughcalculator.resources.Res
import io.github.crazybene.pizzadoughcalculator.resources.decrease_amount
import io.github.crazybene.pizzadoughcalculator.resources.delete_size
import io.github.crazybene.pizzadoughcalculator.resources.gram_unit
import io.github.crazybene.pizzadoughcalculator.resources.grams
import io.github.crazybene.pizzadoughcalculator.resources.ic_add
import io.github.crazybene.pizzadoughcalculator.resources.ic_delete
import io.github.crazybene.pizzadoughcalculator.resources.ic_remove
import io.github.crazybene.pizzadoughcalculator.resources.increase_amount
import org.jetbrains.compose.reload.DevelopmentEntryPoint
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun DoughSizeRow(
    name: String,
    balls: DoughBalls,
    onAmountChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            )
            Text(
                text = stringResource(Res.string.grams, WholeGramsFormat.format(balls.weight)),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        AmountStepper(balls.amount, onAmountChange)
    }
}

@Composable
fun CustomDoughSizeRow(
    balls: DoughBalls,
    onWeightChange: (Weight) -> Unit,
    onAmountChange: (Int) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NumberField(
            state = rememberTextFieldState(initialText = WholeGramsFormat.format(balls.weight)),
            format = WholeGramsFormat,
            onValueChange = onWeightChange,
            suffix = stringResource(Res.string.gram_unit),
            modifier = Modifier.weight(1f),
        )
        AmountStepper(
            amount = balls.amount,
            onAmountChange = onAmountChange,
            onDeleteAtZero = onDelete,
        )
    }
}

@Composable
private fun AmountStepper(
    amount: Int,
    onAmountChange: (Int) -> Unit,
    onDeleteAtZero: (() -> Unit)? = null,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (amount == 0 && onDeleteAtZero != null) {
            FilledTonalIconButton(
                shape = MaterialTheme.shapes.small,
                onClick = onDeleteAtZero,
                colors =
                    IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.24f),
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_delete),
                    contentDescription = stringResource(Res.string.delete_size),
                )
            }
        } else {
            FilledTonalIconButton(
                shape = MaterialTheme.shapes.small,
                onClick = { onAmountChange(amount - 1) },
                enabled = amount > 0,
                colors =
                    IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    ),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_remove),
                    contentDescription = stringResource(Res.string.decrease_amount),
                )
            }
        }
        Text(
            text = amount.toString(),
            modifier = Modifier.widthIn(min = 40.dp),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        FilledTonalIconButton(
            shape = MaterialTheme.shapes.small,
            onClick = { onAmountChange(amount + 1) },
            enabled = amount < DoughBalls.MAX_AMOUNT,
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_add),
                contentDescription = stringResource(Res.string.increase_amount),
            )
        }
    }
}

@DevelopmentEntryPoint
@Composable
internal fun DoughSizeRowsPreview() {
    var normal by remember { mutableStateOf(DoughBalls(180.grams, amount = 4)) }
    var custom by remember { mutableStateOf<DoughBalls?>(DoughBalls(300.grams, amount = 1)) }
    PizzaDoughCalculatorTheme {
        Surface {
            Column {
                val rowModifier = Modifier.fillMaxWidth().padding(16.dp)
                DoughSizeRow(
                    name = "Normal",
                    balls = normal,
                    onAmountChange = { normal = normal.withAmount(it) },
                    modifier = rowModifier,
                )
                custom?.let { balls ->
                    HorizontalDivider()
                    CustomDoughSizeRow(
                        balls = balls,
                        onWeightChange = { custom = balls.copy(weight = it) },
                        onAmountChange = { custom = balls.withAmount(it) },
                        onDelete = { custom = null },
                        modifier = rowModifier,
                    )
                }
            }
        }
    }
}
