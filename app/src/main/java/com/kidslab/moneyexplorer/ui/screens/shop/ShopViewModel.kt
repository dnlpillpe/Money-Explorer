package com.kidslab.moneyexplorer.ui.screens.shop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidslab.moneyexplorer.data.local.entity.ShopItem
import com.kidslab.moneyexplorer.data.repository.MoneyExplorerRepository
import com.kidslab.moneyexplorer.domain.EducationCapsules
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ShopUiState(
    val available: Int = 0,
    val items: List<ShopItem> = emptyList()
)

data class ShopFeedback(
    val message: String,
    val success: Boolean,
    val badgeNames: List<String> = emptyList()
)

class ShopViewModel(private val repository: MoneyExplorerRepository) : ViewModel() {

    private val _feedback = MutableStateFlow<ShopFeedback?>(null)
    val feedback: StateFlow<ShopFeedback?> = _feedback.asStateFlow()

    val capsule = EducationCapsules.byConcept("Gasto") ?: EducationCapsules.all.first()

    val uiState: StateFlow<ShopUiState> = combine(
        repository.observeWallet(),
        repository.observeShopItems()
    ) { wallet, items ->
        ShopUiState(
            available = wallet?.availableCoins ?: 0,
            items = items
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ShopUiState()
    )

    init {
        viewModelScope.launch { repository.ensureInitialized() }
    }

    fun buy(item: ShopItem) {
        viewModelScope.launch {
            val result = repository.purchase(item)
            _feedback.value = ShopFeedback(
                message = result.message,
                success = result.success,
                badgeNames = result.newBadges.map { it.name }
            )
        }
    }

    fun clearFeedback() {
        _feedback.value = null
    }
}
