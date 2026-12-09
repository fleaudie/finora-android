package com.fleaudie.finora.feature.transactions

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fleaudie.finora.feature.transactions.components.TransactionForm

@Composable
fun AddTransactionScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransactionsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var hasOpenedForm by rememberSaveable {
        mutableStateOf(false)
    }

    BackHandler(enabled = true) {
        if (!state.isBusy) {
            onBackClick()
        }
    }

    LaunchedEffect(
        state.isLoading,
        state.isBusy,
        state.form,
    ) {
        when {
            state.isLoading || state.isBusy -> Unit

            state.form != null -> {
                hasOpenedForm = true
            }

            hasOpenedForm -> {
                onBackClick()
            }

            else -> {
                viewModel.openCreateForm()
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        if (state.isLoading) {
            CircularProgressIndicator()
        }
    }

    state.form?.let { form ->
        TransactionForm(
            state = state,
            form = form,
            viewModel = viewModel,
        )
    }
}
