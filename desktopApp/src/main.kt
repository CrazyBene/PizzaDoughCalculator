package io.github.crazybene.pizzadoughcalculator

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.application
import androidx.compose.ui.window.v2.Window
import androidx.compose.ui.window.v2.rememberWindowStateWithBounds
import io.github.crazybene.pizzadoughcalculator.data.calculatorInputRepository
import io.github.crazybene.pizzadoughcalculator.resources.Res
import io.github.crazybene.pizzadoughcalculator.resources.app_icon
import io.github.crazybene.pizzadoughcalculator.resources.title
import kotlin.system.exitProcess
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val repository = calculatorInputRepository()
    application(exitProcessOnExit = false) {
        Window(
            onCloseRequest = ::exitApplication,
            state = rememberWindowStateWithBounds(initialSize = DpSize(1024.dp, 768.dp)),
            title = stringResource(Res.string.title),
            icon = painterResource(Res.drawable.app_icon),
            minSize = DpSize(360.dp, 600.dp),
        ) {
            App(repository)
        }
    }
    runBlocking { repository.flush() }
    exitProcess(0)
}
