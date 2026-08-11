package com.kidslab.moneyexplorer.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidslab.moneyexplorer.data.local.entity.Transaction
import com.kidslab.moneyexplorer.data.local.entity.TransactionType
import com.kidslab.moneyexplorer.data.repository.MoneyExplorerRepository
import com.kidslab.moneyexplorer.domain.EducationCapsules
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WeekSummary(
    val earned: Int = 0,
    val spent: Int = 0,
    val saved: Int = 0
)

data class HistoryUiState(
    val transactions: List<Transaction> = emptyList(),
    val summary: WeekSummary = WeekSummary()
)

/** Pantalla 7: Historial de movimientos y resumen de la semana. */
class HistoryViewModel(private val repository: MoneyExplorerRepository) : ViewModel() {

    val capsule = EducationCapsules.byConcept("Ingreso") ?: EducationCapsules.all.first()

    val uiState: StateFlow<HistoryUiState> = repository.observeTransactions()
        .map { transactions ->
            HistoryUiState(
                transactions = transactions,
                summary = summarize(transactions, System.currentTimeMillis())
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HistoryUiState()
        )

    init {
        viewModelScope.launch { repository.ensureInitialized() }
    }

    companion object {
        const val WEEK_IN_MILLIS: Long = 7L * 24 * 60 * 60 * 1000

        /** Resumen de los ultimos siete dias: ganado, gastado y ahorrado. */
        fun summarize(transactions: List<Transaction>, now: Long): WeekSummary {
            val since = now - WEEK_IN_MILLIS
            var earned = 0
            var spent = 0
            var saved = 0
            transactions.filter { it.createdAt >= since }.forEach { transaction ->
                when (transaction.type) {
                    TransactionType.INCOME -> earned += transaction.amount
                    TransactionType.PURCHASE -> spent += transaction.amount
                    TransactionType.SHARE -> spent += transaction.amount
                    TransactionType.SAVING -> saved += transaction.amount
                    TransactionType.WITHDRAWAL -> saved -= transaction.amount
                }
            }
            return WeekSummary(earned = earned, spent = spent, saved = saved)
        }
    }
}
