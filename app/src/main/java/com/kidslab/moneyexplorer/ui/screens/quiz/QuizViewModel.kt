package com.kidslab.moneyexplorer.ui.screens.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidslab.moneyexplorer.data.local.entity.QuizQuestion
import com.kidslab.moneyexplorer.data.repository.MoneyExplorerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class QuizUiState(
    val questions: List<QuizQuestion> = emptyList(),
    val index: Int = 0,
    val answered: Boolean = false,
    val lastCorrect: Boolean = false,
    val explanation: String = "",
    val correctCount: Int = 0,
    val answeredCount: Int = 0,
    val newBadgeNames: List<String> = emptyList()
) {
    val currentQuestion: QuizQuestion? get() = questions.getOrNull(index)
    val finished: Boolean get() = questions.isNotEmpty() && index >= questions.size
}

/** Pantalla 5: minijuego Necesidad o deseo. */
class QuizViewModel(private val repository: MoneyExplorerRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            repository.observeQuizQuestions().collect { questions ->
                _uiState.value = _uiState.value.copy(questions = questions.shuffled())
            }
        }
    }

    fun answer(answeredNeed: Boolean) {
        val state = _uiState.value
        if (state.answered) return
        val question = state.currentQuestion ?: return
        viewModelScope.launch {
            val result = repository.answerQuiz(question.id, answeredNeed)
            _uiState.value = _uiState.value.copy(
                answered = true,
                lastCorrect = result.correct,
                explanation = result.explanation,
                correctCount = _uiState.value.correctCount + if (result.correct) 1 else 0,
                answeredCount = _uiState.value.answeredCount + 1,
                newBadgeNames = result.newBadges.map { it.name }
            )
        }
    }

    fun next() {
        val state = _uiState.value
        _uiState.value = state.copy(
            index = state.index + 1,
            answered = false,
            explanation = "",
            newBadgeNames = emptyList()
        )
    }

    fun restart() {
        _uiState.value = _uiState.value.copy(
            questions = _uiState.value.questions.shuffled(),
            index = 0,
            answered = false,
            explanation = "",
            correctCount = 0,
            answeredCount = 0,
            newBadgeNames = emptyList()
        )
    }
}
