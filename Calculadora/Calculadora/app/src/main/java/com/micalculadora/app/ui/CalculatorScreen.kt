package com.micalculadora.app.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.micalculadora.app.R
import com.micalculadora.app.data.HistoryEntry
import com.micalculadora.app.domain.AngleMode
import com.micalculadora.app.ui.theme.LocalPalette
import com.micalculadora.app.ui.theme.Nunito

/** Lo que la pantalla puede pedirle al ViewModel. */
class CalculatorActions(
    val onKey: (CalcAction) -> Unit,
    val onToggleScientific: () -> Unit,
    val onToggleAngleMode: () -> Unit,
    val onToggleTheme: () -> Unit,
    val onRecall: (HistoryEntry) -> Unit,
    val onClearHistory: () -> Unit,
    val onNoticeShown: () -> Unit,
)

@Composable
fun CalculatorScreen(state: CalculatorUiState, dark: Boolean, actions: CalculatorActions) {
    val palette = LocalPalette.current
    var historyOpen by rememberSaveable { mutableStateOf(false) }

    val context = LocalContext.current
    LaunchedEffect(state.notice) {
        state.notice?.let {
            Toast.makeText(context, it.text, Toast.LENGTH_SHORT).show()
            actions.onNoticeShown()
        }
    }

    BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(Brush.verticalGradient(listOf(palette.backgroundTop, palette.backgroundBottom)))
                // Brillo azul de la esquina superior derecha: solo se ve en el modo oscuro.
                val glowCenter = Offset(size.width * 0.88f, 0f)
                val glowColors = listOf(palette.glow, palette.glow.copy(alpha = 0f))
                drawRect(Brush.radialGradient(glowColors, glowCenter, size.minDimension * 0.85f))
            }
            .safeDrawingPadding(),
    ) {
        val layout = calculateLayout(maxWidth, maxHeight, state.scientificOpen)
        val keyHeight by animateDpAsState(layout.keyHeight, label = "alto de tecla")
        val topBar = @Composable {
            TopBar(state, dark, actions, onOpenHistory = { historyOpen = true })
        }
        if (layout.twoPane) {
            Row(
                modifier = Modifier.width(layout.contentWidth).fillMaxHeight().padding(layout.padding),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    topBar()
                    Display(
                        state = state,
                        resultSize = layout.resultSize,
                        modifier = Modifier.fillMaxWidth().weight(1f).padding(bottom = 12.dp),
                    )
                    ScientificSection(state, layout, actions)
                }
                Spacer(Modifier.width(layout.padding * 2))
                Keypad(keyHeight, layout.gap, actions.onKey, Modifier.width(layout.keypadWidth))
            }
        } else {
            Column(
                modifier = Modifier
                    .width(layout.contentWidth)
                    .fillMaxHeight()
                    .padding(start = layout.padding, end = layout.padding, bottom = layout.padding),
            ) {
                topBar()
                Display(
                    state = state,
                    resultSize = layout.resultSize,
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(bottom = layout.gap * 1.5f),
                )
                ScientificSection(state, layout, actions, bottomSpace = true)
                Keypad(keyHeight, layout.gap, actions.onKey)
            }
        }
    }

    if (historyOpen) {
        HistorySheet(
            entries = state.history,
            onSelect = {
                historyOpen = false
                actions.onRecall(it)
            },
            onClear = actions.onClearHistory,
            onDismiss = { historyOpen = false },
        )
    }
}

@Composable
private fun ScientificSection(
    state: CalculatorUiState,
    layout: CalculatorLayout,
    actions: CalculatorActions,
    bottomSpace: Boolean = false,
) {
    AnimatedVisibility(
        visible = state.scientificOpen,
        enter = expandVertically(clip = false) + fadeIn(),
        exit = shrinkVertically(clip = false) + fadeOut(),
    ) {
        ScientificPanel(
            keyHeight = layout.scientificKeyHeight,
            gap = layout.gap,
            onAction = actions.onKey,
            modifier = Modifier.padding(bottom = if (bottomSpace) layout.gap else 0.dp),
        )
    }
}

@Composable
private fun TopBar(
    state: CalculatorUiState,
    dark: Boolean,
    actions: CalculatorActions,
    onOpenHistory: () -> Unit,
) {
    val palette = LocalPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().height(TOP_BAR_HEIGHT),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundButton(
            description = stringResource(
                if (state.scientificOpen) R.string.scientific_close else R.string.scientific_open,
            ),
            onClick = actions.onToggleScientific,
            selected = state.scientificOpen,
        ) { color -> ButtonText("f(x)", color) }
        AnimatedVisibility(visible = state.scientificOpen, enter = fadeIn(), exit = fadeOut()) {
            val degrees = state.angleMode == AngleMode.DEG
            RoundButton(
                description = stringResource(if (degrees) R.string.angle_deg else R.string.angle_rad),
                onClick = actions.onToggleAngleMode,
            ) { color -> ButtonText(state.angleMode.name, color) }
        }
        Spacer(Modifier.weight(1f))
        RoundButton(stringResource(R.string.history_open), onOpenHistory) { color ->
            Icon(
                painter = painterResource(R.drawable.ic_history),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = color,
            )
        }
        RoundButton(
            description = stringResource(if (dark) R.string.theme_to_light else R.string.theme_to_dark),
            onClick = actions.onToggleTheme,
        ) {
            AnimatedContent(
                targetState = dark,
                transitionSpec = { (fadeIn() + scaleIn()) togetherWith (fadeOut() + scaleOut()) },
                label = "sol y luna",
            ) { isDark ->
                Icon(
                    painter = painterResource(if (isDark) R.drawable.ic_sun else R.drawable.ic_moon),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = palette.function.content,
                )
            }
        }
    }
}

@Composable
private fun RoundButton(
    description: String,
    onClick: () -> Unit,
    selected: Boolean = false,
    content: @Composable (Color) -> Unit,
) {
    val palette = LocalPalette.current
    val colors = if (selected) palette.equals else palette.function
    // Zona táctil de 48 dp con un círculo visible de 42 dp.
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(colors.top, colors.bottom)))
                .border(1.dp, colors.border, CircleShape),
        ) { content(colors.content) }
    }
}

@Composable
private fun ButtonText(text: String, color: Color) {
    Text(
        text = text,
        color = color,
        fontSize = with(LocalDensity.current) { 14.dp.toSp() },
        fontFamily = Nunito,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        softWrap = false,
        modifier = Modifier.clearAndSetSemantics { },
    )
}
