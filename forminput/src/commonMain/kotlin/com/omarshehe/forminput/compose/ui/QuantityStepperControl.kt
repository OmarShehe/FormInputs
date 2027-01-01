package com.omarshehe.forminput.compose.ui

import com.omarshehe.forminput.compose.resources.Res
import com.omarshehe.forminput.compose.resources.quantity_decrease
import com.omarshehe.forminput.compose.resources.quantity_increase
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.TextFieldColors
import com.omarshehe.forminput.compose.ui.model.FormInputFieldStyle
import com.omarshehe.forminput.compose.ui.composables.formInputContainer
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.omarshehe.forminput.compose.ui.utils.Dimens

/**
 * A labelled number stepper: minus and plus buttons around [value], kept between [minValue] and [maxValue]. The two buttons have
 * screen-reader names that [FormInputStrings] can replace. [style], [shape] and [colors] fall back to the form-wide defaults.
 */
@Composable
public fun QuantityStepperControl(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: ImageVector? = null,
    minValue: Int = 0,
    maxValue: Int = 9,
    shape: Shape? = null,
    style: FormInputFieldStyle? = null,
    colors: TextFieldColors? = null,
) {
    StepperBody(
        label = label,
        modifier = modifier,
        description = description,
        icon = icon,
        shape = shape,
        style = style,
        colors = colors,
        canDecrease = value > minValue,
        canIncrease = value < maxValue,
        onDecrease = { onValueChange((value - 1).coerceAtLeast(minValue)) },
        onIncrease = { onValueChange((value + 1).coerceAtMost(maxValue)) },
    ) {
        Text(
            text = value.toString(),
            style = numberStyle(),
            textAlign = TextAlign.Center,
            modifier = Modifier.width(Dimens.fiveGrid),
        )
    }
}

/**
 * The stepper with a number that can also be typed, when [editable] is true; when false it is the button-only control.
 * Each whole number inside [minValue]..[maxValue] is reported as it is typed. While the text is empty, unfinished or outside
 * that range, the value is the one the field held when typing began, or the last one a button set. [maxDigits] limits what can
 * be typed, not what is shown.
 */
@Composable
public fun QuantityStepperControl(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    editable: Boolean,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: ImageVector? = null,
    minValue: Int = 0,
    maxValue: Int = 9,
    shape: Shape? = null,
    style: FormInputFieldStyle? = null,
    colors: TextFieldColors? = null,
    maxDigits: Int? = null,
) {
    if (!editable) {
        QuantityStepperControl(label, value, onValueChange, modifier, description, icon, minValue, maxValue, shape, style, colors)
        return
    }
    var draft by remember { mutableStateOf(TextFieldValue(value.toString())) }
    var fallback by remember { mutableIntStateOf(value) }
    var reported by remember { mutableIntStateOf(value) }
    var focused by remember { mutableStateOf(false) }

    // A value the app sets itself replaces what is being typed.
    LaunchedEffect(value) {
        if (value != reported) {
            reported = value
            fallback = value
            draft = TextFieldValue(value.toString())
        }
    }

    fun report(next: Int) {
        reported = next
        if (next != value) onValueChange(next)
    }

    fun step(next: Int) {
        fallback = next
        draft = TextFieldValue(next.toString(), selection = TextRange(next.toString().length))
        report(next)
    }

    StepperBody(
        label = label,
        modifier = modifier,
        description = description,
        icon = icon,
        shape = shape,
        style = style,
        colors = colors,
        canDecrease = value > minValue,
        canIncrease = value < maxValue,
        onDecrease = { step((value - 1).coerceAtLeast(minValue)) },
        onIncrease = { step((value + 1).coerceAtMost(maxValue)) },
    ) {
        BasicTextField(
            value = draft,
            onValueChange = onValueChange@{ next ->
                if (next.text == draft.text) {
                    draft = next
                    return@onValueChange
                }
                if (!isTypeable(next.text, draft.text, minValue, maxDigits)) return@onValueChange
                draft = next
                report(next.text.toIntOrNull()?.takeIf { it in minValue..maxValue } ?: fallback)
            },
            singleLine = true,
            textStyle = numberStyle().copy(textAlign = TextAlign.Center),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .width(IntrinsicSize.Min)
                .widthIn(min = Dimens.fiveGrid)
                .onFocusChanged {
                    if (it.isFocused == focused) return@onFocusChanged
                    focused = it.isFocused
                    if (focused) fallback = value else draft = TextFieldValue(value.toString())
                }
                .semantics { contentDescription = label },
        )
    }
}

/** Whether [text] may replace [previous]: digits, a leading minus for a signed range, and no more than an Int or [maxDigits] holds. */
private fun isTypeable(text: String, previous: String, minValue: Int, maxDigits: Int?): Boolean {
    if (text.isEmpty() || (text == "-" && minValue < 0)) return true
    val digits = text.removePrefix("-")
    if (digits.isEmpty() || !digits.all { it in '0'..'9' }) return false
    if (text.startsWith("-") && minValue >= 0) return false
    if (text.toIntOrNull() == null) return false
    // A longer number that was already there can still be shortened.
    return maxDigits == null || digits.length <= maxDigits || digits.length < previous.removePrefix("-").length
}

@Composable
private fun numberStyle(): TextStyle =
    MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

@Composable
private fun StepperBody(
    label: String,
    modifier: Modifier,
    description: String?,
    icon: ImageVector?,
    shape: Shape?,
    style: FormInputFieldStyle?,
    colors: TextFieldColors?,
    canDecrease: Boolean,
    canIncrease: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    number: @Composable () -> Unit,
) {
    val boxShape = shape ?: LocalFormInputDefaults.current.shape ?: RoundedCornerShape(Dimens.oneAndHalfGrid)
    Box(
        modifier = modifier.formInputContainer(
            shape = boxShape,
            style = style,
            colors = colors,
            hasError = false,
            defaultBorder = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
            defaultBackground = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Row(
            modifier = Modifier.padding(Dimens.twoGrid),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                border = BorderStroke(Dimens.stroke, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            ) {
                IconButton(
                    onClick = onDecrease,
                    enabled = canDecrease,
                    modifier = Modifier.size(Dimens.fiveGrid),
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                    ),
                ) {
                    Icon(
                        Icons.Default.Remove,
                        contentDescription = formInputString(FormInputStrings::quantityDecrease, Res.string.quantity_decrease),
                        modifier = Modifier.size(Dimens.twoAndHalfGrid),
                    )
                }
            }

            number()

            Surface(
                shape = CircleShape,
                border = BorderStroke(Dimens.stroke, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
            ) {
                IconButton(
                    onClick = onIncrease,
                    enabled = canIncrease,
                    modifier = Modifier.size(Dimens.fiveGrid),
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary,
                        disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                    ),
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = formInputString(FormInputStrings::quantityIncrease, Res.string.quantity_increase),
                        modifier = Modifier.size(Dimens.twoAndHalfGrid),
                    )
                }
            }

            Spacer(Modifier.width(Dimens.twoGrid))

            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(Dimens.fiveGrid)
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(Dimens.oneGrid),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null, // decorative: the visible label names the control
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(Dimens.threeGrid),
                    )
                }
                Spacer(Modifier.width(Dimens.oneAndHalfGrid))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (description != null) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
