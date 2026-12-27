package com.micalculadora.app

import androidx.lifecycle.SavedStateHandle
import com.micalculadora.app.data.HistoryCodec
import com.micalculadora.app.data.HistoryEntry
import com.micalculadora.app.data.HistoryRepository
import com.micalculadora.app.data.SettingsRepository
import com.micalculadora.app.domain.AngleMode
import com.micalculadora.app.domain.CalcError
import com.micalculadora.app.ui.CalcAction
import com.micalculadora.app.ui.CalculatorViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CalculatorViewModelTest {
    private class FakeHistory : HistoryRepository {
        var text = ""
        override fun load() = HistoryCodec.decode(text)
        override fun save(entries: List<HistoryEntry>) { text = HistoryCodec.encode(entries) }
    }

    private class FakeSettings : SettingsRepository {
        override var darkTheme: Boolean? = null
        override var angleMode = AngleMode.DEG
    }

    private val history = FakeHistory()
    private val settings = FakeSettings()
    private val savedState = SavedStateHandle()
    private fun viewModel(saved: SavedStateHandle = savedState) = CalculatorViewModel(history, settings, saved)

    private fun action(key: Char): CalcAction = when (key) {
        in '0'..'9' -> CalcAction.Digit(key)
        '.' -> CalcAction.DecimalPoint
        '+', '−', '×', '÷' -> CalcAction.Operator(key)
        '%' -> CalcAction.Percent
        '²' -> CalcAction.Square
        'π' -> CalcAction.Pi
        'n' -> CalcAction.ToggleSign
        '<' -> CalcAction.Backspace
        '=' -> CalcAction.Equals
        'C' -> CalcAction.Clear
        '(' -> CalcAction.Open("(")
        ')' -> CalcAction.CloseParenthesis
        's' -> CalcAction.Open("sin(")
        't' -> CalcAction.Open("tan(")
        else -> CalcAction.Open("√(")
    }

    private fun CalculatorViewModel.type(keys: String) = apply { keys.forEach { onAction(action(it)) } }
    private val CalculatorViewModel.result get() = state.value.resultText

    @Test fun resultadoEnVivo() {
        val vm = viewModel()
        assertEquals("0", vm.result)
        assertEquals("2", vm.type("2").result)
        assertEquals("2", vm.type("+").result)
        assertEquals("5", vm.type("3").result)
        assertEquals("14", vm.type("×4").result.let { vm.type("C2+3×4").result })
        assertFalse(vm.state.value.evaluated)
    }

    @Test fun errorSoloAlPulsarIgual() {
        val vm = viewModel().type("5÷0")
        assertNull(vm.state.value.error)
        assertEquals("", vm.result)
        vm.type("=")
        assertEquals(CalcError.DIVISION_BY_ZERO, vm.state.value.error)
        assertTrue(vm.state.value.history.isEmpty())
        vm.type("7")
        assertNull(vm.state.value.error)
        assertEquals("7", vm.result)
    }

    @Test fun continuarDesdeElResultado() {
        val vm = viewModel().type("2+3=")
        assertEquals("15", vm.type("×3").result)
        assertEquals("9", vm.type("=9").result)
        assertEquals("1", vm.type("C1÷3=×3").result)
        assertEquals("25", vm.type("C2−7=²").result)
        assertEquals("2+", vm.type("C2+3=<").state.value.expression)
    }

    @Test fun historialSeGuardaRecuperaYBorra() {
        viewModel().type("6000÷2+3227×2=").type("C12=").type("Cs30=")
        val vm = viewModel(SavedStateHandle())
        assertEquals(2, vm.state.value.history.size)
        assertEquals("sin(30)", vm.state.value.history.first().expression)
        vm.toggleAngleMode()
        vm.recall(vm.state.value.history.first())
        assertEquals("0.5", vm.result)
        assertEquals(AngleMode.DEG, vm.state.value.angleMode)
        vm.recall(vm.state.value.history.last())
        assertEquals("9,454", vm.result)
        assertEquals("6,000÷2+3,227×2", vm.state.value.expressionText)
        vm.clearHistory()
        assertTrue(viewModel(SavedStateHandle()).state.value.history.isEmpty())
    }

    @Test fun historialLimitado() {
        val vm = viewModel()
        repeat(CalculatorViewModel.MAX_HISTORY + 5) { vm.type("1+1=") }
        assertEquals(CalculatorViewModel.MAX_HISTORY, vm.state.value.history.size)
    }

    @Test fun historialDanadoSeIgnora() {
        assertTrue(HistoryCodec.decode("basura\n1\tXXX\t2\t3\n\n\t\t\t").isEmpty())
    }

    @Test fun recuerdaTemaAnguloYExpresion() {
        val vm = viewModel().type("7×8")
        assertNull(vm.state.value.darkTheme)
        vm.setDarkTheme(true)
        vm.toggleAngleMode()
        val restored = viewModel()
        assertEquals(true, restored.state.value.darkTheme)
        assertEquals(AngleMode.RAD, restored.state.value.angleMode)
        assertEquals("56", restored.result)
    }

    @Test fun avisoAlSuperarLasCifras() {
        val vm = viewModel().type("1234567890123456")
        assertNotNull(vm.state.value.notice)
        vm.noticeShown()
        assertNull(vm.state.value.notice)
        assertEquals("123,456,789,012,345", vm.result)
    }

    /** Pulsa teclas al azar: ninguna combinación debe cerrar la app ni dejar dos operadores juntos. */
    @Test fun teclasAlAzarNuncaFallan() {
        val keys = "0123456789.+−×÷%²πn<=()str"
        val random = Random(42)
        repeat(1_500) {
            val vm = viewModel(SavedStateHandle())
            repeat(60) {
                vm.onAction(action(keys[random.nextInt(keys.length)]))
                val s = vm.state.value
                assertFalse(s.expression, Regex("[+−×÷]{2}").containsMatchIn(s.expression))
                assertTrue(s.expression, s.error != CalcError.INVALID_EXPRESSION)
            }
        }
    }
}
