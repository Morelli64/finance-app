package com.financeapp.navigation

sealed class Screen(val route: String) {
    data object Auth : Screen("auth")
    data object Dashboard : Screen("dashboard")
    data object Transactions : Screen("transactions")
    data object TransactionDetail : Screen("transactions/{transactionId}") {
        fun createRoute(transactionId: String) = "transactions/$transactionId"
    }
    data object TransactionCreate : Screen("transactions/create")
    data object TransactionEdit : Screen("transactions/{transactionId}/edit") {
        fun createRoute(transactionId: String) = "transactions/$transactionId/edit"
    }
    data object Budgets : Screen("budgets")
    data object BudgetDetail : Screen("budgets/{budgetId}") {
        fun createRoute(budgetId: String) = "budgets/$budgetId"
    }
    data object BudgetCreate : Screen("budgets/create")
    data object Reports : Screen("reports")
    data object Accounts : Screen("accounts")
    data object AccountDetail : Screen("accounts/{accountId}") {
        fun createRoute(accountId: String) = "accounts/$accountId"
    }
    data object AccountCreate : Screen("accounts/create")
    data object AccountEdit : Screen("accounts/{accountId}/edit") {
        fun createRoute(accountId: String) = "accounts/$accountId/edit"
    }
    data object Goals : Screen("goals")
    data object GoalDetail : Screen("goals/{goalId}") {
        fun createRoute(goalId: String) = "goals/$goalId"
    }
    data object GoalCreate : Screen("goals/create")
    data object Settings : Screen("settings")
    data object PinSetup : Screen("auth/pin-setup")
    data object PinVerify : Screen("auth/pin-verify")
}
