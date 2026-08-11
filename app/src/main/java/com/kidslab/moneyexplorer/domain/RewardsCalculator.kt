package com.kidslab.moneyexplorer.domain

/** Experiencia, niveles y recompensas. Todo es simbolico: no hay premios reales. */
object RewardsCalculator {

    const val XP_PER_LEVEL = 100

    const val XP_PURCHASE = 2
    const val XP_SAVING = 5
    const val XP_CORRECT_ANSWER = 10
    const val XP_WRONG_ANSWER = 2
    const val XP_BUDGET = 15
    const val XP_GOAL_COMPLETED = 50
    const val XP_ONBOARDING = 10

    /** Nivel a partir de la experiencia acumulada. El nivel minimo es 1. */
    fun levelFor(experience: Int): Int {
        if (experience <= 0) return 1
        return (experience / XP_PER_LEVEL) + 1
    }

    /** Experiencia conseguida dentro del nivel actual. */
    fun experienceInLevel(experience: Int): Int {
        if (experience <= 0) return 0
        return experience % XP_PER_LEVEL
    }

    /** Progreso hacia el siguiente nivel (0f..1f). */
    fun levelProgress(experience: Int): Float =
        experienceInLevel(experience).toFloat() / XP_PER_LEVEL

    /** Cuanta experiencia falta para subir de nivel. */
    fun experienceToNextLevel(experience: Int): Int =
        XP_PER_LEVEL - experienceInLevel(experience)

    /** Progreso hacia una meta de ahorro (0f..1f). */
    fun goalProgress(current: Int, target: Int): Float {
        if (target <= 0) return 0f
        val value = current.toFloat() / target
        return value.coerceIn(0f, 1f)
    }

    /** Porcentaje entero 0..100 para mostrar en pantalla. */
    fun goalPercent(current: Int, target: Int): Int =
        (goalProgress(current, target) * 100).toInt()
}
