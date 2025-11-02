package com.ballabotond.wearosfinances.presentation.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Accounts : Screen("accounts")
    object AddAccount : Screen("add_account")
    object AccountDetail : Screen("account_detail/{accountId}") {
        fun createRoute(accountId: Long) = "account_detail/$accountId"
    }
    object AddTransaction : Screen("add_transaction/{accountId}") {
        fun createRoute(accountId: Long) = "add_transaction/$accountId"
    }
    object Transfer : Screen("transfer")
    object QuickTransaction : Screen("quick_transaction")
    object Settings : Screen("settings")
}
