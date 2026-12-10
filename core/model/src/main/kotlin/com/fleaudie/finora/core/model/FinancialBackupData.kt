package com.fleaudie.finora.core.model

data class FinancialBackupData(
    val accounts: List<Account>,
    val categories: List<Category>,
    val transactions: List<Transaction>,
    val budgets: List<Budget>,
)
