package com.micalculadora.app.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.micalculadora.app.R
import com.micalculadora.app.ui.theme.LocalPalette
import com.micalculadora.app.ui.theme.Nunito

/** Operación pequeña arriba y resultado grande debajo, alineados a la derecha. */
@Composable
fun Display(state: CalculatorUiState, resultSize: Dp, modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    Column(modifier, horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.Bottom) {
        val spokenExpression = stringResource(R.string.spoken_expression, state.expressionText)
        FittedText(
            text = state.expressionText,
            description = spokenExpression.takeIf { state.expressionText.isNotEmpty() },
            announce = false,
            color = palette.textSecondary,
            maxSize = resultSize * 0.46f,
            minSize = 15.dp,
            weight = FontWeight.Medium,
        )
        Spacer(Modifier.height(4.dp))
        val error = state.error
        if (error != null) {
            val size = with(LocalDensity.current) { (resultSize * 0.48f).toSp() }
            Text(
                text = error.message,
                color = palette.error,
                fontSize = size,
                lineHeight = size * 1.2f,
                fontFamily = Nunito,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                maxLines = 2,
                modifier = Modifier.fillMaxWidth().clearAndSetSemantics {
                    contentDescription = error.message
                    liveRegion = LiveRegionMode.Assertive
                },
            )
        } else {
            FittedText(
                text = if (state.resultText.isEmpty()) "=" else "=" + state.resultText,
                description = if (state.resultText.isEmpty()) {
                    stringResource(R.string.spoken_no_result)
                } else {
                    stringResource(R.string.spoken_result, state.resultText)
                },
                announce = state.evaluated,
                color = palette.text,
                maxSize = resultSize,
                minSize = 16.dp,
                weight = FontWeight.Bold,
            )
        }
    }
}

/**
 * Texto de una línea que se reduce hasta caber. Si ni con [minSize] cabe, se puede deslizar
 * y se ve siempre el final, que es donde se escribe.
 */
@Composable
private fun FittedText(
    text: String,
    description: String?,
    announce: Boolean,
    color: Color,
    maxSize: Dp,
    minSize: Dp,
    weight: FontWeight,
) {
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(
        contentAlignment = Alignment.CenterEnd,
        modifier = Modifier
            .fillMaxWidth()
            .height(maxSize * 1.3f)
            .clearAndSetSemantics {
                if (description != null) contentDescription = description
                if (announce) liveRegion = LiveRegionMode.Polite
            },
    ) {
        val available = constraints.maxWidth
        val fontSize = remember(text, available, maxSize, minSize, density) {
            with(density) {
                val style = TextStyle(fontFamily = Nunito, fontWeight = weight, fontSize = maxSize.toSp())
                val width = measurer.measure(text, style, softWrap = false, maxLines = 1).size.width
                val scale = if (width > available) available * 0.99f / width else 1f
                (maxSize * scale).coerceAtLeast(minSize).toSp()
            }
        }
        val scroll = rememberScrollState()
        LaunchedEffect(text, scroll.maxValue) { scroll.scrollTo(scroll.maxValue) }
        Text(
            text = text,
            color = color,
            fontSize = fontSize,
            fontFamily = Nunito,
            fontWeight = weight,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.horizontalScroll(scroll),
        )
    }
}
