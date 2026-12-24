package io.github.crazybene.pizzadoughcalculator.presentation.format

actual fun decimalSeparator(languageTag: String): Char =
    browserDecimalSeparator(languageTag).single()

/** Asks the browser's `Intl.NumberFormat` how it writes 1.5 and takes the decimal part. */
@OptIn(ExperimentalWasmJsInterop::class)
private fun browserDecimalSeparator(languageTag: String): String =
    js(
        "new Intl.NumberFormat(languageTag).formatToParts(1.5).find(p => p.type === 'decimal').value",
    )
