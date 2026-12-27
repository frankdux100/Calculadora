package com.micalculadora.app.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.micalculadora.app.R
import com.micalculadora.app.domain.Symbols
import com.micalculadora.app.ui.theme.LocalPalette

private enum class KeyStyle { NUMBER, FUNCTION, OPERATOR, EQUALS }

private data class KeySpec(
    val label: String,
    @param:StringRes val description: Int,
    val action: CalcAction,
    val style: KeyStyle,
    @param:DrawableRes val icon: Int? = null,
)

private fun digit(value: Char, @StringRes description: Int) =
    KeySpec(value.toString(), description, CalcAction.Digit(value), KeyStyle.NUMBER)

private fun operator(symbol: Char, @StringRes description: Int) =
    KeySpec(symbol.toString(), description, CalcAction.Operator(symbol), KeyStyle.OPERATOR)

private fun function(label: String, @StringRes description: Int, action: CalcAction, @DrawableRes icon: Int? = null) =
    KeySpec(label, description, action, KeyStyle.FUNCTION, icon)

private val firstRow = listOf(
    function("AC", R.string.key_clear, CalcAction.Clear),
    function("±", R.string.key_sign, CalcAction.ToggleSign),
    function("%", R.string.key_percent, CalcAction.Percent),
    function("⌫", R.string.key_backspace, CalcAction.Backspace, R.drawable.ic_backspace),
)

private val middleRows = listOf(
    listOf(
        digit('7', R.string.key_7),
        digit('8', R.string.key_8),
        digit('9', R.string.key_9),
        operator(Symbols.DIVIDE, R.string.key_divide),
    ),
    listOf(
        digit('4', R.string.key_4),
        digit('5', R.string.key_5),
        digit('6', R.string.key_6),
        operator(Symbols.TIMES, R.string.key_times),
    ),
    listOf(
        digit('1', R.string.key_1),
        digit('2', R.string.key_2),
        digit('3', R.string.key_3),
        operator(Symbols.MINUS, R.string.key_minus),
    ),
)

private val lastRow = listOf(
    digit('0', R.string.key_0),
    KeySpec(".", R.string.key_point, CalcAction.DecimalPoint, KeyStyle.NUMBER),
    operator(Symbols.PLUS, R.string.key_plus),
)

private val equalsKey = KeySpec("=", R.string.key_equals, CalcAction.Equals, KeyStyle.EQUALS)

private val scientificRows = listOf(
    listOf(
        function("sin", R.string.key_sin, CalcAction.Open(Symbols.SIN)),
        function("cos", R.string.key_cos, CalcAction.Open(Symbols.COS)),
        function("tan", R.string.key_tan, CalcAction.Open(Symbols.TAN)),
        function("√", R.string.key_root, CalcAction.Open(Symbols.ROOT)),
    ),
    listOf(
        function("x²", R.string.key_square, CalcAction.Square),
        function("π", R.string.key_pi, CalcAction.Pi),
        function("(", R.string.key_open, CalcAction.Open("(")),
        function(")", R.string.key_close, CalcAction.CloseParenthesis),
    ),
)

@Composable
fun Keypad(keyHeight: Dp, gap: Dp, onAction: (CalcAction) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
        KeyRow(firstRow, keyHeight * FIRST_ROW_RATIO, gap, onAction)
        middleRows.forEach { KeyRow(it, keyHeight, gap, onAction) }
        // "=" es más alto que el resto de la fila y se extiende hacia abajo.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalAlignment = Alignment.Top,
        ) {
            lastRow.forEach { Key(it, keyHeight, onAction, Modifier.weight(1f).height(keyHeight)) }
            Key(
                spec = equalsKey,
                referenceHeight = keyHeight,
                onAction = onAction,
                modifier = Modifier.weight(1f).height(keyHeight * (1f + EQUALS_EXTRA_RATIO)),
            )
        }
    }
}

@Composable
fun ScientificPanel(keyHeight: Dp, gap: Dp, onAction: (CalcAction) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
        scientificRows.forEach { KeyRow(it, keyHeight, gap, onAction) }
    }
}

@Composable
private fun KeyRow(keys: List<KeySpec>, height: Dp, gap: Dp, onAction: (CalcAction) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
        keys.forEach { Key(it, height, onAction, Modifier.weight(1f).height(height)) }
    }
}

@Composable
private fun Key(spec: KeySpec, referenceHeight: Dp, onAction: (CalcAction) -> Unit, modifier: Modifier) {
    val palette = LocalPalette.current
    CalcButton(
        label = spec.label,
        description = stringResource(spec.description),
        colors = when (spec.style) {
            KeyStyle.NUMBER -> palette.number
            KeyStyle.FUNCTION -> palette.function
            KeyStyle.OPERATOR -> palette.operator
            KeyStyle.EQUALS -> palette.equals
        },
        textSize = when (spec.style) {
            KeyStyle.FUNCTION -> referenceHeight * 0.38f
            KeyStyle.NUMBER -> referenceHeight * 0.40f
            KeyStyle.OPERATOR, KeyStyle.EQUALS -> referenceHeight * 0.44f
        },
        corner = if (referenceHeight >= 48.dp) 18.dp else 16.dp,
        onClick = { onAction(spec.action) },
        modifier = modifier,
        bold = spec.style == KeyStyle.OPERATOR || spec.style == KeyStyle.EQUALS,
        icon = spec.icon,
    )
}
