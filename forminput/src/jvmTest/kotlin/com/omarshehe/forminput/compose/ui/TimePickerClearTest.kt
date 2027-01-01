package com.omarshehe.forminput.compose.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.omarshehe.forminput.compose.ui.model.FormInputDateTimePickerState
import com.omarshehe.forminput.compose.ui.model.FormInputType
import kotlin.test.Test
import kotlin.test.assertEquals

/** A time that was picked can be emptied again, when the field is told to offer that. */
@OptIn(ExperimentalTestApi::class)
class TimePickerClearTest {
    private val clear = "Clear time"

    private fun state(value: String) = FormInputDateTimePickerState(
        id = "t",
        labelRes = null,
        placeholderRes = null,
        type = FormInputType.TIME_PICKER,
        label = "Pickup",
        value = value,
    )

    @Test
    fun clearEmptiesTheValueWithoutOpeningThePicker() = runComposeUiTest {
        val changes = mutableListOf<String>()
        setContent { FormInputTimePickerField(state("09:30"), onValueChange = { changes += it.value }, showClearButton = true) }

        onNodeWithContentDescription(clear).performClick()

        assertEquals(listOf(""), changes)
        onNodeWithText("OK").assertDoesNotExist()
    }

    @Test
    fun thereIsNoClearButtonForAnEmptyValue() = runComposeUiTest {
        setContent { FormInputTimePickerField(state(""), onValueChange = {}, showClearButton = true) }

        onNodeWithContentDescription(clear).assertDoesNotExist()
    }

    @Test
    fun thereIsNoClearButtonUnlessAskedFor() = runComposeUiTest {
        setContent { FormInputTimePickerField(state("09:30"), onValueChange = {}) }

        onNodeWithContentDescription(clear).assertDoesNotExist()
    }

    @Test
    fun aDisabledFieldCannotBeCleared() = runComposeUiTest {
        setContent { FormInputTimePickerField(state("09:30"), onValueChange = {}, enabled = false, showClearButton = true) }

        onNodeWithContentDescription(clear).assertDoesNotExist()
    }
}
