package com.kidslab.moneyexplorer.ui.screens.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidslab.moneyexplorer.data.local.entity.SavingsGoal
import com.kidslab.moneyexplorer.data.repository.MoneyExplorerRepository
import com.kidslab.moneyexplorer.domain.EducationCapsules
import com.kidslab.moneyexplorer.domain.StarterGoals
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GoalsUiState(
    val goals: List<SavingsGoal> = emptyList(),
    val available: Int = 0
) {
    val canCreateMore: Boolean get() = goals.size < StarterGoals.MAX_GOALS
}

data class GoalFormState(
    val visible: Boolean = false,
    val name: String = "",
    val emoji: String = "\uD83C\uDFAF",
    val target: Int = 50
)

class GoalsViewModel(private val repository: MoneyExplorerRepository) : ViewModel() {

    private val _form = MutableStateFlow(GoalFormState())
    val form: StateFlow<GoalFormState> = _form.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    val quickAmounts = listOf(5, 10, 20)
    val emojiOptions = listOf("\uD83C\uDFAF", "\uD83E\uDDF8", "\uD83D\uDCDA", "\uD83D\uDEB2", "\uD83C\uDFAE", "\u26BD")
    val capsule = EducationCapsules.byConcept("Meta") ?: EducationCapsules.all.first()

    val uiState: StateFlow<GoalsUiState> = combine(
        repository.observeGoals(),
        repository.observeWallet()
    ) { goals, wallet ->
        GoalsUiState(goals = goals, available = wallet?.availableCoins ?: 0)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GoalsUiState()
    )

    init {
        viewModelScope.launch { repository.ensureInitialized() }
    }

    fun contribute(goal: SavingsGoal, amount: Int) {
        viewModelScope.launch {
            val result = repository.contributeToGoal(goal.id, amount)
            _message.value = result.message
        }
    }

    fun showForm() {
        _form.value = GoalFormState(visible = true)
    }

    fun hideForm() {
        _form.value = GoalFormState(visible = false)
    }

    fun updateName(value: String) {
        _form.value = _form.value.copy(name = value.take(24))
    }

    fun selectEmoji(value: String) {
        _form.value = _form.value.copy(emoji = value)
    }

    fun increaseTarget() {
        _form.value = _form.value.copy(
            target = (_form.value.target + STEP).coerceAtMost(StarterGoals.MAX_TARGET)
        )
    }

    fun decreaseTarget() {
        _form.value = _form.value.copy(
            target = (_form.value.target - STEP).coerceAtLeast(StarterGoals.MIN_TARGET)
        )
    }

    fun createGoal() {
        val form = _form.value
        viewModelScope.launch {
            val result = repository.createGoal(form.name, form.emoji, form.target)
            _message.value = result.message
            if (result.success) {
                _form.value = GoalFormState(visible = false)
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    companion object {
        const val STEP = 10
    }
}
