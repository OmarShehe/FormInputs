package com.omarshehe.forminput.compose.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import com.omarshehe.forminput.compose.ui.model.DropDownOptionModel
import com.omarshehe.forminput.compose.ui.model.FormInputDropDownState
import kotlin.test.Test
import kotlin.test.assertEquals

/** A free-text dropdown refuses an edit that would pass its limit, and keeps showing what it had. */
@OptIn(ExperimentalTestApi::class)
class DropDownFreeTextLimitTest {
    private val reported = mutableListOf<String>()

    private fun androidx.compose.ui.test.ComposeUiTest.show(value: String, maxChar: Int = 5) {
        setContent {
            var state by remember {
                mutableStateOf(
                    FormInputDropDownState(id = "d", label = "Place", allowFreeText = true, maxChar = maxChar, value = DropDownOptionModel(text = value)),
                )
            }
            FormInputDropDownField(state = state, onSelected = { state = it; reported += it.valueText })
        }
    }

    @Test
    fun textAtTheLimitIsAccepted() = runComposeUiTest {
        show("")
        onNode(hasSetTextAction()).performTextInput("abcde")

        assertEquals(listOf("abcde"), reported)
    }

    @Test
    fun aPasteOverTheLimitIsRefusedWhole() = runComposeUiTest {
        show("abcde")
        onNode(hasSetTextAction()).performTextInput("f")
        waitForIdle()

        assertEquals(emptyList(), reported)
        onNode(hasSetTextAction()).assertTextContains("abcde")
    }

    @Test
    fun aLongerValueSetByTheAppIsShownAndCanBeReplaced() = runComposeUiTest {
        show("abcdefgh")
        onNode(hasSetTextAction()).assertTextContains("abcdefgh")
        onNode(hasSetTextAction()).performTextReplacement("xy")

        assertEquals(listOf("xy"), reported)
    }

    @Test
    fun withoutALimitFreeTextIsNotCut() = runComposeUiTest {
        show("", maxChar = Int.MAX_VALUE)
        val long = "a".repeat(500)
        onNode(hasSetTextAction()).performTextInput(long)

        assertEquals(listOf(long), reported)
    }
}
