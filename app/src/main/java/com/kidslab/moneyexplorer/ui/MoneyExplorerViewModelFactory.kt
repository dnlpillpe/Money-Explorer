package com.kidslab.moneyexplorer.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.kidslab.moneyexplorer.data.repository.MoneyExplorerRepository
import com.kidslab.moneyexplorer.ui.screens.awards.AwardsViewModel
import com.kidslab.moneyexplorer.ui.screens.budget.BudgetViewModel
import com.kidslab.moneyexplorer.ui.screens.goals.GoalsViewModel
import com.kidslab.moneyexplorer.ui.screens.history.HistoryViewModel
import com.kidslab.moneyexplorer.ui.screens.home.HomeViewModel
import com.kidslab.moneyexplorer.ui.screens.quiz.QuizViewModel
import com.kidslab.moneyexplorer.ui.screens.shop.ShopViewModel
import com.kidslab.moneyexplorer.ui.screens.welcome.WelcomeViewModel

/** Fabrica manual de ViewModels: sin librerias de inyeccion, MVVM sencillo. */
class MoneyExplorerViewModelFactory(
    private val repository: MoneyExplorerRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(RootViewModel::class.java) -> RootViewModel(repository) as T
            modelClass.isAssignableFrom(WelcomeViewModel::class.java) -> WelcomeViewModel(repository) as T
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> HomeViewModel(repository) as T
            modelClass.isAssignableFrom(BudgetViewModel::class.java) -> BudgetViewModel(repository) as T
            modelClass.isAssignableFrom(ShopViewModel::class.java) -> ShopViewModel(repository) as T
            modelClass.isAssignableFrom(QuizViewModel::class.java) -> QuizViewModel(repository) as T
            modelClass.isAssignableFrom(GoalsViewModel::class.java) -> GoalsViewModel(repository) as T
            modelClass.isAssignableFrom(HistoryViewModel::class.java) -> HistoryViewModel(repository) as T
            modelClass.isAssignableFrom(AwardsViewModel::class.java) -> AwardsViewModel(repository) as T
            else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
        }
    }
}
