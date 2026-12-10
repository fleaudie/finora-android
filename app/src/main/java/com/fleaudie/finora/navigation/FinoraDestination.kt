package com.fleaudie.finora.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.fleaudie.finora.R

enum class FinoraDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    DASHBOARD(
        route = "dashboard",
        labelRes = R.string.nav_home,
        icon = Icons.Default.Home,
    ),
    TRANSACTIONS(
        route = "transactions",
        labelRes = R.string.nav_activity,
        Icons.AutoMirrored.Filled.List,
    ),
    ACCOUNTS(
        route = "accounts",
        labelRes = R.string.nav_accounts,
        icon = Icons.Default.AccountBox,
    ),
    ANALYTICS(
        route = "analytics",
        labelRes = R.string.nav_insights,
        icon = Icons.Default.Info,
    ),
    SETTINGS(
        route = "settings",
        labelRes = R.string.nav_settings,
        icon = Icons.Default.Settings,
    ),
}

internal const val ADD_TRANSACTION_ROUTE = "add_transaction"
internal const val CATEGORIES_ROUTE = "categories"

internal const val BUDGETS_ROUTE = "budgets"
