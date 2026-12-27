package com.micalculadora.app.domain

/** Convierte la expresión interna en el texto que se ve en pantalla. */
object ExpressionFormatter {
    fun format(expression: String): String = buildString {
        var i = 0
        while (i < expression.length) {
            val c = expression[i]
            when {
                c.isAsciiDigit() -> {
                    val end = numberEnd(expression, i)
                    append(NumberFormatter.formatLiteral(expression.substring(i, end)))
                    i = end
                }
                c == Symbols.NEG -> {
                    val end = operandEnd(expression, i + 1)
                    val operand = expression.substring(i + 1, end)
                    val atStart = i == 0 || expression[i - 1] == '('
                    val squared = expression.getOrNull(end) == Symbols.SQUARE
                    val unfinished = operand.isEmpty() || operand.openParentheses() > 0
                    // "3×(−5)" y "(−5)²" se leen sin dudas; al inicio basta con "−5".
                    if (atStart && !squared) {
                        append(Symbols.MINUS).append(format(operand))
                    } else {
                        append('(').append(Symbols.MINUS).append(format(operand))
                        if (!unfinished) append(')')
                    }
                    i = end
                }
                else -> {
                    append(c)
                    i++
                }
            }
        }
    }

    private fun numberEnd(s: String, start: Int): Int {
        var i = start
        while (i < s.length && (s[i].isAsciiDigit() || s[i] == '.' || s[i] == 'E' || s[i] == '-')) i++
        return i
    }

    /** Posición donde termina el valor que empieza en [start], sin contar ² ni %. */
    private fun operandEnd(s: String, start: Int): Int {
        if (start >= s.length) return start
        if (s[start] == Symbols.NEG) return operandEnd(s, start + 1)
        if (s[start].isAsciiDigit()) return numberEnd(s, start)
        if (s[start] == Symbols.PI) return start + 1
        var depth = 0
        for (i in start until s.length) {
            if (s[i] == '(') depth++
            if (s[i] == ')' && --depth == 0) return i + 1
        }
        return s.length
    }
}
