package com.kidslab.moneyexplorer.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidslab.moneyexplorer.data.repository.MoneyExplorerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Decide si hay que mostrar la bienvenida o ir directamente a Mi dinero. */
class RootViewModel(private val repository: MoneyExplorerRepository) : ViewModel() {

    private val _onboardingDone = MutableStateFlow<Boolean?>(null)
    val onboardingDone: StateFlow<Boolean?> = _onboardingDone.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            _onboardingDone.value = repository.getProfile().onboardingDone
        }
    }

    fun markOnboardingDone() {
        _onboardingDone.value = true
    }
}
