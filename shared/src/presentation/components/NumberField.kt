package io.github.crazybene.pizzadoughcalculator.presentation.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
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

/**
 * A text field for a number of type [T], written and read with [format].
 *
 * Keystrokes that [InputFormat.parseOrNull] rejects never show up, so the text always stands for a
 * valid value, which goes to [onValueChange]. A new [value] from outside (e.g. "reset to default")
 * replaces the text, unless the text already stands for it: `57,` stays while typing instead of
 * jumping back to `57`.
 */
@Composable
fun <T> NumberField(
    value: T,
    format: InputFormat<T>,
    onValueChange: (T) -> Unit,
    suffix: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Number,
    leadingIcon: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
) {
    val state = rememberTextFieldState(initialText = format.format(value))
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val focusManager = LocalFocusManager.current

    LaunchedEffect(value, format) {
        if (format.parseOrNull(state.text) != value) {
            state.setTextAndPlaceCursorAtEnd(format.format(value))
        }
        snapshotFlow { state.text.toString() }
            .collect { text ->
                val parsed = format.parseOrNull(text)
                if (parsed != null && parsed != value) currentOnValueChange(parsed)
            }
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
