package io.github.crazybene.pizzadoughcalculator.domain

import kotlin.math.round

data class CalculatorState(
    val normalWeight: Int = 180,
    val normalAmount: Int = 0,
    val bigWeight: Int = 200,
    val bigAmount: Int = 0,
    val sheetWeight: Int = 250,
    val sheetAmount: Int = 0,
    val doughRows: List<DoughRow> = listOf(),
    val mixingRatioSettings: MixingRatioSettings = MixingRatioSettings(),
) {
    val totalDoughWeight =
        normalWeight * normalAmount + bigWeight * bigAmount + sheetWeight * sheetAmount + doughRows.sumOf { it.weight * it.amount }

    val flourWeight = totalDoughWeight / mixingRatioSettings.totalRatio * mixingRatioSettings.flourRatio
    val waterWeight = totalDoughWeight / mixingRatioSettings.totalRatio * mixingRatioSettings.waterRatio
    val saltWeight = totalDoughWeight / mixingRatioSettings.totalRatio * mixingRatioSettings.saltRatio
    val yearWeight = totalDoughWeight / mixingRatioSettings.totalRatio * mixingRatioSettings.yeastRatio
    val oilWeight = totalDoughWeight / mixingRatioSettings.totalRatio * mixingRatioSettings.oilRatio
    val sugarWeight = totalDoughWeight / mixingRatioSettings.totalRatio * mixingRatioSettings.sugarRatio
}

data class DoughRow(
    val weight: Int,
    val amount: Int,
)

data class MixingRatioSettings(
    val flourRatio: Float = 1f,
    val waterRatio: Float = 0.57f,
    val saltRatio: Float = 0.02f,
    val yeastRatio: Float = 0.0076f,
    val oilRatio: Float = 0.03f,
    val sugarRatio: Float = 0.01f,
) {
    val totalRatio = flourRatio + waterRatio + saltRatio + yeastRatio + oilRatio + sugarRatio
}
