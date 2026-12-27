package com.micalculadora.app.ui

import com.micalculadora.app.data.HistoryEntry
import com.micalculadora.app.domain.AngleMode
import com.micalculadora.app.domain.CalcError

data class CalculatorUiState(
    /** Expresión en formato interno. */
    val expression: String = "",
    /** Expresión lista para mostrar. */
    val expressionText: String = "",
    /** Resultado en vivo o final, sin "=". Vacío si todavía no se puede calcular. */
    val resultText: String = "0",
    val error: CalcError? = null,
    /** Verdadero después de pulsar "=". */
    val evaluated: Boolean = false,
    val angleMode: AngleMode = AngleMode.DEG,
    val scientificOpen: Boolean = false,
    val history: List<HistoryEntry> = emptyList(),
    /** null: usar el tema del sistema. */
    val darkTheme: Boolean? = null,
    val notice: Notice? = null,
)

/** Aviso breve. El id permite repetir el mismo texto. */
data class Notice(val id: Long, val text: String)

/** Todo lo que se puede pulsar en el teclado. */
sealed interface CalcAction {
    data class Digit(val value: Char) : CalcAction
    data class Operator(val symbol: Char) : CalcAction
    data class Open(val text: String) : CalcAction
    data object CloseParenthesis : CalcAction
    data object DecimalPoint : CalcAction
    data object Percent : CalcAction
    data object Square : CalcAction
    data object Pi : CalcAction
    data object ToggleSign : CalcAction
    data object Backspace : CalcAction
    data object Clear : CalcAction
    data object Equals : CalcAction
}
