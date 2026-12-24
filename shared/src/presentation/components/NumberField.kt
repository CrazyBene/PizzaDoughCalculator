package io.github.crazybene.pizzadoughcalculator.presentation.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import io.github.crazybene.pizzadoughcalculator.presentation.format.InputFormat
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull

/**
 * A text field for a number of type [T], written and read with [format].
 *
 * The text in [state] is the source of truth while editing: every valid text goes to
 * [onValueChange], but nothing flows back, so a value that arrives late can't undo newer typing
 * (Google's "conforming approach" for state-based text fields). To change the text from outside,
 * e.g. "reset to default", set it on [state]. Keystrokes that [InputFormat.parseOrNull] rejects
 * never show up.
 */
@Composable
fun <T> NumberField(
    state: TextFieldState,
    format: InputFormat<T>,
    onValueChange: (T) -> Unit,
    suffix: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Number,
    leadingIcon: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
) {
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val focusManager = LocalFocusManager.current

    LaunchedEffect(state, format) {
        snapshotFlow { format.parseOrNull(state.text) }
            .filterNotNull()
            .distinctUntilChanged()
            .collect { currentOnValueChange(it) }
    }

    OutlinedTextField(
        state = state,
        modifier = modifier,
        textStyle =
            LocalTextStyle.current.copy(
                textAlign = TextAlign.End,
                // On desktop and web an empty field is 2 dp taller than a filled one; remove once
                // CMP-10222 is fixed (compose-multiplatform-core PR #3675).
                lineHeight = TextUnit.Unspecified,
            ),
        leadingIcon = leadingIcon,
        suffix = { Text(suffix) },
        supportingText = supportingText,
        inputTransformation =
            remember(format) {
                InputTransformation {
                    if (format.parseOrNull(asCharSequence()) == null) revertAllChanges()
                }
            },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Done),
        onKeyboardAction = { focusManager.clearFocus() },
        lineLimits = TextFieldLineLimits.SingleLine,
    )
}
