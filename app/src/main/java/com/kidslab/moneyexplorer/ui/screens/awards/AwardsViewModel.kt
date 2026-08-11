package com.kidslab.moneyexplorer.ui.screens.awards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidslab.moneyexplorer.data.local.entity.Badge
import com.kidslab.moneyexplorer.data.local.entity.UserProfile
import com.kidslab.moneyexplorer.data.repository.MoneyExplorerRepository
import com.kidslab.moneyexplorer.domain.RewardsCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BadgeUi(val badge: Badge, val earned: Boolean)

data class AwardsUiState(
    val level: Int = 1,
    val experience: Int = 0,
    val levelProgress: Float = 0f,
    val experienceToNext: Int = RewardsCalculator.XP_PER_LEVEL,
    val badges: List<BadgeUi> = emptyList()
) {
    val earnedCount: Int get() = badges.count { it.earned }
}

/** Pantalla 8: Premios (experiencia, niveles e insignias). */
class AwardsViewModel(private val repository: MoneyExplorerRepository) : ViewModel() {

    val uiState: StateFlow<AwardsUiState> = combine(
        repository.observeProfile(),
        repository.observeBadges(),
        repository.observeUserBadges()
    ) { profile, badges, userBadges ->
        val safeProfile = profile ?: UserProfile()
        val earnedCodes = userBadges.map { it.badgeCode }.toSet()
        AwardsUiState(
            level = RewardsCalculator.levelFor(safeProfile.experience),
            experience = safeProfile.experience,
            levelProgress = RewardsCalculator.levelProgress(safeProfile.experience),
            experienceToNext = RewardsCalculator.experienceToNextLevel(safeProfile.experience),
            badges = badges.map { BadgeUi(it, earnedCodes.contains(it.code)) }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AwardsUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            repository.refreshBadges()
        }
    }
}
