package com.kidslab.moneyexplorer.domain

/**
 * Reglas puras del monedero ficticio.
 *
 * Objetivo educativo: el saldo NUNCA puede ser negativo y no se puede comprar
 * nada que cueste mas de lo que hay disponible.
 */
object WalletRules {

    /** Se puede gastar solo si el importe es positivo y cabe en el saldo disponible. */
    fun canSpend(available: Int, amount: Int): Boolean = amount > 0 && amount <= available

    /** Se puede retirar del ahorro solo si el importe es positivo y hay ahorro suficiente. */
    fun canWithdraw(saved: Int, amount: Int): Boolean = amount > 0 && amount <= saved

    /** Nuevo saldo tras gastar. Si la operacion no es valida, el saldo se queda igual. */
    fun applySpend(available: Int, amount: Int): Int =
        if (canSpend(available, amount)) available - amount else available

    /** Nuevo saldo tras ingresar monedas. */
    fun applyIncome(available: Int, amount: Int): Int =
        if (amount > 0) available + amount else available

    /** Ningun saldo puede quedar por debajo de cero. */
    fun sanitize(value: Int): Int = if (value < 0) 0 else value
}
