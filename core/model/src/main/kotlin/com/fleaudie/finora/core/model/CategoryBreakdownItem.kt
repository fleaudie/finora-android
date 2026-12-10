package com.fleaudie.finora.core.model

import java.math.BigDecimal

data class CategoryBreakdownItem(
    val categoryId: String,
    val category: Category?,
    val totalAmount: Money?,
    val transactionCount: Int,
    val percentage: BigDecimal,
)
