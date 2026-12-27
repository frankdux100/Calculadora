package com.micalculadora.app.domain

/**
 * Símbolos con los que se guarda una expresión.
 *
 * El signo negativo ([NEG]) es distinto de la resta ([MINUS]). Así "3×−5" no se
 * confunde con dos operadores seguidos.
 */
object Symbols {
    const val PLUS = '+'
    const val MINUS = '−'
    const val TIMES = '×'
    const val DIVIDE = '÷'
    const val NEG = '~'
    const val SQUARE = '²'
    const val PERCENT = '%'
    const val PI = 'π'

    const val SIN = "sin("
    const val COS = "cos("
    const val TAN = "tan("
    const val ROOT = "√("

    val functions = listOf(SIN, COS, TAN, ROOT)

    fun isOperator(c: Char) = c == PLUS || c == MINUS || c == TIMES || c == DIVIDE

    /** Verdadero si [c] puede ser el final de un número, paréntesis o constante. */
    fun endsOperand(c: Char) =
        c.isAsciiDigit() || c == '.' || c == ')' || c == PI || c == SQUARE || c == PERCENT
}

internal fun Char.isAsciiDigit() = this in '0'..'9'

private val trailingNumber = Regex("""[0-9]+\.?[0-9]*(?:E-?[0-9]+)?$""")

/** Número con el que termina la expresión, o cadena vacía si no termina en número. */
internal fun String.trailingNumber(): String = trailingNumber.find(this)?.value.orEmpty()

/** Paréntesis que siguen abiertos. */
internal fun String.openParentheses(): Int = count { it == '(' } - count { it == ')' }
