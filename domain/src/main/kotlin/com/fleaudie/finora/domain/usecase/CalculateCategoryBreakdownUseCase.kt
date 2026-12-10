package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryBreakdownItem
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode

class CalculateCategoryBreakdownUseCase {
    operator fun invoke(
        transactions: List<Transaction>,
        categories: List<Category>,
        currencyCode: String,
        type: TransactionType,
    ): List<CategoryBreakdownItem> {
        require(type != TransactionType.TRANSFER) {
            "Transfers do not support category breakdown."
        }

        require(currencyCode.matches(Regex("[A-Z]{3}"))) {
            "Invalid currency code."
        }

        val filteredTransactions =
            transactions.filter {
                it.type == type &&
                    it.amount.currencyCode == currencyCode
            }

        if (filteredTransactions.isEmpty()) {
            return emptyList()
        }

        val categoriesById = categories.associateBy { it.id }

        val totalAmount = sumAmounts(filteredTransactions)

        return filteredTransactions
            .groupBy { requireNotNull(it.categoryId) }
            .map { (categoryId, categoryTransactions) ->
                CategoryTotal(
                    categoryId = categoryId,
                    amount = sumAmounts(categoryTransactions),
                    transactionCount = categoryTransactions.size,
                )
            }.sortedWith(
                compareByDescending<CategoryTotal> {
                    it.amount
                }.thenBy {
                    it.categoryId
                },
            ).map { categoryTotal ->
                CategoryBreakdownItem(
                    categoryId = categoryTotal.categoryId,
                    category = categoriesById[categoryTotal.categoryId],
                    totalAmount =
                        categoryTotal.amount.toMoneyOrNull(currencyCode),
                    transactionCount = categoryTotal.transactionCount,
                    percentage =
                        calculatePercentage(
                            amount = categoryTotal.amount,
                            total = totalAmount,
                        ),
                )
            }
    }

    private fun sumAmounts(transactions: List<Transaction>): BigInteger =
        transactions.fold(BigInteger.ZERO) { total, transaction ->
            total.add(
                BigInteger.valueOf(
                    transaction.amount.amountInMinorUnits,
                ),
            )
        }

    private fun calculatePercentage(
        amount: BigInteger,
        total: BigInteger,
    ): BigDecimal =
        BigDecimal(amount)
            .multiply(BigDecimal.valueOf(PERCENTAGE_MULTIPLIER))
            .divide(
                BigDecimal(total),
                PERCENTAGE_SCALE,
                RoundingMode.HALF_UP,
            )

    private fun BigInteger.toMoneyOrNull(currencyCode: String): Money? =
        try {
            Money(
                amountInMinorUnits = longValueExact(),
                currencyCode = currencyCode,
            )
        } catch (_: ArithmeticException) {
            null
        }

    private data class CategoryTotal(
        val categoryId: String,
        val amount: BigInteger,
        val transactionCount: Int,
    )

    private companion object {
        const val PERCENTAGE_MULTIPLIER = 100L
        const val PERCENTAGE_SCALE = 2
    }
}
