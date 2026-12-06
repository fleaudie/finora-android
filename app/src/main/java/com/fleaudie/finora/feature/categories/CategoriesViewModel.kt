package com.fleaudie.finora.feature.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.domain.repository.CategoryRepository
import com.fleaudie.finora.domain.usecase.SaveCategoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoriesViewModel
    @Inject
    constructor(
        private val repository: CategoryRepository,
        private val saveCategoryUseCase: SaveCategoryUseCase,
    ) : ViewModel() {
        private val _uiState =
            MutableStateFlow(CategoriesUiState())

        val uiState = _uiState.asStateFlow()

        private val _formState =
            MutableStateFlow<CategoryFormState?>(null)

        val formState = _formState.asStateFlow()

        init {
            observeCategories()
        }

        private fun observeCategories() {
            viewModelScope.launch {
                repository
                    .observeCategories()
                    .catch {
                        _uiState.update { state ->
                            state.copy(
                                isLoading = false,
                                hasError = true,
                            )
                        }
                    }.collect { categories ->
                        _uiState.update {
                            it.copy(
                                categories = categories,
                                isLoading = false,
                            )
                        }
                    }
            }
        }

        fun onEvent(event: CategoriesEvent) {
            when (event) {
                is CategoriesEvent.TypeSelected ->
                    _uiState.update {
                        it.copy(selectedType = event.type)
                    }

                is CategoriesEvent.ArchivedFilterChanged ->
                    _uiState.update {
                        it.copy(showArchived = event.showArchived)
                    }

                CategoriesEvent.CreateClicked ->
                    openCreateForm()

                is CategoriesEvent.EditClicked ->
                    openEditForm(event.category)

                CategoriesEvent.FormDismissed ->
                    closeForm()

                CategoriesEvent.SaveClicked ->
                    saveCategory()

                is CategoriesEvent.ArchiveStatusClicked ->
                    toggleArchiveStatus(event.category)

                CategoriesEvent.ErrorDismissed ->
                    _uiState.update {
                        it.copy(hasError = false)
                    }
            }
        }

        fun onFormEvent(event: CategoryFormEvent) {
            if (_uiState.value.isSaving) return

            _formState.update {
                it?.reduce(event)
            }
        }

        private fun openCreateForm() {
            if (!_uiState.value.isSaving) {
                _formState.value =
                    CategoryFormState(
                        type = _uiState.value.selectedType,
                    )
            }
        }

        private fun openEditForm(category: Category) {
            if (!_uiState.value.isSaving) {
                _formState.value = category.toFormState()
            }
        }

        private fun closeForm() {
            if (!_uiState.value.isSaving) {
                _formState.value = null
            }
        }

        private fun saveCategory() {
            if (_uiState.value.isSaving) return

            val form = _formState.value ?: return
            val category = form.toCategory()

            if (category == null) {
                _formState.update {
                    it?.copy(hasValidationError = true)
                }
            } else {
                executeWrite {
                    saveCategoryUseCase(category)

                    _uiState.update {
                        it.copy(
                            selectedType = category.type,
                            showArchived = category.isArchived,
                        )
                    }

                    _formState.value = null
                }
            }
        }

        private fun toggleArchiveStatus(category: Category) {
            executeWrite {
                val now = System.currentTimeMillis()

                if (category.isArchived) {
                    repository.restoreCategory(category.id, now)
                } else {
                    repository.archiveCategory(category.id, now)
                }

                _formState.value = null
            }
        }

        private fun executeWrite(operation: suspend () -> Unit) {
            if (_uiState.value.isSaving) return

            _uiState.update {
                it.copy(
                    isSaving = true,
                    hasError = false,
                )
            }

            viewModelScope.launch {
                try {
                    operation()
                } catch (exception: CancellationException) {
                    throw exception
                } catch (_: Exception) {
                    _uiState.update {
                        it.copy(hasError = true)
                    }
                } finally {
                    _uiState.update {
                        it.copy(isSaving = false)
                    }
                }
            }
        }
    }
