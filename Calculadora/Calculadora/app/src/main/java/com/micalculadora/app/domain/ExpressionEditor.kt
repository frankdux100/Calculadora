package com.micalculadora.app.domain

/**
 * Reglas de escritura. Cada función recibe la expresión y devuelve la nueva; si la tecla
 * no tiene sentido en ese punto, devuelve la misma. Así nunca se llega a escribir una
 * expresión inválida, como dos operadores seguidos o dos puntos en un número.
 */
object ExpressionEditor {
    const val MAX_LENGTH = 200

    fun digit(expression: String, digit: Char): String {
        val number = expression.trailingNumber()
        return when {
            number == "0" -> expression.dropLast(1) + digit
            number.isNotEmpty() -> if (isFull(number)) expression else expression + digit
            else -> beforeOperand(expression) + digit
        }
    }

    /** Verdadero si el último número ya no admite más cifras. */
    fun isNumberFull(expression: String): Boolean = isFull(expression.trailingNumber())

    private fun isFull(number: String): Boolean =
        'E' in number ||
            number.count { it.isAsciiDigit() } > NumberFormatter.MAX_DIGITS + 5 ||
            number.filter { it.isAsciiDigit() }.trimStart('0').length >= NumberFormatter.MAX_DIGITS

    fun decimalPoint(expression: String): String {
        val number = expression.trailingNumber()
        return when {
            number.isEmpty() -> beforeOperand(expression) + "0."
            '.' in number || isFull(number) -> expression
            else -> "$expression."
        }
    }

    fun operator(expression: String, operator: Char): String {
        val s = trimPoint(expression)
        val last = s.lastOrNull()
        return when {
            // Al inicio o tras "(", el − escribe un número negativo.
            last == null || last == '(' -> if (operator == Symbols.MINUS) s + Symbols.NEG else s
            last == Symbols.NEG -> {
                val base = s.dropLast(1)
                if (base.isEmpty() || base.last() == '(') s else base.dropLast(1) + operator
            }
            Symbols.isOperator(last) -> s.dropLast(1) + operator
            else -> s + operator
        }
    }

    fun percent(expression: String): String = postfix(expression, Symbols.PERCENT)

    fun square(expression: String): String = postfix(expression, Symbols.SQUARE)

    private fun postfix(expression: String, symbol: Char): String {
        val s = trimPoint(expression)
        val last = s.lastOrNull() ?: return s
        return if (Symbols.endsOperand(last) && last != symbol) s + symbol else s
    }

    fun pi(expression: String): String = beforeOperand(expression) + Symbols.PI

    /** Inserta "sin(", "cos(", "tan(", "√(" o "(". */
    fun open(expression: String, opening: String): String = beforeOperand(expression) + opening

    fun closeParenthesis(expression: String): String {
        val s = trimPoint(expression)
        val last = s.lastOrNull() ?: return s
        return if (s.openParentheses() > 0 && Symbols.endsOperand(last)) "$s)" else s
    }

    /** Cambia el signo del último valor. */
    fun toggleSign(expression: String): String {
        val last = expression.lastOrNull()
        if (last == null || !Symbols.endsOperand(last)) {
            return if (last == Symbols.NEG) expression.dropLast(1) else expression + Symbols.NEG
        }
        val start = lastOperandStart(expression)
        val head = expression.substring(0, start)
        val operand = expression.substring(start)
        val negated = head.lastOrNull() == Symbols.NEG
        return when {
            // −(5²) no es lo mismo que (−5)², así que se agrupa antes de cambiar el signo.
            Symbols.SQUARE in operand.takeLastWhile { it == Symbols.SQUARE || it == Symbols.PERCENT } -> {
                val base = if (negated) head.dropLast(1) else head
                val inner = if (negated) Symbols.NEG + operand else operand
                "$base${Symbols.NEG}($inner)"
            }
            negated -> head.dropLast(1) + operand
            else -> head + Symbols.NEG + operand
        }
    }

    fun backspace(expression: String): String {
        val function = Symbols.functions.firstOrNull { expression.endsWith(it) }
        if (function != null) return expression.dropLast(function.length)
        val number = expression.trailingNumber()
        val digits = number.filter { it.isAsciiDigit() }.trimStart('0').length
        if ('E' in number) return expression.dropLast(number.length)
        if (digits > NumberFormatter.MAX_DIGITS) {
            // Resultado con más cifras de las visibles: se borra a partir de lo que se ve.
            val visible = NumberFormatter.formatLiteral(number).replace(",", "")
            return expression.dropLast(number.length) + visible.dropLast(1)
        }
        return expression.dropLast(1)
    }

    /** Añade "×" cuando hace falta: "2" y luego "π" da "2×π". */
    private fun beforeOperand(expression: String): String {
        val s = trimPoint(expression)
        val last = s.lastOrNull() ?: return s
        return if (Symbols.endsOperand(last)) s + Symbols.TIMES else s
    }

    private fun trimPoint(s: String) = if (s.endsWith('.')) s.dropLast(1) else s

    private fun lastOperandStart(s: String): Int {
        val body = s.trimEnd(Symbols.SQUARE, Symbols.PERCENT)
        if (body.endsWith(Symbols.PI)) return body.length - 1
        if (!body.endsWith(')')) return body.length - body.trailingNumber().length
        var depth = 0
        var i = body.lastIndex
        while (i >= 0) {
            if (body[i] == ')') depth++
            if (body[i] == '(' && --depth == 0) break
            i--
        }
        val upToOpening = body.substring(0, i + 1)
        val function = Symbols.functions.firstOrNull { upToOpening.endsWith(it) }
        return i + 1 - (function?.length ?: 1)
    }
}
