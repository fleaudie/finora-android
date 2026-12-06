package com.fleaudie.finora.feature.accounts

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.AccountType
import com.fleaudie.finora.domain.usecase.SaveAccountUseCase
import com.fleaudie.finora.ui.util.MoneyFormatter
import java.util.UUID

data class AccountFormState(
    val originalAccount: Account? = null,
    val name: String = "",
    val type: AccountType = AccountType.BANK_ACCOUNT,
    val currencyCode: String = "TRY",
    val openingBalance: String = "0",
    val hasValidationError: Boolean = false,
)

internal fun AccountFormState.toAccount(): Account? {
    val trimmedName = name.trim()

    val money =
        MoneyFormatter.parse(
            input = openingBalance,
            currencyCode = currencyCode,
        )

    if (
        trimmedName.isEmpty() ||
        trimmedName.length > SaveAccountUseCase.MAX_NAME_LENGTH ||
        money == null
    ) {
        return null
    }

    val now = System.currentTimeMillis()

    return Account(
        id = originalAccount?.id ?: UUID.randomUUID().toString(),
        name = trimmedName,
        type = type,
        openingBalance = money,
        createdAt = originalAccount?.createdAt ?: now,
        updatedAt = now,
        isArchived = originalAccount?.isArchived ?: false,
    )
}

internal fun Account.toFormState(): AccountFormState =
    AccountFormState(
        originalAccount = this,
        name = name,
        type = type,
        currencyCode = openingBalance.currencyCode,
        openingBalance = MoneyFormatter.toInput(openingBalance),
    )
