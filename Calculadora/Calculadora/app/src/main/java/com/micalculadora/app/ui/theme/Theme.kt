package com.micalculadora.app.ui.theme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.micalculadora.app.R

val Nunito = FontFamily(
    Font(R.font.nunito_medium, FontWeight.Medium),
    Font(R.font.nunito_bold, FontWeight.Bold),
)

private val defaults = Typography()
private val typography = Typography(
    titleLarge = defaults.titleLarge.copy(fontFamily = Nunito, fontWeight = FontWeight.Bold),
    headlineSmall = defaults.headlineSmall.copy(fontFamily = Nunito, fontWeight = FontWeight.Bold),
    bodyLarge = defaults.bodyLarge.copy(fontFamily = Nunito, fontWeight = FontWeight.Medium),
    bodyMedium = defaults.bodyMedium.copy(fontFamily = Nunito, fontWeight = FontWeight.Medium),
    labelLarge = defaults.labelLarge.copy(fontFamily = Nunito, fontWeight = FontWeight.Bold),
)

private const val THEME_ANIMATION_MS = 450

@Composable
fun CalculadoraTheme(dark: Boolean, content: @Composable () -> Unit) {
    val progress by animateFloatAsState(
        targetValue = if (dark) 1f else 0f,
        animationSpec = tween(THEME_ANIMATION_MS),
        label = "tema",
    )
    val palette = lerp(LightPalette, DarkPalette, progress)
    val base = if (dark) darkColorScheme() else lightColorScheme()
    val colorScheme = base.copy(
        primary = palette.operator.content,
        surface = palette.sheet,
        onSurface = palette.text,
        onSurfaceVariant = palette.textSecondary,
        surfaceContainerLow = palette.sheet,
        surfaceContainerHigh = palette.sheet,
    )
    CompositionLocalProvider(LocalPalette provides palette) {
        MaterialTheme(colorScheme = colorScheme, typography = typography, content = content)
    }
}
