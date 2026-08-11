package com.kidslab.moneyexplorer.data.repository

import com.kidslab.moneyexplorer.data.local.entity.Badge

/** Resultado de una accion del nino (comprar, ahorrar, repartir el presupuesto...). */
data class OperationResult(
    val success: Boolean,
    val message: String,
    val newBadges: List<Badge> = emptyList()
) {
    companion object {
        fun ok(message: String, newBadges: List<Badge> = emptyList()) =
            OperationResult(true, message, newBadges)

        fun rejected(message: String) = OperationResult(false, message)
    }
}

/** Resultado de responder una tarjeta del minijuego. */
data class QuizAnswerResult(
    val correct: Boolean,
    val explanation: String,
    val newBadges: List<Badge> = emptyList()
)
