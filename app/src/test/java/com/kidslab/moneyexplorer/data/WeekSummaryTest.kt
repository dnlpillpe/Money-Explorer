package com.kidslab.moneyexplorer.data

import com.kidslab.moneyexplorer.data.local.entity.Transaction
import com.kidslab.moneyexplorer.data.local.entity.TransactionType
import com.kidslab.moneyexplorer.ui.screens.history.HistoryViewModel
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Resumen semanal del historial: ganado, gastado y ahorrado. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class WeekSummaryTest {

    private val now = 1_700_000_000_000L
    private val oneDay = 24L * 60 * 60 * 1000

    private fun transaction(type: TransactionType, amount: Int, daysAgo: Long) = Transaction(
        id = 0,
        type = type,
        amount = amount,
        description = "prueba",
        createdAt = now - daysAgo * oneDay
    )

    @Test
    fun `suma correctamente los movimientos de la semana`() {
        val summary = HistoryViewModel.summarize(
            listOf(
                transaction(TransactionType.INCOME, 60, 1),
                transaction(TransactionType.PURCHASE, 8, 2),
                transaction(TransactionType.SHARE, 5, 2),
                transaction(TransactionType.SAVING, 20, 3)
            ),
            now
        )
        assertEquals(60, summary.earned)
        assertEquals(13, summary.spent)
        assertEquals(20, summary.saved)
    }

    @Test
    fun `ignora los movimientos de hace mas de siete dias`() {
        val summary = HistoryViewModel.summarize(
            listOf(transaction(TransactionType.INCOME, 60, 10)),
            now
        )
        assertEquals(0, summary.earned)
    }

    @Test
    fun `las retiradas restan del ahorro de la semana`() {
        val summary = HistoryViewModel.summarize(
            listOf(
                transaction(TransactionType.SAVING, 30, 1),
                transaction(TransactionType.WITHDRAWAL, 10, 1)
            ),
            now
        )
        assertEquals(20, summary.saved)
    }
}
