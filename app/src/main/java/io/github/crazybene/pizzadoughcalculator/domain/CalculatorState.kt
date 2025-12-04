package io.github.crazybene.pizzadoughcalculator.domain

import kotlinx.serialization.Serializable

@Serializable
data class CalculatorState(
    val normalSize: Dough = Dough(180),
    val bigSize: Dough = Dough(200),
    val smallSheetSize: Dough = Dough(250),
    val doughRows: List<Dough> = listOf(),
    val mixingRatioSettings: MixingRatioSettings = MixingRatioSettings(),
) {
    val totalDoughWeight: Float
        get() = (normalSize.totalDough + bigSize.totalDough + smallSheetSize.totalDough + doughRows.sumOf { it.totalDough }).toFloat()

    val flourWeight: Float
        get() = totalDoughWeight / mixingRatioSettings.totalRatio * mixingRatioSettings.flourRatio

    val waterWeight: Float
        get() = totalDoughWeight / mixingRatioSettings.totalRatio * mixingRatioSettings.waterRatio

    val saltWeight: Float
        get() = totalDoughWeight / mixingRatioSettings.totalRatio * mixingRatioSettings.saltRatio

    val yearWeight: Float
        get() = totalDoughWeight / mixingRatioSettings.totalRatio * mixingRatioSettings.yeastRatio

    val oilWeight: Float
        get() = totalDoughWeight / mixingRatioSettings.totalRatio * mixingRatioSettings.oilRatio

    val sugarWeight: Float
        get() = totalDoughWeight / mixingRatioSettings.totalRatio * mixingRatioSettings.sugarRatio
}
