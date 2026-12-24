package io.github.crazybene.pizzadoughcalculator.domain

import kotlin.jvm.JvmInline
import kotlinx.serialization.Serializable

/** A weight in whole milligrams. Create one from grams with [grams], e.g. `180.grams`. */
@Serializable
@JvmInline
value class Weight(val milligrams: Long) : Comparable<Weight> {
    operator fun plus(other: Weight) = Weight(milligrams + other.milligrams)

    operator fun times(factor: Int) = Weight(milligrams * factor)

    override fun compareTo(other: Weight) = milligrams.compareTo(other.milligrams)

    companion object {
        val ZERO = Weight(0)
    }
}

val Int.milligrams: Weight
    get() = Weight(toLong())

val Int.grams: Weight
    get() = Weight(this * 1_000L)

fun Iterable<Weight>.sum(): Weight = fold(Weight.ZERO, Weight::plus)
