package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.domain.repository.AccountRepository
import java.util.Currency

class SaveAccountUseCase(
    private val repository: AccountRepository,
) {
    suspend operator fun invoke(account: Account) {
        val name = account.name.trim()

        require(name.isNotEmpty())
        require(name.length <= MAX_NAME_LENGTH)

        Currency.getInstance(account.openingBalance.currencyCode)

        repository.saveAccount(
            account.copy(name = name),
        )
    }

    companion object {
        const val MAX_NAME_LENGTH = 50
    }
}
