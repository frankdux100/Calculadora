package com.micalculadora.app.domain

import java.math.BigDecimal
import java.math.BigInteger
import java.math.MathContext
import java.math.RoundingMode

/** Raíz y trigonometría con BigDecimal, sin pasar los resultados por Double. */
internal object BigMath {
    /** Precisión con la que se guardan los resultados. */
    val RESULT: MathContext = MathContext.DECIMAL128
    private val WORK = MathContext(60, RoundingMode.HALF_EVEN)

    val PI = BigDecimal(
        "3.14159265358979323846264338327950288419716939937510" +
            "58209749445923078164062862089986280348253421170679",
    )

    private val D90 = BigDecimal(90)
    private val D180 = BigDecimal(180)
    private val D360 = BigDecimal(360)
    private val D45 = BigDecimal(45)
    private const val MAX_ANGLE_EXPONENT = 30

    fun exponent(x: BigDecimal): Int = x.precision() - x.scale() - 1

    fun sqrt(x: BigDecimal): BigDecimal {
        if (x.signum() < 0) throw CalcException(CalcError.NEGATIVE_ROOT)
        if (x.signum() == 0) return BigDecimal.ZERO
        // x = m · 10^(2k), con m entre 1 y 100, para que la estimación quepa en Double.
        val k = Math.floorDiv(exponent(x), 2)
        val m = x.movePointLeft(2 * k)
        var guess = BigDecimal(Math.sqrt(m.toDouble()))
        val two = BigDecimal(2)
        repeat(4) { guess = guess.add(m.divide(guess, WORK), WORK).divide(two, WORK) }
        return guess.movePointRight(k).round(RESULT)
    }

    fun sin(x: BigDecimal, mode: AngleMode): BigDecimal = sinDegrees(toDegrees(x, mode)).round(RESULT)

    fun cos(x: BigDecimal, mode: AngleMode): BigDecimal =
        sinDegrees(toDegrees(x, mode).add(D90)).round(RESULT)

    fun tan(x: BigDecimal, mode: AngleMode): BigDecimal {
        val degrees = toDegrees(x, mode)
        val cosine = sinDegrees(degrees.add(D90))
        if (cosine.signum() == 0) throw CalcException(CalcError.UNDEFINED_TANGENT)
        return sinDegrees(degrees).divide(cosine, RESULT)
    }

    private fun toDegrees(x: BigDecimal, mode: AngleMode): BigDecimal {
        if (x.signum() != 0 && exponent(x) > MAX_ANGLE_EXPONENT) {
            throw CalcException(CalcError.ANGLE_TOO_LARGE)
        }
        if (mode == AngleMode.DEG) return x
        val degrees = x.multiply(D180).divide(PI, MathContext(90, RoundingMode.HALF_EVEN))
        // π está redondeado a 34 cifras: sin este ajuste, tan(π÷2) no daría error.
        val nearest = degrees.divide(D90, 0, RoundingMode.HALF_EVEN).multiply(D90)
        val tolerance = degrees.abs().movePointLeft(32)
        return if (degrees.subtract(nearest).abs() <= tolerance) nearest else degrees
    }

    private fun sinDegrees(degrees: BigDecimal): BigDecimal {
        var r = degrees.remainder(D360)
        if (r.signum() < 0) r = r.add(D360)
        var negative = false
        if (r >= D180) {
            r = r.subtract(D180)
            negative = true
        }
        if (r > D90) r = D180.subtract(r)
        val value = if (r <= D45) series(radians(r), odd = true) else series(radians(D90.subtract(r)), odd = false)
        return if (negative) value.negate() else value
    }

    private fun radians(degrees: BigDecimal) = degrees.multiply(PI).divide(D180, WORK)

    /** Serie de Taylor del seno ([odd]) o del coseno, para ángulos de 0 a π/4. */
    private fun series(x: BigDecimal, odd: Boolean): BigDecimal {
        if (x.signum() == 0) return if (odd) BigDecimal.ZERO else BigDecimal.ONE
        val x2 = x.multiply(x, WORK).negate()
        var term = if (odd) x else BigDecimal.ONE
        var sum = term
        var n = if (odd) 1L else 0L
        repeat(25) {
            val divisor = BigDecimal(BigInteger.valueOf((n + 1) * (n + 2)))
            term = term.multiply(x2, WORK).divide(divisor, WORK)
            sum = sum.add(term, WORK)
            n += 2
        }
        return sum
    }
}
