package com.micalculadora.app.domain

import java.math.BigDecimal

/**
 * Evalúa expresiones respetando la prioridad: paréntesis y funciones, luego x² y %,
 * luego × y ÷, y al final + y −.
 *
 * El porcentaje funciona como en las calculadoras de bolsillo: en "200+10%" el 10 % se
 * toma sobre 200. En los demás casos, "10%" vale 0.1.
 */
object CalculatorEngine {
    private const val MAX_EXPONENT = 999

    fun evaluate(expression: String, angleMode: AngleMode): EvalResult = try {
        val complete = complete(expression) ?: throw CalcException(CalcError.INVALID_EXPRESSION)
        EvalResult.Success(Parser(complete, angleMode).parse())
    } catch (e: CalcException) {
        EvalResult.Failure(e.error)
    } catch (e: ArithmeticException) {
        EvalResult.Failure(CalcError.RESULT_TOO_LARGE)
    } catch (e: NumberFormatException) {
        EvalResult.Failure(CalcError.INVALID_EXPRESSION)
    }

    /**
     * Quita lo que quedó a medias al final ("5+" pasa a "5") y cierra los paréntesis.
     * Devuelve null si no queda nada que calcular.
     */
    fun complete(expression: String): String? {
        var s = expression
        while (s.isNotEmpty() && !Symbols.endsOperand(s.last())) {
            val function = Symbols.functions.firstOrNull { s.endsWith(it) }
            s = s.dropLast(function?.length ?: 1)
        }
        if (s.isEmpty()) return null
        return s + ")".repeat(s.openParentheses().coerceAtLeast(0))
    }

    private class Parser(private val s: String, private val angleMode: AngleMode) {
        private var pos = 0
        private var lastWasPercent = false

        fun parse(): BigDecimal {
            val value = sum()
            if (pos != s.length) invalid()
            return value
        }

        private fun sum(): BigDecimal {
            var left = product()
            while (true) {
                val op = peek()
                if (op != Symbols.PLUS && op != Symbols.MINUS) return left
                pos++
                var right = product()
                if (lastWasPercent) right = left.multiply(right, BigMath.RESULT)
                left = checked(
                    if (op == Symbols.PLUS) left.add(right, BigMath.RESULT) else left.subtract(right, BigMath.RESULT),
                )
                lastWasPercent = false
            }
        }

        private fun product(): BigDecimal {
            var left = factor()
            while (true) {
                val op = peek()
                if (op != Symbols.TIMES && op != Symbols.DIVIDE) return left
                pos++
                val right = factor()
                left = checked(
                    if (op == Symbols.TIMES) {
                        left.multiply(right, BigMath.RESULT)
                    } else {
                        if (right.signum() == 0) throw CalcException(CalcError.DIVISION_BY_ZERO)
                        left.divide(right, BigMath.RESULT)
                    },
                )
                lastWasPercent = false
            }
        }

        /** Un valor seguido de sus posibles ² y %. */
        private fun factor(): BigDecimal {
            var value = primary()
            lastWasPercent = false
            while (true) {
                when (peek()) {
                    Symbols.SQUARE -> {
                        value = checked(value.multiply(value, BigMath.RESULT))
                        lastWasPercent = false
                    }
                    Symbols.PERCENT -> {
                        value = value.movePointLeft(2)
                        lastWasPercent = true
                    }
                    else -> return value
                }
                pos++
            }
        }

        private fun primary(): BigDecimal {
            val c = peek() ?: invalid()
            if (c == Symbols.NEG) {
                pos++
                return primary().negate()
            }
            if (c == Symbols.PI) {
                pos++
                return BigMath.PI.round(BigMath.RESULT)
            }
            if (c == '(') {
                pos++
                return closing(sum())
            }
            if (c.isAsciiDigit()) return number()
            val function = Symbols.functions.firstOrNull { s.startsWith(it, pos) } ?: invalid()
            pos += function.length
            val argument = closing(sum())
            return checked(
                when (function) {
                    Symbols.SIN -> BigMath.sin(argument, angleMode)
                    Symbols.COS -> BigMath.cos(argument, angleMode)
                    Symbols.TAN -> BigMath.tan(argument, angleMode)
                    else -> BigMath.sqrt(argument)
                },
            )
        }

        private fun closing(value: BigDecimal): BigDecimal {
            if (peek() != ')') invalid()
            pos++
            return value
        }

        private fun number(): BigDecimal {
            val start = pos
            while (peek()?.isAsciiDigit() == true) pos++
            if (peek() == '.') {
                pos++
                while (peek()?.isAsciiDigit() == true) pos++
            }
            if (peek() == 'E') {
                pos++
                if (peek() == '-') pos++
                while (peek()?.isAsciiDigit() == true) pos++
            }
            return BigDecimal(s.substring(start, pos))
        }

        private fun peek(): Char? = s.getOrNull(pos)

        private fun invalid(): Nothing = throw CalcException(CalcError.INVALID_EXPRESSION)

        private fun checked(value: BigDecimal): BigDecimal {
            if (value.signum() == 0) return BigDecimal.ZERO
            val exponent = BigMath.exponent(value)
            if (exponent > MAX_EXPONENT) throw CalcException(CalcError.RESULT_TOO_LARGE)
            return if (exponent < -MAX_EXPONENT) BigDecimal.ZERO else value
        }
    }
}
