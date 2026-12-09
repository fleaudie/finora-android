package com.fleaudie.finora.feature.budget

internal object BudgetStateReducer {
    fun reduce(
        state: BudgetUiState,
        action: BudgetUiAction,
    ): BudgetUiState =
        when (action) {
            BudgetUiAction.OpenCreateForm ->
                openCreateForm(state)

            is BudgetUiAction.OpenEditForm ->
                openEditForm(state, action)

            BudgetUiAction.CloseForm ->
                if (state.isBusy) {
                    state
                } else {
                    state.copy(
                        form = null,
                        hasOperationError = false,
                    )
                }

            is BudgetUiAction.CategoryChanged ->
                updateForm(state) {
                    it.copy(categoryId = action.categoryId)
                }

            is BudgetUiAction.CurrencyChanged ->
                updateForm(state) {
                    it.copy(
                        currencyCode = action.currencyCode,
                        amountInput = "",
                    )
                }

            is BudgetUiAction.AmountChanged ->
                updateForm(state) {
                    it.copy(amountInput = action.amount)
                }

            is BudgetUiAction.RequestDeletion ->
                requestDeletion(state, action)

            BudgetUiAction.CancelDeletion ->
                if (state.isBusy) {
                    state
                } else {
                    state.copy(
                        pendingDeletion = null,
                        hasOperationError = false,
                    )
                }

            BudgetUiAction.DismissError ->
                state.copy(hasOperationError = false)

            else -> state
        }

    private fun openCreateForm(state: BudgetUiState): BudgetUiState =
        if (state.canOpenOverlay) {
            state.copy(
                form =
                    BudgetFormState(
                        month = state.selectedMonth,
                        categoryId =
                            state.availableCategories.firstOrNull()?.id,
                        currencyCode =
                            state.availableCurrencies.firstOrNull()
                                ?: "TRY",
                    ),
                hasOperationError = false,
            )
        } else {
            state
        }

    private fun openEditForm(
        state: BudgetUiState,
        action: BudgetUiAction.OpenEditForm,
    ): BudgetUiState =
        if (state.canEditBudget(action.budget)) {
            state.copy(
                form = action.budget.toFormState(),
                hasOperationError = false,
            )
        } else {
            state
        }

    private fun updateForm(
        state: BudgetUiState,
        transform: (BudgetFormState) -> BudgetFormState,
    ): BudgetUiState {
        val form = state.form

        return if (!state.isBusy && form != null) {
            state.copy(
                form =
                    transform(form).copy(
                        hasValidationError = false,
                    ),
                hasOperationError = false,
            )
        } else {
            state
        }
    }

    private fun requestDeletion(
        state: BudgetUiState,
        action: BudgetUiAction.RequestDeletion,
    ): BudgetUiState =
        if (
            state.canOpenOverlay &&
            action.budget.month == state.selectedMonth
        ) {
            state.copy(
                pendingDeletion = action.budget,
                hasOperationError = false,
            )
        } else {
            state
        }
}
