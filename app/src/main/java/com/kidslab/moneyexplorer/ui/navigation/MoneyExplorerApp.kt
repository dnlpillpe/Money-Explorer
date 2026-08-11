package com.kidslab.moneyexplorer.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kidslab.moneyexplorer.data.repository.MoneyExplorerRepository
import com.kidslab.moneyexplorer.ui.MoneyExplorerViewModelFactory
import com.kidslab.moneyexplorer.ui.RootViewModel
import com.kidslab.moneyexplorer.ui.screens.awards.AwardsScreen
import com.kidslab.moneyexplorer.ui.screens.budget.BudgetScreen
import com.kidslab.moneyexplorer.ui.screens.goals.GoalsScreen
import com.kidslab.moneyexplorer.ui.screens.history.HistoryScreen
import com.kidslab.moneyexplorer.ui.screens.home.HomeScreen
import com.kidslab.moneyexplorer.ui.screens.quiz.QuizScreen
import com.kidslab.moneyexplorer.ui.screens.shop.ShopScreen
import com.kidslab.moneyexplorer.ui.screens.welcome.WelcomeScreen

@Composable
fun MoneyExplorerApp(repository: MoneyExplorerRepository) {
    val factory = MoneyExplorerViewModelFactory(repository)
    val rootViewModel: RootViewModel = viewModel(factory = factory)
    val onboardingDone by rootViewModel.onboardingDone.collectAsState()

    if (onboardingDone == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "\uD83D\uDCB0 Money Explorer",
                style = MaterialTheme.typography.headlineMedium
            )
        }
        return
    }

    // Se calcula una sola vez: cambiar el destino inicial reconstruiria el grafo.
    val startDestination = remember {
        if (onboardingDone == true) Routes.HOME else Routes.WELCOME
    }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute != null && currentRoute != Routes.WELCOME

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo(Routes.HOME) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                }
                            },
                            icon = {
                                Text(
                                    text = item.emoji,
                                    style = MaterialTheme.typography.titleLarge
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.WELCOME) {
                WelcomeScreen(
                    viewModel = viewModel(factory = factory),
                    onFinished = {
                        rootViewModel.markOnboardingDone()
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.WELCOME) { inclusive = true }
                        }
                    }
                )
            }
            composable(Routes.HOME) {
                HomeScreen(
                    viewModel = viewModel(factory = factory),
                    onOpenQuiz = { navController.navigate(Routes.QUIZ) },
                    onOpenHistory = { navController.navigate(Routes.HISTORY) },
                    onOpenGoals = { navController.navigate(Routes.GOALS) }
                )
            }
            composable(Routes.BUDGET) {
                BudgetScreen(viewModel = viewModel(factory = factory))
            }
            composable(Routes.SHOP) {
                ShopScreen(viewModel = viewModel(factory = factory))
            }
            composable(Routes.QUIZ) {
                QuizScreen(viewModel = viewModel(factory = factory))
            }
            composable(Routes.GOALS) {
                GoalsScreen(viewModel = viewModel(factory = factory))
            }
            composable(Routes.HISTORY) {
                HistoryScreen(viewModel = viewModel(factory = factory))
            }
            composable(Routes.AWARDS) {
                AwardsScreen(viewModel = viewModel(factory = factory))
            }
        }
    }
}
