package com.fleaudie.finora.core.model

data class Transaction(
    val id: String,
    val type: TransactionType,
    val amount: Money,
    val accountId: String,
    val categoryId: String? = null,
    val destinationAccountId: String? = null,
    val note: String = "",
    val occurredAt: Long,
    val createdAt: Long,
    val updatedAt: Long,
) {
    init {
        require(id.isNotBlank()) {
            "Transaction ID must not be blank."
        }

        require(accountId.isNotBlank()) {
            "Account ID must not be blank."
        }

        require(amount.amountInMinorUnits > 0) {
            "Transaction amount must be positive."
        }

        when (type) {
            TransactionType.INCOME,
            TransactionType.EXPENSE,
            -> {
                require(!categoryId.isNullOrBlank()) {
                    "Category ID is required."
                }

                require(destinationAccountId == null) {
                    "Destination account is not allowed."
                }
            }

            TransactionType.TRANSFER -> {
                require(!destinationAccountId.isNullOrBlank()) {
                    "Destination account is required."
                }

                require(accountId != destinationAccountId) {
                    "Transfer accounts must be different."
                }

                require(categoryId == null) {
                    "Transfer cannot have a category."
                }
            }
        }
    }
}
