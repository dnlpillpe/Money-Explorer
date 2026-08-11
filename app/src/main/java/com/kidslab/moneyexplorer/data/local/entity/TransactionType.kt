package com.kidslab.moneyexplorer.data.local.entity

/** Tipos de movimiento que pueden aparecer en el historial. */
enum class TransactionType(val label: String, val emoji: String) {
    INCOME("Ingreso", "\uD83D\uDCB0"),
    PURCHASE("Compra", "\uD83D\uDED2"),
    SAVING("Ahorro", "\uD83D\uDC37"),
    WITHDRAWAL("Retirada de ahorro", "\uD83D\uDCE4"),
    SHARE("Compartir", "\uD83E\uDD1D")
}
