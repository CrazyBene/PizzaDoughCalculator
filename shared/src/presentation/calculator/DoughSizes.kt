package io.github.crazybene.pizzadoughcalculator.presentation.calculator

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorInput
import io.github.crazybene.pizzadoughcalculator.domain.Weight
import io.github.crazybene.pizzadoughcalculator.presentation.components.Section
import io.github.crazybene.pizzadoughcalculator.resources.Res
import io.github.crazybene.pizzadoughcalculator.resources.add_size
import io.github.crazybene.pizzadoughcalculator.resources.dough_title
import io.github.crazybene.pizzadoughcalculator.resources.ic_add
import io.github.crazybene.pizzadoughcalculator.resources.size_big
import io.github.crazybene.pizzadoughcalculator.resources.size_normal
import io.github.crazybene.pizzadoughcalculator.resources.size_small_sheet
import org.jetbrains.compose.reload.DevelopmentEntryPoint
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun DoughSizes(
    input: CalculatorInput,
    onNormalAmountChange: (Int) -> Unit,
    onBigAmountChange: (Int) -> Unit,
    onSmallSheetAmountChange: (Int) -> Unit,
    onCustomSizeWeightChange: (id: Int, Weight) -> Unit,
    onCustomSizeAmountChange: (id: Int, Int) -> Unit,
    onRemoveCustomSize: (id: Int) -> Unit,
    onAddCustomSize: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        val rowModifier = Modifier.fillMaxWidth().padding(16.dp)
        DoughSizeRow(
            name = stringResource(Res.string.size_normal),
            balls = input.normalSize,
            onAmountChange = onNormalAmountChange,
            modifier = rowModifier,
        )
        HorizontalDivider()
        DoughSizeRow(
            name = stringResource(Res.string.size_big),
            balls = input.bigSize,
            onAmountChange = onBigAmountChange,
            modifier = rowModifier,
        )
        HorizontalDivider()
        DoughSizeRow(
            name = stringResource(Res.string.size_small_sheet),
            balls = input.smallSheetSize,
            onAmountChange = onSmallSheetAmountChange,
            modifier = rowModifier,
        )
        for (size in input.customSizes) {
            key(size.id) {
                HorizontalDivider()
                CustomDoughSizeRow(
                    balls = size.balls,
                    onWeightChange = { onCustomSizeWeightChange(size.id, it) },
                    onAmountChange = { onCustomSizeAmountChange(size.id, it) },
                    onDelete = { onRemoveCustomSize(size.id) },
                    modifier = rowModifier,
                )
            }
        }
        HorizontalDivider()
        TextButton(
            onClick = onAddCustomSize,
            modifier = Modifier.fillMaxWidth(),
            shape = RectangleShape,
            contentPadding = PaddingValues(16.dp),
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_add),
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.IconSize),
            )
            Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
            Text(stringResource(Res.string.add_size))
        }
    }
}

@DevelopmentEntryPoint
@Composable
internal fun DoughSizesPreview() {
    var input by remember { mutableStateOf(CalculatorInput().addCustomSize()) }
    MaterialTheme {
        Surface {
            Section(
                title = stringResource(Res.string.dough_title),
                modifier = Modifier.fillMaxWidth().padding(16.dp),
            ) {
                DoughSizes(
                    input = input,
                    onNormalAmountChange = {
                        input = input.copy(normalSize = input.normalSize.withAmount(it))
                    },
                    onBigAmountChange = {
                        input = input.copy(bigSize = input.bigSize.withAmount(it))
                    },
                    onSmallSheetAmountChange = {
                        input = input.copy(smallSheetSize = input.smallSheetSize.withAmount(it))
                    },
                    onCustomSizeWeightChange = { id, weight ->
                        input = input.updateCustomSize(id) { it.copy(weight = weight) }
                    },
                    onCustomSizeAmountChange = { id, amount ->
                        input = input.updateCustomSize(id) { it.withAmount(amount) }
                    },
                    onRemoveCustomSize = { input = input.removeCustomSize(it) },
                    onAddCustomSize = { input = input.addCustomSize() },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
