package com.omarshehe.forminput.compose.ui.composables

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

private class Held<T>(var value: T)

/** [value] as it was when [held] turned on, so that what a dialog in use was built from does not change under the user. */
@Composable
internal fun <T> heldWhile(held: Boolean, value: T): T {
    val last = remember { Held(value) }
    if (!held) last.value = value
    return last.value
}
