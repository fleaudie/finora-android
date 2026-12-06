package com.fleaudie.finora.core.model

data class Account(
    val id: String,
    val name: String,
    val type: AccountType,
    val openingBalance: Money,
    val createdAt: Long,
    val updatedAt: Long,
    val isArchived: Boolean = false,
) {
    init {
        require(id.isNotBlank()) {
            "Account ID must not be blank."
        }

        require(name.isNotBlank()) {
            "Account name must not be blank."
        }
    }
}
