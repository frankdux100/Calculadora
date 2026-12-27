package com.micalculadora.app.ui

import android.view.HapticFeedbackConstants
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.micalculadora.app.ui.theme.KeyColors
import com.micalculadora.app.ui.theme.LocalPalette
import com.micalculadora.app.ui.theme.Nunito

/** Botón del teclado: fondo translúcido, sombra suave, vibración y animación al pulsar. */
@Composable
fun CalcButton(
    label: String,
    description: String,
    colors: KeyColors,
    textSize: Dp,
    corner: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    bold: Boolean = false,
    @DrawableRes icon: Int? = null,
) {
    val view = LocalView.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = if (pressed) Spring.StiffnessHigh else Spring.StiffnessMedium,
        ),
        label = "pulsación",
    )
    val shape = RoundedCornerShape(corner)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .graphicsLayer {
                scaleX = 1f - 0.07f * press
                scaleY = 1f - 0.07f * press
            }
            .softShadow(LocalPalette.current.shadow, corner)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(colors.top, colors.bottom)))
            .background(colors.content.copy(alpha = 0.14f * press.coerceIn(0f, 1f)))
            .border(1.dp, colors.border, shape)
            .clickable(interactionSource = interaction, indication = null, role = Role.Button) {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                onClick()
            }
            .semantics { contentDescription = description },
    ) {
        if (icon != null) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = colors.content,
                modifier = Modifier.size(textSize * 1.1f),
            )
        } else {
            // El tamaño depende de la tecla y no del ajuste de letra: así nunca se corta.
            val fontSize = with(LocalDensity.current) { textSize.toSp() }
            Text(
                text = label,
                color = colors.content,
                fontSize = fontSize,
                lineHeight = fontSize,
                fontFamily = Nunito,
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.clearAndSetSemantics { },
            )
        }
    }
}

private const val SHADOW_STEPS = 7

/**
 * Sombra difusa dibujada solo por fuera del botón. La elevación normal de Android se vería
 * a través del fondo translúcido y ensuciaría el efecto vidrio.
 */
fun Modifier.softShadow(color: Color, corner: Dp, blur: Dp = 9.dp, offsetY: Dp = 4.dp): Modifier =
    drawWithCache {
        val radius = corner.toPx()
        val outline = Path().apply {
            addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(radius, radius)))
        }
        val layer = color.copy(alpha = color.alpha / SHADOW_STEPS)
        onDrawBehind {
            clipPath(outline, ClipOp.Difference) {
                for (step in 0 until SHADOW_STEPS) {
                    val spread = blur.toPx() * step / (SHADOW_STEPS - 1)
                    drawRoundRect(
                        color = layer,
                        topLeft = Offset(-spread, offsetY.toPx() - spread),
                        size = Size(size.width + spread * 2, size.height + spread * 2),
                        cornerRadius = CornerRadius(radius + spread, radius + spread),
                    )
                }
            }
        }
    }
