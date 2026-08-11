package com.kidslab.moneyexplorer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** El presupuesto se maneja solo con botones + y -, de 5 en 5. */
class BudgetCalculatorTest {

    @Test
    fun `subir un cubo suma un paso de cinco`() {
        val split = BudgetCalculator.increase(BudgetSplit(), BudgetBucket.SAVE, available = 60)
        assertEquals(5, split.save)
        assertEquals(5, split.total)
    }

    @Test
    fun `el reparto nunca supera las monedas disponibles`() {
        var split = BudgetSplit(save = 10, spend = 5, share = 5)
        split = BudgetCalculator.increase(split, BudgetBucket.SPEND, available = 20)
        assertEquals(20, split.total)
        assertEquals(5, split.spend)
    }

    @Test
    fun `bajar un cubo nunca deja valores negativos`() {
        val split = BudgetCalculator.decrease(BudgetSplit(save = 0), BudgetBucket.SAVE)
        assertEquals(0, split.save)
    }

    @Test
    fun `un reparto vacio no se puede confirmar`() {
        assertFalse(BudgetCalculator.canApply(BudgetSplit(), available = 60))
    }

    @Test
    fun `presupuesto perfecto reparte todo en los tres cubos`() {
        val split = BudgetSplit(save = 30, spend = 20, share = 10)
        assertTrue(BudgetCalculator.isPerfect(split, available = 60))
    }

    @Test
    fun `no es perfecto si algun cubo queda vacio`() {
        val split = BudgetSplit(save = 40, spend = 20, share = 0)
        assertFalse(BudgetCalculator.isPerfect(split, available = 60))
    }

    @Test
    fun `la sugerencia cabe siempre en el dinero disponible`() {
        val suggestion = BudgetCalculator.suggest(available = 60)
        assertTrue(suggestion.total <= 60)
        assertTrue(BudgetCalculator.isValid(suggestion, available = 60))
    }

    @Test
    fun `las fracciones suman uno cuando hay reparto`() {
        val split = BudgetSplit(save = 30, spend = 20, share = 10)
        val total = BudgetCalculator.fraction(split, BudgetBucket.SAVE) +
            BudgetCalculator.fraction(split, BudgetBucket.SPEND) +
            BudgetCalculator.fraction(split, BudgetBucket.SHARE)
        assertEquals(1.0f, total, 0.001f)
    }
}
