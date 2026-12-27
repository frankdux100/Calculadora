package com.micalculadora.app.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/** Convierte números a texto: coma para los miles y punto para los decimales. */
object NumberFormatter {
    const val MAX_DIGITS = 15
    private const val MAX_PLAIN_EXPONENT = 20
    private const val MIN_PLAIN_EXPONENT = -9
    private const val SCIENTIFIC_DIGITS = 10

    /** Texto para la pantalla, por ejemplo "12,454.5" o "1.5E30". */
    fun format(value: BigDecimal): String {
        if (value.signum() == 0) return "0"
        val integerDigits = value.precision() - value.scale()
        val rounded = value.round(context(maxOf(MAX_DIGITS, minOf(integerDigits, MAX_PLAIN_EXPONENT + 1))))
        val exponent = BigMath.exponent(rounded)
        val sign = if (value.signum() < 0) Symbols.MINUS.toString() else ""
        val magnitude = if (exponent in MIN_PLAIN_EXPONENT..MAX_PLAIN_EXPONENT) {
            group(rounded.abs().stripTrailingZeros().toPlainString())
        } else {
            scientific(rounded.abs())
        }
        return sign + magnitude
    }

    /** Da formato a un número tal como se escribió: conserva "5." y "0.50". */
    fun formatLiteral(literal: String): String {
        val digits = literal.filter { it.isAsciiDigit() }.trimStart('0').length
        return if ('E' in literal || digits > MAX_DIGITS) format(BigDecimal(literal)) else group(literal)
    }

    /** Número con toda su precisión, para seguir operando con un resultado. */
    fun toExpression(value: BigDecimal): String {
        if (value.signum() == 0) return "0"
        val magnitude = value.abs().stripTrailingZeros()
        val text = if (BigMath.exponent(magnitude) in MIN_PLAIN_EXPONENT..MAX_PLAIN_EXPONENT) {
            magnitude.toPlainString()
        } else {
            magnitude.toString().replace("E+", "E")
        }
        return if (value.signum() < 0) Symbols.NEG + text else text
    }

    private fun scientific(value: BigDecimal): String {
        val rounded = value.round(context(SCIENTIFIC_DIGITS)).stripTrailingZeros()
        val exponent = BigMath.exponent(rounded)
        val mantissa = rounded.movePointLeft(exponent).stripTrailingZeros().toPlainString()
        return mantissa + "E" + exponent.toString().replace('-', Symbols.MINUS)
    }

    private fun group(plain: String): String {
        val integer = plain.substringBefore('.')
        val grouped = integer.reversed().chunked(3).joinToString(",").reversed()
        return grouped + plain.substring(integer.length)
    }

    private fun context(digits: Int) = MathContext(digits, RoundingMode.HALF_UP)
}
