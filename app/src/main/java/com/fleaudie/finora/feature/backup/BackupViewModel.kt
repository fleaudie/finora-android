package com.fleaudie.finora.feature.backup

import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fleaudie.finora.core.model.BackupPreview
import com.fleaudie.finora.domain.usecase.CreateBackupUseCase
import com.fleaudie.finora.domain.usecase.PreviewBackupUseCase
import com.fleaudie.finora.domain.usecase.RestoreBackupUseCase
import com.fleaudie.finora.feature.backup.file.BackupFileException
import com.fleaudie.finora.feature.backup.file.BackupFileHandler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.DateTimeException
import javax.inject.Inject

@HiltViewModel
class BackupViewModel
    internal constructor(
        private val createBackup: CreateBackupUseCase,
        private val previewBackup: PreviewBackupUseCase,
        private val restoreBackup: RestoreBackupUseCase,
        private val fileHandler: BackupFileHandler,
        private val computationDispatcher: CoroutineDispatcher,
        private val currentTimeMillis: () -> Long,
    ) : ViewModel() {
        @Inject
        constructor(
            createBackup: CreateBackupUseCase,
            previewBackup: PreviewBackupUseCase,
            restoreBackup: RestoreBackupUseCase,
            fileHandler: BackupFileHandler,
        ) : this(
            createBackup = createBackup,
            previewBackup = previewBackup,
            restoreBackup = restoreBackup,
            fileHandler = fileHandler,
            computationDispatcher = Dispatchers.Default,
            currentTimeMillis = System::currentTimeMillis,
        )

        private val _uiState =
            MutableStateFlow<BackupUiState>(BackupUiState.Idle)

        val uiState = _uiState.asStateFlow()

        private var pendingPreview: BackupPreview? = null

        fun onAction(action: BackupAction) {
            when (action) {
                is BackupAction.CreateBackup -> createBackupFile(action.uri, action.password)
                is BackupAction.SelectRestoreFile -> readBackupFile(action.uri, action.password)
                BackupAction.ConfirmRestore -> confirmRestore()
                BackupAction.CancelRestore -> cancelRestore()
                BackupAction.DismissResult -> dismissResult()
            }
        }

        private fun createBackupFile(
            uri: String,
            password: String,
        ) {
            if (_uiState.value != BackupUiState.Idle) {
                return
            }

            _uiState.value =
                BackupUiState.Loading(BackupOperation.CREATING)

            viewModelScope.launch {
                executeOperation(BackupError.CREATE_FAILED) {
                    val content =
                        withContext(computationDispatcher) {
                            BackupEncryption.encrypt(createBackup(currentTimeMillis()), password)
                        }

                    writeBackupFile(uri, content)
                }
            }
        }

        private suspend fun writeBackupFile(
            uri: String,
            content: String,
        ) {
            executeOperation(BackupError.WRITE_FAILED) {
                fileHandler.write(uri, content)

                _uiState.value = BackupUiState.BackupCreated
            }
        }

        private fun readBackupFile(
            uri: String,
            password: String,
        ) {
            if (_uiState.value != BackupUiState.Idle) {
                return
            }

            pendingPreview = null

            _uiState.value =
                BackupUiState.Loading(BackupOperation.READING)

            viewModelScope.launch {
                executeOperation(BackupError.READ_FAILED) {
                    val content = fileHandler.read(uri)

                    prepareRestorePreview(content, password)
                }
            }
        }

        private suspend fun prepareRestorePreview(
            content: String,
            password: String,
        ) {
            executeOperation(BackupError.INVALID_BACKUP) {
                val preview =
                    withContext(computationDispatcher) {
                        previewBackup(BackupEncryption.decrypt(content, password))
                    }

                pendingPreview = preview

                _uiState.value =
                    BackupUiState.RestorePreview(preview.summary)
            }
        }

        private fun confirmRestore() {
            if (_uiState.value !is BackupUiState.RestorePreview) {
                return
            }

            val preview = pendingPreview ?: return

            pendingPreview = null

            _uiState.value =
                BackupUiState.Loading(BackupOperation.RESTORING)

            viewModelScope.launch {
                executeOperation(BackupError.RESTORE_FAILED) {
                    withContext(computationDispatcher) {
                        restoreBackup(preview)
                    }

                    _uiState.value = BackupUiState.BackupRestored
                }
            }
        }

        private fun cancelRestore() {
            if (_uiState.value is BackupUiState.RestorePreview) {
                pendingPreview = null

                _uiState.value = BackupUiState.Idle
            }
        }

        private fun dismissResult() {
            when (_uiState.value) {
                BackupUiState.BackupCreated,
                BackupUiState.BackupRestored,
                is BackupUiState.Error,
                -> {
                    pendingPreview = null

                    _uiState.value = BackupUiState.Idle
                }

                else -> Unit
            }
        }

        private suspend fun executeOperation(
            fallbackError: BackupError,
            operation: suspend () -> Unit,
        ) {
            try {
                operation()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: IOException) {
                handleOperationFailure(exception, fallbackError)
            } catch (exception: java.security.GeneralSecurityException) {
                handleOperationFailure(exception, fallbackError)
            } catch (exception: SecurityException) {
                handleOperationFailure(exception, fallbackError)
            } catch (exception: IllegalArgumentException) {
                handleOperationFailure(exception, fallbackError)
            } catch (exception: IllegalStateException) {
                handleOperationFailure(exception, fallbackError)
            } catch (exception: SQLiteException) {
                handleOperationFailure(exception, fallbackError)
            } catch (exception: DateTimeException) {
                handleOperationFailure(exception, fallbackError)
            }
        }

        private fun handleOperationFailure(
            exception: Exception,
            fallbackError: BackupError,
        ) {
            pendingPreview = null

            _uiState.value =
                BackupUiState.Error(
                    mapError(exception, fallbackError),
                )
        }

        private fun mapError(
            exception: Exception,
            fallbackError: BackupError,
        ): BackupError =
            when (exception) {
                is BackupFileException.FileTooLarge ->
                    BackupError.FILE_TOO_LARGE

                is BackupFileException.EmptyFile ->
                    BackupError.EMPTY_FILE

                else -> fallbackError
            }
    }
