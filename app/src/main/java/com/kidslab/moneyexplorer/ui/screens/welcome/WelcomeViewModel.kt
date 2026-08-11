package com.kidslab.moneyexplorer.ui.screens.welcome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidslab.moneyexplorer.data.repository.MoneyExplorerRepository
import com.kidslab.moneyexplorer.domain.Avatars
import com.kidslab.moneyexplorer.domain.StarterGoals
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WelcomeUiState(
    val avatars: List<String> = Avatars.all,
    val selectedAvatar: String = Avatars.default,
    val name: String = "",
    val starterGoals: List<StarterGoals.StarterGoal> = StarterGoals.all,
    val selectedGoalIndex: Int = 0,
    val customGoalSelected: Boolean = false,
    val customGoalName: String = "",
    val customGoalTarget: Int = 50,
    val saving: Boolean = false
) {
    val canContinue: Boolean
        get() = !saving && (!customGoalSelected || customGoalName.isNotBlank())
}

class WelcomeViewModel(private val repository: MoneyExplorerRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(WelcomeUiState())
    val uiState: StateFlow<WelcomeUiState> = _uiState.asStateFlow()

    fun selectAvatar(avatar: String) {
        _uiState.value = _uiState.value.copy(selectedAvatar = avatar)
    }

    fun updateName(value: String) {
        _uiState.value = _uiState.value.copy(name = value.take(20))
    }

    fun selectStarterGoal(index: Int) {
        _uiState.value = _uiState.value.copy(selectedGoalIndex = index, customGoalSelected = false)
    }

    fun selectCustomGoal() {
        _uiState.value = _uiState.value.copy(customGoalSelected = true)
    }

    fun updateCustomGoalName(value: String) {
        _uiState.value = _uiState.value.copy(customGoalName = value.take(24))
    }

    fun increaseCustomTarget() {
        val next = (_uiState.value.customGoalTarget + STEP).coerceAtMost(StarterGoals.MAX_TARGET)
        _uiState.value = _uiState.value.copy(customGoalTarget = next)
    }

    fun decreaseCustomTarget() {
        val next = (_uiState.value.customGoalTarget - STEP).coerceAtLeast(StarterGoals.MIN_TARGET)
        _uiState.value = _uiState.value.copy(customGoalTarget = next)
    }

    fun finish(onFinished: () -> Unit) {
        val state = _uiState.value
        if (!state.canContinue) return
        _uiState.value = state.copy(saving = true)
        viewModelScope.launch {
            val goalName: String
            val goalEmoji: String
            val goalTarget: Int
            if (state.customGoalSelected) {
                goalName = state.customGoalName
                goalEmoji = "\u2B50"
                goalTarget = state.customGoalTarget
            } else {
                val goal = state.starterGoals[state.selectedGoalIndex]
                goalName = goal.name
                goalEmoji = goal.emoji
                goalTarget = goal.target
            }
            repository.completeOnboarding(
                name = state.name,
                avatarEmoji = state.selectedAvatar,
                goalName = goalName,
                goalEmoji = goalEmoji,
                goalTarget = goalTarget
            )
            _uiState.value = _uiState.value.copy(saving = false)
            onFinished()
        }
    }

    companion object {
        const val STEP = 10
    }
}
