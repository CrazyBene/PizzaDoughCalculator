package io.github.crazybene.pizzadoughcalculator.presentation.format

/** A text form of [T] that can be typed into a field and parsed back. */
interface InputFormat<T> {
    fun format(value: T): String

    /**
     * Returns null if [text] isn't valid, so the keystroke that led to it can be rejected. Empty
     * text is valid, so the field can be cleared and retyped.
     */
    fun parseOrNull(text: CharSequence): T?
}
