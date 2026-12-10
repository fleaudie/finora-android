package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.BackupPreview
import com.fleaudie.finora.domain.testing.BackupTestFixtures
import com.fleaudie.finora.domain.testing.FakeBackupRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class RestoreBackupUseCaseTest {
    private val backup = BackupTestFixtures.validBackup()
    private val empty = BackupTestFixtures.emptyBackup()

    private val repository = FakeBackupRepository(empty.data)

    private val useCase =
        RestoreBackupUseCase(
            repository = repository,
            validateBackup = ValidateBackupUseCase(),
        )

    @Test
    fun restoresFinancialSnapshot() =
        runTest {
            useCase(BackupPreview(backup))

            assertEquals(backup.data, repository.snapshot)
        }

    @Test
    fun invokesRepositoryExactlyOnce() =
        runTest {
            useCase(BackupPreview(backup))

            assertEquals(1, repository.restoreCalls)
        }

    @Test
    fun replacesExistingFinancialData() =
        runTest {
            repository.snapshot =
                backup.data.copy(
                    transactions = emptyList(),
                )

            useCase(BackupPreview(backup))

            assertEquals(backup.data, repository.snapshot)
        }

    @Test
    fun emptyBackupReplacesExistingData() =
        runTest {
            repository.snapshot = backup.data

            useCase(BackupPreview(empty))

            assertEquals(empty.data, repository.snapshot)
        }

    @Test
    fun invalidFormatPreventsRestore() =
        runTest {
            val invalid = backup.copy(format = "invalid")

            val result =
                runCatching {
                    useCase(BackupPreview(invalid))
                }

            assertThrows(IllegalArgumentException::class.java) {
                result.getOrThrow()
            }

            assertEquals(0, repository.restoreCalls)
        }

    @Test
    fun unsupportedVersionPreventsRestore() =
        runTest {
            val invalid =
                backup.copy(version = Int.MAX_VALUE)

            val result =
                runCatching {
                    useCase(BackupPreview(invalid))
                }

            assertThrows(IllegalArgumentException::class.java) {
                result.getOrThrow()
            }

            assertEquals(0, repository.restoreCalls)
        }

    @Test
    fun invalidRelationshipsPreserveExistingData() =
        runTest {
            repository.snapshot = backup.data

            val invalid =
                backup.copy(
                    data =
                        backup.data.copy(
                            accounts = emptyList(),
                        ),
                )

            val result =
                runCatching {
                    useCase(BackupPreview(invalid))
                }

            assertThrows(IllegalArgumentException::class.java) {
                result.getOrThrow()
            }

            assertEquals(0, repository.restoreCalls)
            assertEquals(backup.data, repository.snapshot)
        }

    @Test
    fun repositoryFailureIsPropagated() =
        runTest {
            val failure = IllegalStateException("Restore failed")
            repository.restoreFailure = failure

            val result =
                runCatching {
                    useCase(BackupPreview(backup))
                }

            assertEquals(failure, result.exceptionOrNull())
            assertEquals(empty.data, repository.snapshot)
        }

    @Test
    fun restoreDoesNotReadAnotherSnapshot() =
        runTest {
            useCase(BackupPreview(backup))

            assertEquals(0, repository.snapshotCalls)
        }
}
