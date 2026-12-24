package io.github.crazybene.pizzadoughcalculator.presentation.calculator

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_EXPANDED_LOWER_BOUND
import io.github.crazybene.pizzadoughcalculator.data.CalculatorInputRepository
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorInput
import io.github.crazybene.pizzadoughcalculator.domain.DoughBalls
import io.github.crazybene.pizzadoughcalculator.domain.Ingredients
import io.github.crazybene.pizzadoughcalculator.domain.Ratios
import io.github.crazybene.pizzadoughcalculator.domain.Weight
import io.github.crazybene.pizzadoughcalculator.domain.grams
import io.github.crazybene.pizzadoughcalculator.presentation.components.CollapsibleSection
import io.github.crazybene.pizzadoughcalculator.presentation.components.Section
import io.github.crazybene.pizzadoughcalculator.presentation.theme.PizzaDoughCalculatorTheme
import io.github.crazybene.pizzadoughcalculator.resources.Res
import io.github.crazybene.pizzadoughcalculator.resources.dough_title
import io.github.crazybene.pizzadoughcalculator.resources.ingredients_title
import io.github.crazybene.pizzadoughcalculator.resources.ratios_title
import io.github.crazybene.pizzadoughcalculator.resources.subtitle
import io.github.crazybene.pizzadoughcalculator.resources.title
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.reload.DevelopmentEntryPoint
import org.jetbrains.compose.resources.stringResource

private val MaxContentWidth = 960.dp

internal const val NarrowLayoutTag = "NarrowLayout"
internal const val WideLayoutTag = "WideLayout"

/**
 * Two columns from the expanded width size class (840 dp) up; below that a single column, since two
 * columns of under 300 dp squeeze the dough rows.
 */
@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier,
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val loaded = state as? CalculatorState.Loaded ?: return
    val focusManager = LocalFocusManager.current
    var ratiosExpanded by rememberSaveable { mutableStateOf(false) }
    val wide = windowSizeClass.isWidthAtLeastBreakpoint(WIDTH_DP_EXPANDED_LOWER_BOUND)

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = MaxContentWidth).fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AppTitle(modifier = Modifier.fillMaxWidth())
            if (wide) {
                Row(
                    modifier = Modifier.testTag(WideLayoutTag),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    DoughSection(
                        input = loaded.input,
                        onNormalAmountChange = viewModel::setNormalAmount,
                        onBigAmountChange = viewModel::setBigAmount,
                        onSmallSheetAmountChange = viewModel::setSmallSheetAmount,
                        onCustomSizeWeightChange = viewModel::setCustomSizeWeight,
                        onCustomSizeAmountChange = viewModel::setCustomSizeAmount,
                        onRemoveCustomSize = viewModel::removeCustomSize,
                        onAddCustomSize = viewModel::addCustomSize,
                        modifier = Modifier.weight(1f),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        RatiosSection(
                            ratios = loaded.input.ratios,
                            onRatiosChange = viewModel::setRatios,
                            expanded = ratiosExpanded,
                            onExpandedChange = { ratiosExpanded = it },
                        )
                        IngredientsSection(loaded.ingredients)
                    }
                }
            } else {
                Column(
                    modifier = Modifier.testTag(NarrowLayoutTag),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    DoughSection(
                        input = loaded.input,
                        onNormalAmountChange = viewModel::setNormalAmount,
                        onBigAmountChange = viewModel::setBigAmount,
                        onSmallSheetAmountChange = viewModel::setSmallSheetAmount,
                        onCustomSizeWeightChange = viewModel::setCustomSizeWeight,
                        onCustomSizeAmountChange = viewModel::setCustomSizeAmount,
                        onRemoveCustomSize = viewModel::removeCustomSize,
                        onAddCustomSize = viewModel::addCustomSize,
                    )
                    RatiosSection(
                        ratios = loaded.input.ratios,
                        onRatiosChange = viewModel::setRatios,
                        expanded = ratiosExpanded,
                        onExpandedChange = { ratiosExpanded = it },
                    )
                    IngredientsSection(loaded.ingredients)
                }
            }
        }
    }
}

@Composable
private fun AppTitle(modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(Res.string.title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
        )
        Text(
            text = stringResource(Res.string.subtitle),
            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
        )
    }
}

@Composable
private fun DoughSection(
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
    Section(title = stringResource(Res.string.dough_title), modifier = modifier.fillMaxWidth()) {
        DoughSizes(
            input = input,
            onNormalAmountChange = onNormalAmountChange,
            onBigAmountChange = onBigAmountChange,
            onSmallSheetAmountChange = onSmallSheetAmountChange,
            onCustomSizeWeightChange = onCustomSizeWeightChange,
            onCustomSizeAmountChange = onCustomSizeAmountChange,
            onRemoveCustomSize = onRemoveCustomSize,
            onAddCustomSize = onAddCustomSize,
        )
    }
}

@Composable
private fun RatiosSection(
    ratios: Ratios,
    onRatiosChange: (Ratios) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    CollapsibleSection(
        title = stringResource(Res.string.ratios_title),
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = modifier.fillMaxWidth(),
    ) {
        RatioSettings(ratios, onRatiosChange, modifier = Modifier.padding(16.dp))
    }
}

@Composable
private fun IngredientsSection(ingredients: Ingredients, modifier: Modifier = Modifier) {
    Section(
        title = stringResource(Res.string.ingredients_title),
        modifier = modifier.fillMaxWidth(),
    ) {
        IngredientList(ingredients)
    }
}

@DevelopmentEntryPoint
@Composable
internal fun CalculatorScreenPreview() {
    val viewModel = remember {
        CalculatorViewModel(
            object : CalculatorInputRepository {
                override val input: Flow<CalculatorInput> =
                    flowOf(CalculatorInput(normalSize = DoughBalls(180.grams, amount = 4)))

                override fun save(input: CalculatorInput) {}

                override suspend fun flush() {}
            },
        )
    }
    PizzaDoughCalculatorTheme { Surface { CalculatorScreen(viewModel) } }
}
