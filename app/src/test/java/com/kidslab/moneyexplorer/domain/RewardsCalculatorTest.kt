package com.kidslab.moneyexplorer.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class RewardsCalculatorTest {

    @Test
    fun `el nivel minimo es uno`() {
        assertEquals(1, RewardsCalculator.levelFor(0))
        assertEquals(1, RewardsCalculator.levelFor(99))
    }

    @Test
    fun `cada cien puntos sube un nivel`() {
        assertEquals(2, RewardsCalculator.levelFor(100))
        assertEquals(4, RewardsCalculator.levelFor(350))
    }

    @Test
    fun `el progreso del nivel esta entre cero y uno`() {
        assertEquals(0.5f, RewardsCalculator.levelProgress(150), 0.001f)
        assertEquals(0f, RewardsCalculator.levelProgress(200), 0.001f)
    }

    @Test
    fun `el progreso de una meta nunca pasa del cien por cien`() {
        assertEquals(100, RewardsCalculator.goalPercent(current = 80, target = 40))
        assertEquals(50, RewardsCalculator.goalPercent(current = 20, target = 40))
        assertEquals(0, RewardsCalculator.goalPercent(current = 10, target = 0))
    }
}
