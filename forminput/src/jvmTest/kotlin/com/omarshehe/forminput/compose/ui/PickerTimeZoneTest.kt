package com.omarshehe.forminput.compose.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.omarshehe.forminput.compose.ui.model.FormInputDateTimePickerState
import com.omarshehe.forminput.compose.ui.model.FormInputType
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.asTimeZone
import kotlinx.datetime.toLocalDateTime

/** An empty field opens on the day and time of the zone it is given, not the device's. */
@OptIn(ExperimentalTestApi::class)
class PickerTimeZoneTest {
    // Fourteen hours ahead and twelve behind: whatever the device says, at least one of them is on another day.
    private val zones = listOf(14, -12).map { UtcOffset(hours = it).asTimeZone() }

    private fun now(zone: TimeZone) = Clock.System.now().toLocalDateTime(zone)

    private fun state(type: FormInputType) =
        FormInputDateTimePickerState(id = "d", labelRes = null, placeholderRes = null, type = type, label = "When")

    @Test
    fun dateFieldOpensOnTheZonesDay() = zones.forEach { zone ->
        runComposeUiTest {
            var saved = ""
            setContent { FormInputDatePickerField(state(FormInputType.DATE_PICKER), onValueChange = { saved = it.value }, timeZone = zone) }
            onNodeWithText("When").performClick()
            onNodeWithText("OK").performClick()

            assertTrue(saved == now(zone).date.toString(), "saved $saved, zone day ${now(zone).date}")
        }
    }

    @Test
    fun dateTimeFieldOpensOnTheZonesDayAndHour() = zones.forEach { zone ->
        runComposeUiTest {
            var saved = ""
            setContent { FormInputDateTimePickerField(state(FormInputType.DATE_TIME_PICKER), onValueChange = { saved = it.value }, timeZone = zone) }
            val before = now(zone)
            onNodeWithText("When").performClick()
            onNodeWithText("Next").performClick()
            onNodeWithText("OK").performClick()
            val expected = listOf(before, now(zone)).map { "${it.date} ${it.hour.toString().padStart(2, '0')}" }

            assertTrue(expected.any { saved.startsWith(it) }, "saved $saved, expected $expected")
        }
    }
}
