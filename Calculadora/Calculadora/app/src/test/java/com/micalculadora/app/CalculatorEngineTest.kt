package com.micalculadora.app

import com.micalculadora.app.domain.AngleMode
import com.micalculadora.app.domain.CalcError
import com.micalculadora.app.domain.CalculatorEngine
import com.micalculadora.app.domain.EvalResult
import com.micalculadora.app.domain.NumberFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalculatorEngineTest {
    private fun calc(expression: String, mode: AngleMode = AngleMode.DEG): String =
        when (val r = CalculatorEngine.evaluate(expression, mode)) {
            is EvalResult.Success -> NumberFormatter.format(r.value)
            is EvalResult.Failure -> r.error.message
        }

    // Casos pedidos
    @Test fun operacionDeLaReferencia() = assertEquals("9,454", calc("6000÷2+3227×2"))
    @Test fun multiplicacionAntesQueSuma() = assertEquals("14", calc("2+3×4"))
    @Test fun decimalesExactos() = assertEquals("0.3", calc("0.1+0.2"))
    @Test fun porcentajeSobreLoAnterior() = assertEquals("220", calc("200+10%"))
    @Test fun divisionEntreCero() = assertEquals("No se puede dividir entre 0", calc("5÷0"))
    @Test fun senoDe30Grados() = assertEquals("0.5", calc("sin(30)"))

    @Test fun porcentajes() {
        assertEquals("180", calc("200−10%"))
        assertEquals("20", calc("200×10%"))
        assertEquals("0.1", calc("10%"))
        assertEquals("165", calc("100+50+10%"))
        assertEquals("200.2", calc("200+10%×2"))
        assertEquals("200.1", calc("200+(10%)"))
        assertEquals("180", calc("200+~10%"))
        assertEquals("231", calc("100+10%+110%"))
    }

    @Test fun negativosYPrioridad() {
        assertEquals("−15", calc("3×~5"))
        assertEquals("25", calc("~5²"))
        assertEquals("−25", calc("~(5²)"))
        assertEquals("4", calc("10−3−3"))
        assertEquals("4", calc("16÷2÷2"))
        assertEquals("18", calc("2×3²"))
        assertEquals("20", calc("(2+3)×4"))
    }

    @Test fun divisionesPeriodicasSeRecuperan() {
        assertEquals("1", calc("1÷3×3"))
        assertEquals("0.333333333333333", calc("1÷3"))
        assertEquals("2", calc("√(2)²"))
    }

    @Test fun trigonometriaEnGrados() {
        assertEquals("0", calc("sin(180)"))
        assertEquals("1", calc("sin(90)"))
        assertEquals("−0.5", calc("sin(~30)"))
        assertEquals("0.5", calc("cos(60)"))
        assertEquals("−1", calc("cos(180)"))
        assertEquals("0", calc("cos(270)"))
        assertEquals("1", calc("tan(45)"))
        assertEquals("1", calc("sin(12.3)²+cos(12.3)²"))
        assertEquals(CalcError.UNDEFINED_TANGENT.message, calc("tan(90)"))
        assertEquals(CalcError.UNDEFINED_TANGENT.message, calc("tan(~270)"))
    }

    @Test fun trigonometriaEnRadianes() {
        assertEquals("0", calc("sin(π)", AngleMode.RAD))
        assertEquals("1", calc("sin(π÷2)", AngleMode.RAD))
        assertEquals("0.5", calc("sin(π÷6)", AngleMode.RAD))
        assertEquals("−1", calc("cos(3×π)", AngleMode.RAD))
        assertEquals(CalcError.UNDEFINED_TANGENT.message, calc("tan(π÷2)", AngleMode.RAD))
    }

    /** Barrido completo contra kotlin.math. */
    @Test fun trigonometriaCoincideConLaBiblioteca() {
        for (d in -720..720 step 7) {
            val literal = if (d < 0) "~${-d}" else "$d"
            val r = Math.toRadians(d.toDouble())
            val sin = CalculatorEngine.evaluate("sin($literal)", AngleMode.DEG) as EvalResult.Success
            val cos = CalculatorEngine.evaluate("cos($literal)", AngleMode.DEG) as EvalResult.Success
            assertEquals(Math.sin(r), sin.value.toDouble(), 1e-14)
            assertEquals(Math.cos(r), cos.value.toDouble(), 1e-14)
        }
        for (i in 1..200) {
            val r = CalculatorEngine.evaluate("√($i.7)", AngleMode.DEG) as EvalResult.Success
            assertEquals(Math.sqrt("$i.7".toDouble()), r.value.toDouble(), 1e-13)
            val s = CalculatorEngine.evaluate("sin($i.7)", AngleMode.RAD) as EvalResult.Success
            assertEquals(Math.sin("$i.7".toDouble()), s.value.toDouble(), 1e-13)
        }
    }

    @Test fun raices() {
        assertEquals("3", calc("√(9)"))
        assertEquals("0", calc("√(0)"))
        assertEquals("0.1", calc("√(0.01)"))
        assertEquals(CalcError.NEGATIVE_ROOT.message, calc("√(~4)"))
    }

    @Test fun valoresExtremosNoFallan() {
        assertEquals(CalcError.RESULT_TOO_LARGE.message, calc("9E900²"))
        assertEquals("0", calc("1E-900²"))
        assertEquals(CalcError.ANGLE_TOO_LARGE.message, calc("sin(1E40)"))
        assertEquals("1E900", calc("1E900+1"))
        assertEquals(CalcError.DIVISION_BY_ZERO.message, calc("0÷0"))
        assertEquals(CalcError.DIVISION_BY_ZERO.message, calc("1÷(2−2)"))
    }

    @Test fun expresionesIncompletas() {
        assertEquals("5", calc("5+"))
        assertEquals("5", calc("5+sin("))
        assertEquals("15", calc("3×(2+3"))
        assertNull(CalculatorEngine.complete("sin("))
        assertNull(CalculatorEngine.complete(""))
        assertEquals(CalcError.INVALID_EXPRESSION.message, calc("5))"))
        assertEquals(CalcError.INVALID_EXPRESSION.message, calc("x5"))
    }

    @Test fun formatoDeNumeros() {
        assertEquals("12,454.5", calc("12454.5"))
        assertEquals("−1,000", calc("0−1000"))
        assertEquals("999", calc("999"))
        assertEquals("123,456,789,012,345,678", calc("123456789012345677+1"))
        assertEquals("1E30", calc("1000000000000000×1000000000000000"))
        assertEquals("1E−12", calc("0.000001²"))
        assertEquals("1", calc("0.99999999999999999999999999"))
    }
}
