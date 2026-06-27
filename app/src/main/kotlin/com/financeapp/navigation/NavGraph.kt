package com.financeapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.financeapp.feature.account.AccountCreateScreen
import com.financeapp.feature.account.AccountDetailScreen
import com.financeapp.feature.account.AccountListScreen
import com.financeapp.feature.auth.AuthScreen
import com.financeapp.feature.auth.PinSetupScreen
import com.financeapp.feature.auth.PinVerifyScreen
import com.financeapp.feature.budget.BudgetCreateScreen
import com.financeapp.feature.budget.BudgetDetailScreen
import com.financeapp.feature.budget.BudgetListScreen
import com.financeapp.feature.dashboard.DashboardScreen
import com.financeapp.feature.goal.GoalCreateScreen
import com.financeapp.feature.goal.GoalDetailScreen
import com.financeapp.feature.goal.GoalListScreen
import com.financeapp.feature.report.ReportScreen
import com.financeapp.feature.settings.SettingsScreen
import com.financeapp.feature.transaction.TransactionCreateScreen
import com.financeapp.feature.transaction.TransactionDetailScreen
import com.financeapp.feature.transaction.TransactionEditScreen
import com.financeapp.feature.transaction.TransactionListScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    isAuthenticated: Boolean,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = if (isAuthenticated) Screen.Dashboard.route else Screen.Auth.route,
        modifier = modifier
    ) {
        composable(Screen.Auth.route) {
            AuthScreen(
                onAuthenticated = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.PinSetup.route) {
            PinSetupScreen(
                onComplete = { navController.popBackStack() }
            )
        }

        composable(Screen.PinVerify.route) {
            PinVerifyScreen(
                onVerified = { navController.popBackStack() }
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigateToTransactions = { navController.navigate(Screen.Transactions.route) },
                onNavigateToBudgets = { navController.navigate(Screen.Budgets.route) },
                onNavigateToAccounts = { navController.navigate(Screen.Accounts.route) },
                onNavigateToGoals = { navController.navigate(Screen.Goals.route) },
                onNavigateToReports = { navController.navigate(Screen.Reports.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }

        composable(Screen.Transactions.route) {
            TransactionListScreen(
                onTransactionClick = { id -> navController.navigate(Screen.TransactionDetail.createRoute(id)) },
                onCreateClick = { navController.navigate(Screen.TransactionCreate.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.TransactionDetail.route,
            arguments = listOf(navArgument("transactionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val transactionId = backStackEntry.arguments?.getString("transactionId") ?: return@composable
            TransactionDetailScreen(
                transactionId = transactionId,
                onEditClick = { navController.navigate(Screen.TransactionEdit.createRoute(transactionId)) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.TransactionCreate.route) {
            TransactionCreateScreen(
                onSaved = { navController.popBackStack() },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.TransactionEdit.route,
            arguments = listOf(navArgument("transactionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val transactionId = backStackEntry.arguments?.getString("transactionId") ?: return@composable
            TransactionEditScreen(
                transactionId = transactionId,
                onSaved = { navController.popBackStack() },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Budgets.route) {
            BudgetListScreen(
                onBudgetClick = { id -> navController.navigate(Screen.BudgetDetail.createRoute(id)) },
                onCreateClick = { navController.navigate(Screen.BudgetCreate.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.BudgetDetail.route,
            arguments = listOf(navArgument("budgetId") { type = NavType.StringType })
        ) { backStackEntry ->
            val budgetId = backStackEntry.arguments?.getString("budgetId") ?: return@composable
            BudgetDetailScreen(
                budgetId = budgetId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.BudgetCreate.route) {
            BudgetCreateScreen(
                onSaved = { navController.popBackStack() },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Reports.route) {
            ReportScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Accounts.route) {
            AccountListScreen(
                onAccountClick = { id -> navController.navigate(Screen.AccountDetail.createRoute(id)) },
                onCreateClick = { navController.navigate(Screen.AccountCreate.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.AccountCreate.route) {
            AccountCreateScreen(
                onSaved = { navController.popBackStack() },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.AccountDetail.route,
            arguments = listOf(navArgument("accountId") { type = NavType.StringType })
        ) { backStackEntry ->
            val accountId = backStackEntry.arguments?.getString("accountId") ?: return@composable
            AccountDetailScreen(
                accountId = accountId,
                onEditClick = { navController.navigate(Screen.AccountEdit.createRoute(accountId)) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.AccountEdit.route,
            arguments = listOf(navArgument("accountId") { type = NavType.StringType })
        ) { backStackEntry ->
            val accountId = backStackEntry.arguments?.getString("accountId") ?: return@composable
            AccountCreateScreen(
                accountId = accountId,
                onSaved = { navController.popBackStack() },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Goals.route) {
            GoalListScreen(
                onGoalClick = { id -> navController.navigate(Screen.GoalDetail.createRoute(id)) },
                onCreateClick = { navController.navigate(Screen.GoalCreate.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.GoalDetail.route,
            arguments = listOf(navArgument("goalId") { type = NavType.StringType })
        ) { backStackEntry ->
            val goalId = backStackEntry.arguments?.getString("goalId") ?: return@composable
            GoalDetailScreen(
                goalId = goalId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.GoalCreate.route) {
            GoalCreateScreen(
                onSaved = { navController.popBackStack() },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
