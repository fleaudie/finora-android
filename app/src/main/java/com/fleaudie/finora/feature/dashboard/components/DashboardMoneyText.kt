package com.fleaudie.finora.feature.dashboard.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.ui.util.MoneyFormatter

@Composable
internal fun dashboardMoneyText(money: Money?): String =
    if (money == null) {
        stringResource(R.string.dashboard_amount_unavailable)
    } else {
        MoneyFormatter.format(money)
    }
