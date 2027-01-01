package com.omarshehe.forminput.compose.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.omarshehe.forminput.compose.ui.model.FormInputDateTimePickerState
import com.omarshehe.forminput.compose.ui.model.FormInputType
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlin.test.Test
import kotlin.test.assertTrue

/** A minimum that moves while a dialog is open does not replace what the user picked. */
@OptIn(ExperimentalTestApi::class)
class PickerKeepsPickWhenRangeMovesTest {
    private val farFuture = LocalDate(2090, 3, 10).atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
    private val earlier = LocalDate(2030, 1, 1).atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
    private var min by mutableStateOf<Long?>(null)
    private val saved = mutableListOf<String>()

    private fun ComposeUiTest.show(type: FormInputType, value: String) {
        setContent {
            val state = FormInputDateTimePickerState(
                id = "d", labelRes = null, placeholderRes = null, type = type, label = "When", value = value, minDateMillis = min,
            )
            if (type == FormInputType.DATE_PICKER) {
                FormInputDatePickerField(state, onValueChange = { saved += it.value })
            } else {
                FormInputDateTimePickerField(state, onValueChange = { saved += it.value })
            }
        }
        onNodeWithText("When").performClick()
    }

    private fun ComposeUiTest.moveMinimum(to: Long) {
        min = to
        waitForIdle()
    }

    @Test
    fun dateFieldWithoutAValueKeepsTheDayItOpenedOn() = runComposeUiTest {
        show(FormInputType.DATE_PICKER, "")
        moveMinimum(farFuture)
        onNodeWithText("OK").performClick()

        assertTrue(saved.single() < "2090", "saved ${saved.single()}")
    }

    @Test
    fun dateFieldWithAValueKeepsTheNewPick() = runComposeUiTest {
        show(FormInputType.DATE_PICKER, "2030-05-15")
        onNode(hasText("May 16, 2030", substring = true)).performClick()
        moveMinimum(earlier)
        onNodeWithText("OK").performClick()

        assertTrue(saved.single() == "2030-05-16", "saved ${saved.single()}")
    }

    @Test
    fun dateTimeFieldWithoutAValueKeepsTheDayWithTheTimeDialogOpen() = runComposeUiTest {
        show(FormInputType.DATE_TIME_PICKER, "")
        onNodeWithText("Next").performClick()
        moveMinimum(farFuture)
        onNodeWithText("OK").performClick()

        assertTrue(saved.single() < "2090", "saved ${saved.single()}")
    }

    @Test
    fun dateTimeFieldWithAValueKeepsTheNewPickWithTheTimeDialogOpen() = runComposeUiTest {
        show(FormInputType.DATE_TIME_PICKER, "2030-05-15 10:00")
        onNode(hasText("May 16, 2030", substring = true)).performClick()
        onNodeWithText("Next").performClick()
        moveMinimum(earlier)
        onNodeWithText("OK").performClick()

        assertTrue(saved.single().startsWith("2030-05-16"), "saved ${saved.single()}")
    }
}
