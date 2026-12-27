package com.micalculadora.app.ui

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min

/** Medidas de la pantalla, calculadas a partir del espacio disponible. */
data class CalculatorLayout(
    val twoPane: Boolean,
    val padding: Dp,
    val gap: Dp,
    val contentWidth: Dp,
    val keypadWidth: Dp,
    val keyHeight: Dp,
    val scientificKeyHeight: Dp,
    val resultSize: Dp,
)

/** Alto de cada parte del teclado respecto a una tecla normal. */
const val FIRST_ROW_RATIO = 0.72f
const val EQUALS_EXTRA_RATIO = 0.85f
private const val SCIENTIFIC_RATIO = 0.66f
private const val KEYPAD_ROWS = FIRST_ROW_RATIO + 4f + EQUALS_EXTRA_RATIO

val TOP_BAR_HEIGHT = 56.dp

fun calculateLayout(width: Dp, height: Dp, scientificOpen: Boolean): CalculatorLayout =
    if (width > height && width >= 480.dp) {
        twoPaneLayout(width, height)
    } else {
        portraitLayout(width, height, scientificOpen)
    }

private fun portraitLayout(width: Dp, height: Dp, scientificOpen: Boolean): CalculatorLayout {
    val compact = width < 360.dp || height < 560.dp
    val padding = if (compact) 12.dp else 18.dp
    val gap = if (compact) 8.dp else 12.dp
    val contentWidth = min(width, 600.dp)
    val keyWidth = (contentWidth - padding * 2 - gap * 3) / 4
    val displayMinimum = if (compact) 88.dp else 132.dp
    val rows = KEYPAD_ROWS + if (scientificOpen) SCIENTIFIC_RATIO * 2 else 0f
    val gaps = gap * if (scientificOpen) 6 else 4
    val available = (height - TOP_BAR_HEIGHT - displayMinimum - padding - gaps) / rows
    val keyHeight = min(min(available, keyWidth * 0.97f), 96.dp).coerceAtLeast(26.dp)
    return CalculatorLayout(
        twoPane = false,
        padding = padding,
        gap = gap,
        contentWidth = contentWidth,
        keypadWidth = contentWidth - padding * 2,
        keyHeight = keyHeight,
        scientificKeyHeight = keyHeight * SCIENTIFIC_RATIO,
        resultSize = when {
            compact -> 40.dp
            width >= 600.dp -> 76.dp
            else -> 56.dp
        },
    )
}

private fun twoPaneLayout(width: Dp, height: Dp): CalculatorLayout {
    val compact = height < 480.dp
    val padding = if (compact) 10.dp else 24.dp
    val gap = if (compact) 8.dp else 14.dp
    val contentWidth = min(width, 1200.dp)
    val keyHeight = min((height - padding * 2 - gap * 4) / KEYPAD_ROWS, 96.dp).coerceAtLeast(26.dp)
    val keypadWidth = min((contentWidth - padding * 3) * 0.52f, keyHeight * 6f + gap * 3)
    return CalculatorLayout(
        twoPane = true,
        padding = padding,
        gap = gap,
        contentWidth = contentWidth,
        keypadWidth = keypadWidth,
        keyHeight = keyHeight,
        scientificKeyHeight = min(keyHeight * 0.8f, 64.dp),
        resultSize = if (compact) 42.dp else 64.dp,
    )
}
