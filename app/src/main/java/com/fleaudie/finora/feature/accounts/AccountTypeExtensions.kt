package com.fleaudie.finora.feature.accounts

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.AccountType

internal val AccountType.labelRes: Int
    get() =
        when (this) {
            AccountType.CASH -> R.string.account_type_cash
            AccountType.BANK_ACCOUNT -> R.string.account_type_bank
            AccountType.CREDIT_CARD -> R.string.account_type_credit_card
            AccountType.SAVINGS -> R.string.account_type_savings
            AccountType.INVESTMENT -> R.string.account_type_investment
            AccountType.OTHER -> R.string.account_type_other
        }

internal val AccountType.icon: ImageVector
    get() =
        when (this) {
            AccountType.CASH -> Icons.Default.CheckCircle
            AccountType.BANK_ACCOUNT -> Icons.Default.Home
            AccountType.CREDIT_CARD -> Icons.Default.AccountBox
            AccountType.SAVINGS -> Icons.Default.Favorite
            AccountType.INVESTMENT -> Icons.Default.Star
            AccountType.OTHER -> Icons.Default.Info
        }
