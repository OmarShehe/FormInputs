package com.omarshehe.forminput.compose.ui

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.omarshehe.forminput.compose.ui.model.FormInputFieldStyle
import com.omarshehe.forminput.compose.ui.model.FormInputTextFieldState
import com.omarshehe.forminput.compose.ui.model.FormInputType
import kotlin.test.Test
import kotlin.test.assertEquals

/** A search field takes focus from a press anywhere inside its box, not only on the inner text. */
@OptIn(ExperimentalTestApi::class)
class SearchFieldFocusTest {
    private val state = FormInputTextFieldState(id = "s", type = FormInputType.TEXT, value = "", placeholder = "Find")

    private fun assertFocusedByEdgePress(style: FormInputFieldStyle?, atRightEdge: Boolean) =
        runComposeUiTest {
            setContent {
                FormInputSearchField(state = state, onValueChange = {}, modifier = Modifier.testTag("f").width(400.dp), style = style)
            }
            onNodeWithTag("f").performTouchInput { click(Offset(if (atRightEdge) width - 3f else 3f, height / 2f)) }
            waitForIdle()
            onNode(hasSetTextAction()).assertIsFocused()
        }

    @Test
    fun pillFocusesWhenTheLeftPaddingIsPressed() = assertFocusedByEdgePress(style = null, atRightEdge = false)

    @Test
    fun pillFocusesWhenTheRightPaddingIsPressed() = assertFocusedByEdgePress(style = null, atRightEdge = true)

    @Test
    fun outlinedFocusesWhenTheLeftPaddingIsPressed() = assertFocusedByEdgePress(style = FormInputFieldStyle.OUTLINED, atRightEdge = false)

    @Test
    fun outlinedFocusesWhenTheRightPaddingIsPressed() = assertFocusedByEdgePress(style = FormInputFieldStyle.OUTLINED, atRightEdge = true)

    @Test
    fun filledFocusesWhenTheLeftPaddingIsPressed() = assertFocusedByEdgePress(style = FormInputFieldStyle.FILLED, atRightEdge = false)

    @Test
    fun filledFocusesWhenTheRightPaddingIsPressed() = assertFocusedByEdgePress(style = FormInputFieldStyle.FILLED, atRightEdge = true)

    @Test
    fun aDisabledFieldTakesNoFocusFromAPress() = runComposeUiTest {
        setContent {
            FormInputSearchField(state = state, onValueChange = {}, modifier = Modifier.testTag("f").width(400.dp), enabled = false)
        }
        onNodeWithTag("f").performTouchInput { click(Offset(3f, height / 2f)) }
        waitForIdle()
        onAllNodes(isFocused()).assertCountEquals(0)
    }

    @Test
    fun theClearButtonStillClears() = runComposeUiTest {
        var reported: String? = null
        setContent { FormInputSearchField(state = state.copy(value = "abc"), onValueChange = { reported = it }) }
        onNodeWithContentDescription("Clear search").performClick()

        assertEquals("", reported)
    }
}
