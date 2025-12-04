package io.github.crazybene.pizzadoughcalculator.domain

data class CalculatorState(
    val normalSize: Dough = Dough(180),
    val bigSize: Dough = Dough(200),
    val smallSheetSize: Dough = Dough(250),
    val doughRows: List<Dough> = listOf(),
    val mixingRatioSettings: MixingRatioSettings = MixingRatioSettings(),
) {
    val totalDoughWeight =
        normalSize.totalDough + bigSize.totalDough + smallSheetSize.totalDough + doughRows.sumOf { it.totalDough }

    val flourWeight =
        totalDoughWeight / mixingRatioSettings.totalRatio * mixingRatioSettings.flourRatio
    val waterWeight =
        totalDoughWeight / mixingRatioSettings.totalRatio * mixingRatioSettings.waterRatio
    val saltWeight =
        totalDoughWeight / mixingRatioSettings.totalRatio * mixingRatioSettings.saltRatio
    val yearWeight =
        totalDoughWeight / mixingRatioSettings.totalRatio * mixingRatioSettings.yeastRatio
    val oilWeight =
        totalDoughWeight / mixingRatioSettings.totalRatio * mixingRatioSettings.oilRatio
    val sugarWeight =
        totalDoughWeight / mixingRatioSettings.totalRatio * mixingRatioSettings.sugarRatio
}
