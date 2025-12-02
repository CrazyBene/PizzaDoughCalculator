package io.github.crazybene.pizzadoughcalculator.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.crazybene.pizzadoughcalculator.R

@Composable
fun DoughRow(
    weightLabel: String,
    weight: Int,
    amount: Int,
    onWeightChange: ((Int) -> Unit)? = null,
    onAmountChange: (Int) -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(16.dp, 0.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onDelete != null) {
            FilledIconButton(
                onClick = {
                    onDelete()
                },
                shape = MaterialTheme.shapes.small,
                modifier =
                    Modifier
                        .height(56.dp)
                        .aspectRatio(.5f),
                colors =
                    IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
            ) {
                Icon(
                    painter = painterResource(R.drawable.delete),
                    contentDescription = "",
                )
            }
        }

        TextField(
            modifier = Modifier.weight(1f),
            value = weight.toString(),
            onValueChange = { value ->
                onWeightChange?.invoke(value.filter { it.isDigit() }.toIntOrNull() ?: 0)
            },
            textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.End),
            suffix = {
                Text(stringResource(R.string.gram_unit))
            },
            label = {
                Text(weightLabel, maxLines = 1)
            },
            enabled = onWeightChange != null,
        )

        TextField(
            modifier = Modifier.weight(1f),
            value = amount.toString(),
            onValueChange = { value ->
                onAmountChange.invoke(value.filter { it.isDigit() }.toIntOrNull() ?: 0)
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.End),
            label = {
                Text(text = stringResource(R.string.amount), maxLines = 1)
            },
        )

        Column(
            modifier =
                Modifier
                    .height(56.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            FilledIconButton(
                onClick = {
                    onAmountChange(amount + 1)
                },
                shape = MaterialTheme.shapes.small,
                modifier =
                    Modifier
                        .weight(1f)
                        .aspectRatio(2f),
                colors =
                    IconButtonDefaults.filledIconButtonColors(),
            ) {
                Icon(
                    painter = painterResource(R.drawable.add),
                    contentDescription = "",
                )
            }

            FilledIconButton(
                onClick = {
                    onAmountChange(amount - 1)
                },
                shape = MaterialTheme.shapes.small,
                modifier =
                    Modifier
                        .weight(1f)
                        .aspectRatio(2f),
                colors =
                    IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
            ) {
                Icon(
                    painter = painterResource(R.drawable.remove),
                    contentDescription = "",
                )
            }
        }
    }
}
