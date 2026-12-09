package com.fleaudie.finora.core.model

import java.time.YearMonth

data class Budget(
    val id: String,
    val categoryId: String,
    val month: YearMonth,
    val amount: Money,
)
