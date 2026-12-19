package io.github.crazybene.pizzadoughcalculator.domain

import io.github.crazybene.pizzadoughcalculator.data.BigDecimalSerializer
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class MixingRatioSettings(
    @Serializable(with = BigDecimalSerializer::class)
    val flourRatio: BigDecimal = BigDecimal("1.0"),
    @Serializable(with = BigDecimalSerializer::class)
    val waterRatio: BigDecimal = BigDecimal("0.57"),
    @Serializable(with = BigDecimalSerializer::class)
    val saltRatio: BigDecimal = BigDecimal("0.02"),
    @Serializable(with = BigDecimalSerializer::class)
    val yeastRatio: BigDecimal = BigDecimal("0.0076"),
    @Serializable(with = BigDecimalSerializer::class)
    val oilRatio: BigDecimal = BigDecimal("0.03"),
    @Serializable(with = BigDecimalSerializer::class)
    val sugarRatio: BigDecimal = BigDecimal("0.01"),
) {
    val totalRatio: BigDecimal
        get() = flourRatio + waterRatio + saltRatio + yeastRatio + oilRatio + sugarRatio
}
