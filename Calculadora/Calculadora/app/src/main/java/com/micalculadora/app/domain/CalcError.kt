package com.micalculadora.app.domain

/** Errores que puede ver el usuario, con su mensaje listo para mostrar. */
enum class CalcError(val message: String) {
    DIVISION_BY_ZERO("No se puede dividir entre 0"),
    NEGATIVE_ROOT("No existe la raíz real de un número negativo"),
    UNDEFINED_TANGENT("La tangente no está definida para ese ángulo"),
    ANGLE_TOO_LARGE("El ángulo es demasiado grande"),
    RESULT_TOO_LARGE("El resultado es demasiado grande"),
    INVALID_EXPRESSION("Operación no válida"),
}

/** Resultado de evaluar una expresión. */
sealed interface EvalResult {
    data class Success(val value: java.math.BigDecimal) : EvalResult
    data class Failure(val error: CalcError) : EvalResult
}

internal class CalcException(val error: CalcError) : Exception(error.message)
