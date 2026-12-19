package io.github.crazybene.pizzadoughcalculator

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
