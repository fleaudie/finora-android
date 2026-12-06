package com.fleaudie.finora.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class FinoraColors(
    val income: Color,
    val expense: Color,
    val transfer: Color,
)

internal val LightFinoraColors =
    FinoraColors(
        income = LightIncome,
        expense = LightExpense,
        transfer = LightTransfer,
    )

internal val DarkFinoraColors =
    FinoraColors(
        income = DarkIncome,
        expense = DarkExpense,
        transfer = DarkTransfer,
    )

internal val LocalFinoraColors =
    staticCompositionLocalOf {
        LightFinoraColors
    }
