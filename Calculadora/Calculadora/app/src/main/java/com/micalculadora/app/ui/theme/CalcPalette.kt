package com.micalculadora.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/** Colores de un tipo de botón. [top] y [bottom] forman el degradado del fondo. */
@Immutable
data class KeyColors(val top: Color, val bottom: Color, val content: Color, val border: Color)

@Immutable
data class CalcPalette(
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val glow: Color,
    val text: Color,
    val textSecondary: Color,
    val error: Color,
    val number: KeyColors,
    val function: KeyColors,
    val operator: KeyColors,
    val equals: KeyColors,
    val shadow: Color,
    val sheet: Color,
    val card: Color,
)

val LightPalette = CalcPalette(
    backgroundTop = Color(0xFFF0F4F9),
    backgroundBottom = Color(0xFF8FBFE0),
    glow = Color(0x00FFFFFF),
    text = Color(0xFF14202E),
    textSecondary = Color(0xFF34495C),
    error = Color(0xFFB3261E),
    number = KeyColors(Color(0xE6FFFFFF), Color(0x9EFFFFFF), Color(0xFF3F6478), Color(0xB3FFFFFF)),
    function = KeyColors(Color(0x99FFFFFF), Color(0x6BFFFFFF), Color(0xFF2B4C61), Color(0x99FFFFFF)),
    operator = KeyColors(Color(0x8CFFFFFF), Color(0x5CFFFFFF), Color(0xFF0B4078), Color(0x99FFFFFF)),
    equals = KeyColors(Color(0xFF0F7FD6), Color(0xFF0F7FD6), Color.White, Color(0x33FFFFFF)),
    shadow = Color(0x382F6A96),
    sheet = Color(0xFFF0F4F9),
    card = Color.White,
)

val DarkPalette = CalcPalette(
    backgroundTop = Color(0xFF0E1319),
    backgroundBottom = Color(0xFF0E1319),
    glow = Color(0x66135E99),
    text = Color.White,
    textSecondary = Color(0xFFB4C0CC),
    error = Color(0xFFFF9B94),
    number = KeyColors(Color(0xFF1E242C), Color(0xFF1E242C), Color.White, Color(0x12FFFFFF)),
    function = KeyColors(Color(0xFF1E242C), Color(0xFF1E242C), Color(0xFFD5DEE7), Color(0x12FFFFFF)),
    operator = KeyColors(Color(0xFF12303F), Color(0xFF12303F), Color(0xFF6DB8F0), Color(0x146DB8F0)),
    equals = KeyColors(Color(0xFF1583E6), Color(0xFF1583E6), Color.White, Color(0x26FFFFFF)),
    shadow = Color(0x80000000),
    sheet = Color(0xFF161C24),
    card = Color(0xFF1E242C),
)

/** Mezcla dos paletas: 0 es [a] y 1 es [b]. Anima todos los colores a la vez. */
fun lerp(a: CalcPalette, b: CalcPalette, t: Float) = CalcPalette(
    backgroundTop = lerp(a.backgroundTop, b.backgroundTop, t),
    backgroundBottom = lerp(a.backgroundBottom, b.backgroundBottom, t),
    glow = lerp(a.glow, b.glow, t),
    text = lerp(a.text, b.text, t),
    textSecondary = lerp(a.textSecondary, b.textSecondary, t),
    error = lerp(a.error, b.error, t),
    number = lerp(a.number, b.number, t),
    function = lerp(a.function, b.function, t),
    operator = lerp(a.operator, b.operator, t),
    equals = lerp(a.equals, b.equals, t),
    shadow = lerp(a.shadow, b.shadow, t),
    sheet = lerp(a.sheet, b.sheet, t),
    card = lerp(a.card, b.card, t),
)

private fun lerp(a: KeyColors, b: KeyColors, t: Float) = KeyColors(
    top = lerp(a.top, b.top, t),
    bottom = lerp(a.bottom, b.bottom, t),
    content = lerp(a.content, b.content, t),
    border = lerp(a.border, b.border, t),
)

val LocalPalette = staticCompositionLocalOf { LightPalette }
