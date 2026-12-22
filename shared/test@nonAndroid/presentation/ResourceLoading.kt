package io.github.crazybene.pizzadoughcalculator.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ComposeUiTest
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.awaitPendingResourceStateLoads

/** [ComposeUiTest.setContent], then [awaitResources]. */
suspend fun ComposeUiTest.setContentAndLoadResources(content: @Composable () -> Unit) {
    setContent(content)
    awaitResources()
}

/**
 * Waits until strings and icons shown so far are loaded: on the web they load asynchronously, so
 * right after the content appears or changes, text and content descriptions can still be missing.
 */
@OptIn(ExperimentalResourceApi::class)
suspend fun ComposeUiTest.awaitResources() {
    waitForIdle()
    awaitPendingResourceStateLoads()
    waitForIdle()
}
