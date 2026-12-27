package com.micalculadora.app.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.micalculadora.app.data.HistoryEntry
import com.micalculadora.app.data.HistoryRepository
import com.micalculadora.app.data.PreferencesHistoryRepository
import com.micalculadora.app.data.PreferencesSettingsRepository
import com.micalculadora.app.data.SettingsRepository
import com.micalculadora.app.domain.AngleMode
import com.micalculadora.app.domain.CalculatorEngine
import com.micalculadora.app.domain.EvalResult
import com.micalculadora.app.domain.ExpressionEditor
import com.micalculadora.app.domain.ExpressionFormatter
import com.micalculadora.app.domain.NumberFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.math.BigDecimal

class CalculatorViewModel(
    private val historyRepository: HistoryRepository,
    private val settingsRepository: SettingsRepository,
    private val savedState: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(
        CalculatorUiState(
            angleMode = settingsRepository.angleMode,
            darkTheme = settingsRepository.darkTheme,
            history = historyRepository.load(),
            scientificOpen = savedState.get<Boolean>(KEY_SCIENTIFIC) ?: false,
        ),
    )
    val state: StateFlow<CalculatorUiState> = _state.asStateFlow()

    private var lastValue: BigDecimal? = null

    init {
        show(savedState.get<String>(KEY_EXPRESSION).orEmpty(), savedState.get<Boolean>(KEY_EVALUATED) ?: false)
    }

    fun onAction(action: CalcAction) {
        val current = _state.value
        when (action) {
            CalcAction.Clear -> show("", evaluated = false)
            CalcAction.Equals -> equals(current)
            CalcAction.Backspace -> show(ExpressionEditor.backspace(current.expression), evaluated = false)
            else -> edit(current, action)
        }
    }

    private fun edit(current: CalculatorUiState, action: CalcAction) {
        val base = baseFor(current, action)
        val updated = when (action) {
            is CalcAction.Digit -> ExpressionEditor.digit(base, action.value)
            is CalcAction.Operator -> ExpressionEditor.operator(base, action.symbol)
            is CalcAction.Open -> ExpressionEditor.open(base, action.text)
            CalcAction.CloseParenthesis -> ExpressionEditor.closeParenthesis(base)
            CalcAction.DecimalPoint -> ExpressionEditor.decimalPoint(base)
            CalcAction.Percent -> ExpressionEditor.percent(base)
            CalcAction.Square -> ExpressionEditor.square(base)
            CalcAction.Pi -> ExpressionEditor.pi(base)
            CalcAction.ToggleSign -> ExpressionEditor.toggleSign(base)
            CalcAction.Backspace, CalcAction.Clear, CalcAction.Equals -> base
        }
        when {
            updated.length > ExpressionEditor.MAX_LENGTH -> notify("La operación es demasiado larga")
            action is CalcAction.Digit && updated == base && ExpressionEditor.isNumberFull(base) ->
                notify("Máximo ${NumberFormatter.MAX_DIGITS} cifras por número")
            // Una tecla sin efecto no debe borrar el resultado que se está viendo.
            current.evaluated && updated == base -> Unit
            else -> show(updated, evaluated = false)
        }
    }

    /** Tras "=", un número empieza de cero y un operador continúa desde el resultado. */
    private fun baseFor(current: CalculatorUiState, action: CalcAction): String {
        if (!current.evaluated) return current.expression
        val startsNew = action is CalcAction.Digit || action is CalcAction.Open ||
            action == CalcAction.DecimalPoint || action == CalcAction.Pi
        val value = lastValue
        return when {
            startsNew -> ""
            value != null -> NumberFormatter.toExpression(value)
            else -> current.expression
        }
    }

    private fun equals(current: CalculatorUiState) {
        if (current.evaluated) return
        val expression = CalculatorEngine.complete(current.expression) ?: return
        show(expression, evaluated = true)
        val value = lastValue ?: return
        val isOnlyNumber = expression.all { it.isDigit() || it in ".E-~" }
        if (isOnlyNumber) return
        val entry = HistoryEntry(
            id = (current.history.maxOfOrNull { it.id } ?: 0L) + 1,
            expression = expression,
            result = NumberFormatter.toExpression(value),
            angleMode = current.angleMode,
        )
        setHistory((listOf(entry) + current.history).take(MAX_HISTORY))
    }

    fun toggleAngleMode() {
        val mode = if (_state.value.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
        setAngleMode(mode)
        show(_state.value.expression, _state.value.evaluated)
    }

    private fun setAngleMode(mode: AngleMode) {
        settingsRepository.angleMode = mode
        _state.value = _state.value.copy(angleMode = mode)
    }

    fun toggleScientific() {
        val open = !_state.value.scientificOpen
        savedState[KEY_SCIENTIFIC] = open
        _state.value = _state.value.copy(scientificOpen = open)
    }

    fun setDarkTheme(dark: Boolean) {
        settingsRepository.darkTheme = dark
        _state.value = _state.value.copy(darkTheme = dark)
    }

    fun recall(entry: HistoryEntry) {
        setAngleMode(entry.angleMode)
        show(entry.expression, evaluated = true)
    }

    fun clearHistory() = setHistory(emptyList())

    fun noticeShown() {
        _state.value = _state.value.copy(notice = null)
    }

    private fun setHistory(entries: List<HistoryEntry>) {
        historyRepository.save(entries)
        _state.value = _state.value.copy(history = entries)
    }

    private fun notify(text: String) {
        val id = (_state.value.notice?.id ?: 0L) + 1
        _state.value = _state.value.copy(notice = Notice(id, text))
    }

    private fun show(expression: String, evaluated: Boolean) {
        savedState[KEY_EXPRESSION] = expression
        savedState[KEY_EVALUATED] = evaluated
        val hasValue = CalculatorEngine.complete(expression) != null
        val result = if (hasValue) CalculatorEngine.evaluate(expression, _state.value.angleMode) else null
        lastValue = (result as? EvalResult.Success)?.value
        _state.value = _state.value.copy(
            expression = expression,
            expressionText = ExpressionFormatter.format(expression),
            resultText = lastValue?.let(NumberFormatter::format) ?: if (hasValue) "" else "0",
            // Mientras se escribe no se muestran errores: "5÷0" puede ser el inicio de "5÷0.5".
            error = if (evaluated) (result as? EvalResult.Failure)?.error else null,
            evaluated = evaluated,
        )
    }

    companion object {
        const val MAX_HISTORY = 100
        private const val KEY_EXPRESSION = "expresion"
        private const val KEY_EVALUATED = "evaluada"
        private const val KEY_SCIENTIFIC = "cientifica"

        val Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[APPLICATION_KEY])
                CalculatorViewModel(
                    PreferencesHistoryRepository(application),
                    PreferencesSettingsRepository(application),
                    createSavedStateHandle(),
                )
            }
        }
    }
}
