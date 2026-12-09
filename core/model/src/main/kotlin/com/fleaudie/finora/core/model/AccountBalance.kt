package com.fleaudie.finora.core.model

data class AccountBalance(
    val account: Account,
    val currentBalance: Money?,
)
