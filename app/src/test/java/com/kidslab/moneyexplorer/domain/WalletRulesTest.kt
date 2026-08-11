package com.kidslab.moneyexplorer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Reglas del monedero: el saldo nunca puede quedar negativo. */
class WalletRulesTest {

    @Test
    fun `se puede gastar cuando hay saldo suficiente`() {
        assertTrue(WalletRules.canSpend(available = 20, amount = 20))
        assertTrue(WalletRules.canSpend(available = 20, amount = 5))
    }

    @Test
    fun `no se puede gastar mas de lo disponible`() {
        assertFalse(WalletRules.canSpend(available = 10, amount = 11))
    }

    @Test
    fun `no se puede gastar una cantidad cero o negativa`() {
        assertFalse(WalletRules.canSpend(available = 10, amount = 0))
        assertFalse(WalletRules.canSpend(available = 10, amount = -5))
    }

    @Test
    fun `gastar de mas deja el saldo intacto`() {
        assertEquals(10, WalletRules.applySpend(available = 10, amount = 50))
    }

    @Test
    fun `retirar del ahorro respeta el limite`() {
        assertTrue(WalletRules.canWithdraw(saved = 30, amount = 30))
        assertFalse(WalletRules.canWithdraw(saved = 30, amount = 31))
    }

    @Test
    fun `sanitize nunca devuelve numeros negativos`() {
        assertEquals(0, WalletRules.sanitize(-40))
        assertEquals(7, WalletRules.sanitize(7))
    }
}
