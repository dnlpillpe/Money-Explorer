package com.kidslab.moneyexplorer.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidslab.moneyexplorer.data.local.entity.SavingsGoal
import com.kidslab.moneyexplorer.data.local.entity.UserProfile
import com.kidslab.moneyexplorer.data.local.entity.Wallet
import com.kidslab.moneyexplorer.data.repository.MoneyExplorerRepository
import com.kidslab.moneyexplorer.domain.EducationCapsule
import com.kidslab.moneyexplorer.domain.EducationCapsules
import com.kidslab.moneyexplorer.domain.RewardsCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val name: String = "",
    val avatar: String = "\uD83E\uDD8A",
    val availableCoins: Int = 0,
    val savedCoins: Int = 0,
    val level: Int = 1,
    val experience: Int = 0,
    val levelProgress: Float = 0f,
    val currentGoal: SavingsGoal? = null,
    val goalPercent: Int = 0,
    val allowanceAvailable: Boolean = false,
    val capsule: EducationCapsule = EducationCapsules.all.first()
)

class HomeViewModel(private val repository: MoneyExplorerRepository) : ViewModel() {

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeProfile(),
        repository.observeWallet(),
        repository.observeGoals()
    ) { profile: UserProfile?, wallet: Wallet?, goals: List<SavingsGoal> ->
        val safeProfile = profile ?: UserProfile()
        val safeWallet = wallet ?: Wallet()
        val goal = goals.firstOrNull { !it.completed } ?: goals.firstOrNull()
        HomeUiState(
            name = safeProfile.name,
            avatar = safeProfile.avatarEmoji,
            availableCoins = safeWallet.availableCoins,
            savedCoins = safeWallet.savedCoins,
            level = RewardsCalculator.levelFor(safeProfile.experience),
            experience = safeProfile.experience,
            levelProgress = RewardsCalculator.levelProgress(safeProfile.experience),
            currentGoal = goal,
            goalPercent = if (goal == null) 0 else {
                RewardsCalculator.goalPercent(goal.currentAmount, goal.targetAmount)
            },
            allowanceAvailable = repository.isAllowanceAvailable(safeWallet),
            capsule = EducationCapsules.capsuleFor(safeProfile.experience / 10)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    init {
        viewModelScope.launch { repository.ensureInitialized() }
    }

    fun claimAllowance() {
        viewModelScope.launch {
            val result = repository.claimWeeklyAllowance()
            _message.value = result.message
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
