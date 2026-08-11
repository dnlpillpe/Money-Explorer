package com.kidslab.moneyexplorer.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BadgeEvaluatorTest {

    @Test
    fun `el primer ahorro entrega su insignia`() {
        val earned = BadgeEvaluator.earnedCodes(UserStats(savingActions = 1))
        assertTrue(earned.contains(BadgeEvaluator.PRIMER_AHORRO))
    }

    @Test
    fun `ahorrar cincuenta monedas entrega la insignia de ahorrador`() {
        val earned = BadgeEvaluator.earnedCodes(UserStats(totalSaved = 50, savingActions = 2))
        assertTrue(earned.contains(BadgeEvaluator.AHORRADOR_50))
    }

    @Test
    fun `diez aciertos entregan tambien la insignia de cinco`() {
        val earned = BadgeEvaluator.earnedCodes(UserStats(correctAnswers = 10))
        assertTrue(earned.contains(BadgeEvaluator.DECISIONES_5))
        assertTrue(earned.contains(BadgeEvaluator.DECISIONES_10))
    }

    @Test
    fun `sin actividad no hay ninguna insignia`() {
        assertTrue(BadgeEvaluator.earnedCodes(UserStats()).isEmpty())
    }

    @Test
    fun `una insignia ya conseguida no vuelve a aparecer como nueva`() {
        val stats = UserStats(savingActions = 1, totalSaved = 60)
        val alreadyEarned = setOf(BadgeEvaluator.PRIMER_AHORRO, BadgeEvaluator.AHORRADOR_50)
        assertTrue(BadgeEvaluator.newBadges(stats, alreadyEarned).isEmpty())
    }

    @Test
    fun `la semana responsable exige presupuesto ahorro y aciertos`() {
        val incomplete = UserStats(budgetsApplied = 1, savingActions = 3, correctAnswers = 4)
        assertFalse(BadgeEvaluator.earnedCodes(incomplete).contains(BadgeEvaluator.SEMANA_RESPONSABLE))

        val complete = UserStats(budgetsApplied = 1, savingActions = 3, correctAnswers = 5)
        assertTrue(BadgeEvaluator.earnedCodes(complete).contains(BadgeEvaluator.SEMANA_RESPONSABLE))
    }
}
