package com.fleaudie.finora.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.fleaudie.finora.feature.accounts.AccountsScreen
import com.fleaudie.finora.feature.analytics.AnalyticsScreen
import com.fleaudie.finora.feature.budget.BudgetScreen
import com.fleaudie.finora.feature.categories.CategoriesScreen
import com.fleaudie.finora.feature.dashboard.DashboardScreen
import com.fleaudie.finora.feature.settings.SettingsScreen
import com.fleaudie.finora.feature.transactions.AddTransactionScreen
import com.fleaudie.finora.feature.transactions.TransactionsScreen

@Composable
fun FinoraNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = FinoraDestination.DASHBOARD.route,
        modifier = modifier,
    ) {
        topLevelDestinations(navController)
        secondaryDestinations(navController)
    }
}

private fun NavGraphBuilder.topLevelDestinations(navController: NavHostController) {
    composable(FinoraDestination.DASHBOARD.route) {
        DashboardScreen(
            onViewAccounts = {
                navController.navigateToTopLevel(
                    FinoraDestination.ACCOUNTS,
                )
            },
            onViewTransactions = {
                navController.navigateToTopLevel(
                    FinoraDestination.TRANSACTIONS,
                )
            },
            onViewBudgets = {
                navController.navigate(BUDGETS_ROUTE) {
                    launchSingleTop = true
                }
            },
        )
    }

    composable(FinoraDestination.TRANSACTIONS.route) {
        TransactionsScreen(
            onManageCategories = {
                navController.navigate(CATEGORIES_ROUTE) {
                    launchSingleTop = true
                }
            },
        )
    }

    composable(FinoraDestination.ACCOUNTS.route) {
        AccountsScreen()
    }

    composable(FinoraDestination.ANALYTICS.route) {
        AnalyticsScreen()
    }

    composable(FinoraDestination.SETTINGS.route) {
        SettingsScreen()
    }
}

private fun NavGraphBuilder.secondaryDestinations(navController: NavHostController) {
    composable(ADD_TRANSACTION_ROUTE) {
        AddTransactionScreen(
            onBackClick = {
                navController.popBackStack()
            },
        )
    }

    composable(CATEGORIES_ROUTE) {
        CategoriesScreen(
            onBack = {
                navController.popBackStack()
            },
        )
    }

    composable(BUDGETS_ROUTE) {
        BudgetScreen(
            onBack = {
                navController.popBackStack()
            },
        )
    }
}
