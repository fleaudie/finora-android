package com.fleaudie.finora.core.model

data class BudgetProgress(
    val budget: Budget,
    val spentAmount: Money?,
    val remainingAmount: Money?,
    val usagePercentage: Double,
    val status: BudgetStatus,
)
