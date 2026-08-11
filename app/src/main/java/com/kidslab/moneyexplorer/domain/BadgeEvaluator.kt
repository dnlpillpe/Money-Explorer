package com.kidslab.moneyexplorer.domain

/** Fotografia de la actividad del nino usada para decidir insignias. */
data class UserStats(
    val totalSaved: Int = 0,
    val savingActions: Int = 0,
    val purchases: Int = 0,
    val goalsCompleted: Int = 0,
    val budgetsApplied: Int = 0,
    val perfectBudgets: Int = 0,
    val correctAnswers: Int = 0
)

/**
 * Decide que insignias corresponden a unas estadisticas dadas.
 *
 * Es una funcion pura: siempre devuelve el conjunto completo de insignias merecidas.
 * El repositorio se encarga de insertar solo las que faltan, y el indice unico de
 * la tabla user_badges impide fisicamente que una insignia se entregue dos veces.
 */
object BadgeEvaluator {

    const val PRIMER_AHORRO = "PRIMER_AHORRO"
    const val AHORRADOR_50 = "AHORRADOR_50"
    const val META_CUMPLIDA = "META_CUMPLIDA"
    const val PRESUPUESTO_PERFECTO = "PRESUPUESTO_PERFECTO"
    const val DECISIONES_5 = "DECISIONES_5"
    const val DECISIONES_10 = "DECISIONES_10"
    const val SEMANA_RESPONSABLE = "SEMANA_RESPONSABLE"
    const val PRIMERA_COMPRA = "PRIMERA_COMPRA"
    const val COMPRADOR_CONSCIENTE = "COMPRADOR_CONSCIENTE"

    fun earnedCodes(stats: UserStats): Set<String> {
        val earned = mutableSetOf<String>()
        if (stats.savingActions >= 1) earned.add(PRIMER_AHORRO)
        if (stats.totalSaved >= 50) earned.add(AHORRADOR_50)
        if (stats.goalsCompleted >= 1) earned.add(META_CUMPLIDA)
        if (stats.perfectBudgets >= 1) earned.add(PRESUPUESTO_PERFECTO)
        if (stats.correctAnswers >= 5) earned.add(DECISIONES_5)
        if (stats.correctAnswers >= 10) earned.add(DECISIONES_10)
        if (stats.purchases >= 1) earned.add(PRIMERA_COMPRA)
        if (stats.purchases >= 5) earned.add(COMPRADOR_CONSCIENTE)
        if (stats.budgetsApplied >= 1 && stats.savingActions >= 3 && stats.correctAnswers >= 5) {
            earned.add(SEMANA_RESPONSABLE)
        }
        return earned
    }

    /** Insignias nuevas: las merecidas menos las que ya tiene. */
    fun newBadges(stats: UserStats, alreadyEarned: Set<String>): Set<String> =
        earnedCodes(stats) - alreadyEarned
}
