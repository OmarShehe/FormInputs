package com.omarshehe.forminput.compose.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class EditableStepperTest {
    private var held = 0

    private fun ComposeUiTest.show(start: Int, min: Int = 0, max: Int = 100, maxDigits: Int? = null) {
        held = start
        setContent {
            var value by remember { mutableIntStateOf(start) }
            QuantityStepperControl(
                label = "Guests", value = value, onValueChange = { value = it; held = it }, editable = true,
                minValue = min, maxValue = max, maxDigits = maxDigits,
            )
        }
    }

    private fun ComposeUiTest.type(text: String) {
        onNode(hasSetTextAction()).performTextReplacement(text)
        waitForIdle()
    }

    private fun ComposeUiTest.shows(text: String) = onNode(hasSetTextAction()).assertTextEquals(text)

    @Test
    fun aTypedNumberInRangeIsReported() = runComposeUiTest {
        show(1)
        type("42")

        assertEquals(42, held)
    }

    @Test
    fun clearingAfterDeletingToOneDigitKeepsTheStartingCount() = runComposeUiTest {
        show(50)
        type("5")
        type("")

        assertEquals(50, held)
    }

    @Test
    fun clearingAfterPlusKeepsTheButtonsCount() = runComposeUiTest {
        show(50)
        type("50")
        onNodeWithContentDescription("Increase").performClick()
        type("")

        assertEquals(51, held)
    }

    @Test
    fun zeroIsKeptWhenInRangeAndFallsBackWhenNot() = runComposeUiTest {
        show(3, min = 1)
        type("0")
        assertEquals(3, held)
    }

    @Test
    fun aNumberOverTheMaximumFallsBack() = runComposeUiTest {
        show(3)
        type("101")

        assertEquals(3, held)
    }

    @Test
    fun lettersDecimalsAndOverflowAreRefused() = runComposeUiTest {
        show(7, max = Int.MAX_VALUE)
        listOf("7a", "7.5", "99999999999", "-7").forEach {
            type(it)
            shows("7")
        }
        assertEquals(7, held)
    }

    @Test
    fun aSignedRangeTakesAMinus() = runComposeUiTest {
        show(0, min = -10)
        type("-")
        assertEquals(0, held)
        type("-4")

        assertEquals(-4, held)
    }

    @Test
    fun theDigitLimitStopsTypingButShowsASavedValue() = runComposeUiTest {
        show(1234, max = 9999, maxDigits = 2)
        shows("1234")
        type("12345")
        shows("1234")
        type("123")
        shows("123")
    }

    @Test
    fun buttonsContinueFromATypedValueAndStopAtTheBound() = runComposeUiTest {
        show(1, max = 10)
        type("9")
        onNodeWithContentDescription("Increase").performClick()

        assertEquals(10, held)
        onNodeWithContentDescription("Increase").assertIsNotEnabled()
    }

    @Test
    fun theButtonOnlyControlHasNoTextField() = runComposeUiTest {
        setContent { QuantityStepperControl(label = "Guests", value = 2, onValueChange = {}) }

        onNode(hasSetTextAction()).assertDoesNotExist()
    }
}
