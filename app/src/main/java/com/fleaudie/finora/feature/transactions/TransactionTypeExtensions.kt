package com.fleaudie.finora.feature.transactions

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.ui.graphics.vector.ImageVector
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.TransactionType

internal val TransactionType.labelRes: Int
    get() =
        when (this) {
            TransactionType.INCOME -> R.string.transaction_income
            TransactionType.EXPENSE -> R.string.transaction_expense
            TransactionType.TRANSFER -> R.string.transaction_transfer
        }

internal val TransactionType.icon: ImageVector
    get() =
        when (this) {
            TransactionType.INCOME -> Icons.Default.ArrowDownward
            TransactionType.EXPENSE -> Icons.Default.ArrowUpward
            TransactionType.TRANSFER -> Icons.Default.SwapHoriz
        }
