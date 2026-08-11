package com.kidslab.moneyexplorer.ui.screens.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidslab.moneyexplorer.data.repository.MoneyExplorerRepository
import com.kidslab.moneyexplorer.domain.BudgetBucket
import com.kidslab.moneyexplorer.domain.BudgetCalculator
import com.kidslab.moneyexplorer.domain.BudgetSplit
import com.kidslab.moneyexplorer.domain.EducationCapsules
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BudgetUiState(
    val available: Int = 0,
    val split: BudgetSplit = BudgetSplit(),
    val message: String? = null,
    val success: Boolean = true
) {
    val remaining: Int get() = available - split.total
    val canApply: Boolean get() = BudgetCalculator.canApply(split, available)
}

class BudgetViewModel(private val repository: MoneyExplorerRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(BudgetUiState())
    val uiState: StateFlow<BudgetUiState> = _uiState.asStateFlow()

    val capsule = EducationCapsules.byConcept("Presupuesto") ?: EducationCapsules.all.first()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            observeWallet()
        }
    }

    private suspend fun observeWallet() {
        repository.observeWallet().collect { wallet ->
            val available = wallet?.availableCoins ?: 0
            val current = _uiState.value
            val split = if (BudgetCalculator.isValid(current.split, available)) {
                current.split
            } else {
                BudgetSplit()
            }
            _uiState.value = current.copy(available = available, split = split)
        }
    }

    fun increase(bucket: BudgetBucket) {
        val state = _uiState.value
        _uiState.value = state.copy(
            split = BudgetCalculator.increase(state.split, bucket, state.available),
            message = null
        )
    }

    fun decrease(bucket: BudgetBucket) {
        val state = _uiState.value
        _uiState.value = state.copy(
            split = BudgetCalculator.decrease(state.split, bucket),
            message = null
        )
    }

    fun suggest() {
        val state = _uiState.value
        _uiState.value = state.copy(split = BudgetCalculator.suggest(state.available), message = null)
    }

    fun reset() {
        _uiState.value = _uiState.value.copy(split = BudgetSplit(), message = null)
    }

    fun apply() {
        val state = _uiState.value
        if (!state.canApply) return
        viewModelScope.launch {
            val result = repository.applyBudget(state.split)
            _uiState.value = _uiState.value.copy(
                message = result.message,
                success = result.success,
                split = if (result.success) BudgetSplit() else _uiState.value.split
            )
        }
    }
}
