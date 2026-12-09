package com.fleaudie.finora.feature.transactions

internal fun reduceFormEvent(
    state: TransactionsUiState,
    form: TransactionFormState,
    event: TransactionFormEvent,
): TransactionFormState =
    when (event) {
        is TransactionFormEvent.TypeChanged ->
            form.copy(
                type = event.type,
                categoryId = null,
                destinationAccountId = null,
            )

        is TransactionFormEvent.AmountChanged ->
            form.copy(amount = event.amount)

        is TransactionFormEvent.AccountChanged ->
            changeAccount(
                state = state,
                form = form,
                accountId = event.accountId,
            )

        is TransactionFormEvent.CategoryChanged ->
            form.copy(categoryId = event.categoryId)

        is TransactionFormEvent.DestinationAccountChanged ->
            form.copy(destinationAccountId = event.accountId)

        is TransactionFormEvent.NoteChanged ->
            form.copy(note = event.note)

        is TransactionFormEvent.DateChanged ->
            form.copy(occurredAt = event.occurredAt)
    }

private fun changeAccount(
    state: TransactionsUiState,
    form: TransactionFormState,
    accountId: String,
): TransactionFormState {
    val account =
        state.activeAccounts.firstOrNull {
            it.id == accountId
        } ?: return form

    val currencyChanged =
        state.selectedCurrencyCode !=
            account.openingBalance.currencyCode

    return form.copy(
        accountId = account.id,
        destinationAccountId = null,
        amount = if (currencyChanged) "" else form.amount,
    )
}
