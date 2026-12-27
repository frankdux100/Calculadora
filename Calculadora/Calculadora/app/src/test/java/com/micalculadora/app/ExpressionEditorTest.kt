package com.micalculadora.app

import com.micalculadora.app.domain.ExpressionEditor
import com.micalculadora.app.domain.ExpressionFormatter
import org.junit.Assert.assertEquals
import org.junit.Test

class ExpressionEditorTest {
    /** Escribe una secuencia de teclas. "n" es ±, "<" es ⌫ y "s" es sin. */
    private fun type(keys: String, start: String = ""): String = keys.fold(start) { s, k ->
        when (k) {
            in '0'..'9' -> ExpressionEditor.digit(s, k)
            '.' -> ExpressionEditor.decimalPoint(s)
            '+', '−', '×', '÷' -> ExpressionEditor.operator(s, k)
            '%' -> ExpressionEditor.percent(s)
            '²' -> ExpressionEditor.square(s)
            'π' -> ExpressionEditor.pi(s)
            '(' -> ExpressionEditor.open(s, "(")
            's' -> ExpressionEditor.open(s, "sin(")
            ')' -> ExpressionEditor.closeParenthesis(s)
            'n' -> ExpressionEditor.toggleSign(s)
            '<' -> ExpressionEditor.backspace(s)
            else -> error("Tecla desconocida: $k")
        }
    }

    private fun shown(keys: String) = ExpressionFormatter.format(type(keys))

    @Test fun noHayDosOperadoresSeguidos() {
        assertEquals("5×", type("5+−×"))
        assertEquals("5−3", type("5+−3"))
        assertEquals("", type("+×÷"))
        assertEquals("3−", type("3+n−"))
    }

    @Test fun noHayDosPuntosEnUnNumero() {
        assertEquals("1.5", type("1..5"))
        assertEquals("1.25", type("1.2.5"))
        assertEquals("1.2+3.4", type("1.2+3.4"))
        assertEquals("0.5", type(".5"))
        assertEquals("5+0.1", type("5+.1"))
    }

    @Test fun cerosALaIzquierda() {
        assertEquals("5", type("0005"))
        assertEquals("0.05", type("00.05"))
    }

    @Test fun multiplicacionAutomatica() {
        assertEquals("2×π", type("2π"))
        assertEquals("2×(3)×4", type("2(3)4"))
        assertEquals("5%×sin(3", type("5%s3"))
    }

    @Test fun cambioDeSigno() {
        assertEquals("~5", type("5n"))
        assertEquals("5", type("5nn"))
        assertEquals("3+~53", type("3+5n3"))
        assertEquals("3×~7", type("3×n7"))
        assertEquals("~(5²)", type("5²n"))
        assertEquals("(5²)", type("5²nn"))
        assertEquals("~(~5²)", type("5n²n"))
        assertEquals("1+~sin(30)", type("1+s30)n"))
        assertEquals("~(2+3)", type("(2+3)n"))
    }

    @Test fun parentesis() {
        assertEquals("(2+3)", type("(2+3))"))
        assertEquals("(", type("()"))
        assertEquals("", type(")"))
    }

    @Test fun borrar() {
        assertEquals("5+", type("5+s<"))
        assertEquals("", type("5<<"))
        assertEquals("0.33333333333333", type("<", "0.3333333333333333333333333333333333"))
        assertEquals("2×", type("<", "2×1.5E30"))
    }

    @Test fun limiteDeCifras() {
        assertEquals("1".repeat(15), type("1".repeat(30)))
        assertEquals("1.5E30", type("7", "1.5E30"))
    }

    @Test fun textoEnPantalla() {
        assertEquals("6,000÷2+3,227×2", shown("6000÷2+3227×2"))
        assertEquals("12,454.50", shown("12454.50"))
        assertEquals("−5+3", shown("5n+3"))
        assertEquals("3×(−5)", shown("3×5n"))
        assertEquals("(−5)²", shown("5n²"))
        assertEquals("3+(−", shown("3+n"))
        assertEquals("3+(−sin(30))", shown("3+s30)n"))
        assertEquals("200+(−10)%", shown("200+10n%"))
        assertEquals("0.333333333333333", ExpressionFormatter.format("0.3333333333333333333333333"))
    }
}
