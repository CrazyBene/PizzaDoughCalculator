package io.github.crazybene.pizzadoughcalculator

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.window.ComposeViewport
import io.github.crazybene.pizzadoughcalculator.data.calculatorInputRepository
import io.github.crazybene.pizzadoughcalculator.resources.Res
import io.github.crazybene.pizzadoughcalculator.resources.title
import kotlinx.browser.document
import org.jetbrains.compose.resources.getString

fun main() {
    val repository = calculatorInputRepository()
    ComposeViewport {
        // index.html has the English title; this shows it in the browser's language. getString
        // waits for the loaded text, where stringResource would first give an empty one.
        LaunchedEffect(Unit) { document.title = getString(Res.string.title) }
        App(repository)
    }
}
