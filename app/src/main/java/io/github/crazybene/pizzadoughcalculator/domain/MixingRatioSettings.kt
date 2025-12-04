package io.github.crazybene.pizzadoughcalculator.domain

import kotlinx.serialization.Serializable

@Serializable
data class MixingRatioSettings(
    val flourRatio: Float = 1f,
    val waterRatio: Float = 0.57f,
    val saltRatio: Float = 0.02f,
    val yeastRatio: Float = 0.0076f,
    val oilRatio: Float = 0.03f,
    val sugarRatio: Float = 0.01f,
) {
    val totalRatio: Float
        get() = flourRatio + waterRatio + saltRatio + yeastRatio + oilRatio + sugarRatio
}
