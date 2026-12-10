package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.BackupFormat
import com.fleaudie.finora.domain.testing.BackupTestFixtures
import com.fleaudie.finora.domain.testing.FakeBackupCodec
import com.fleaudie.finora.domain.testing.FakeBackupRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class CreateBackupUseCaseTest {
    private val backup = BackupTestFixtures.validBackup()
    private val repository = FakeBackupRepository(backup.data)
    private val codec = FakeBackupCodec(backup)

    private val useCase =
        CreateBackupUseCase(
            repository = repository,
            codec = codec,
            validateBackup = ValidateBackupUseCase(),
        )

    @Test
    fun returnsEncodedBackup() =
        runTest {
            assertEquals(
                codec.encodedContent,
                useCase(backup.createdAt),
            )
        }

    @Test
    fun readsSnapshotExactlyOnce() =
        runTest {
            useCase(backup.createdAt)

            assertEquals(1, repository.snapshotCalls)
        }

    @Test
    fun preservesFinancialSnapshot() =
        runTest {
            useCase(backup.createdAt)

            assertEquals(
                backup.data,
                codec.lastEncodedBackup?.data,
            )
        }

    @Test
    fun usesCurrentBackupFormat() =
        runTest {
            useCase(backup.createdAt)

            assertEquals(
                BackupFormat.IDENTIFIER,
                codec.lastEncodedBackup?.format,
            )

            assertEquals(
                BackupFormat.CURRENT_VERSION,
                codec.lastEncodedBackup?.version,
            )
        }

    @Test
    fun preservesProvidedTimestamp() =
        runTest {
            val timestamp = 1_800_000_000_000L

            useCase(timestamp)

            assertEquals(
                timestamp,
                codec.lastEncodedBackup?.createdAt,
            )
        }

    @Test
    fun emptySnapshotCanBeEncoded() =
        runTest {
            repository.snapshot =
                BackupTestFixtures.emptyBackup().data

            useCase(backup.createdAt)

            assertEquals(
                repository.snapshot,
                codec.lastEncodedBackup?.data,
            )
        }

    @Test
    fun invalidTimestampPreventsEncoding() =
        runTest {
            val result =
                runCatching {
                    useCase(-1L)
                }

            assertThrows(IllegalArgumentException::class.java) {
                result.getOrThrow()
            }

            assertEquals(0, codec.encodeCalls)
            assertNull(codec.lastEncodedBackup)
        }

    @Test
    fun invalidSnapshotPreventsEncoding() =
        runTest {
            repository.snapshot =
                backup.data.copy(
                    accounts = emptyList(),
                )

            val result =
                runCatching {
                    useCase(backup.createdAt)
                }

            assertThrows(IllegalArgumentException::class.java) {
                result.getOrThrow()
            }

            assertEquals(0, codec.encodeCalls)
        }

    @Test
    fun snapshotFailureIsPropagated() =
        runTest {
            val failure = IllegalStateException("Snapshot failed")
            repository.snapshotFailure = failure

            val result =
                runCatching {
                    useCase(backup.createdAt)
                }

            assertEquals(failure, result.exceptionOrNull())
            assertEquals(0, codec.encodeCalls)
        }

    @Test
    fun encodingFailureIsPropagated() =
        runTest {
            val failure = IllegalArgumentException("Encoding failed")
            codec.encodeFailure = failure

            val result =
                runCatching {
                    useCase(backup.createdAt)
                }

            assertEquals(failure, result.exceptionOrNull())
            assertEquals(0, repository.restoreCalls)
        }

    @Test
    fun creatingBackupDoesNotModifyDatabase() =
        runTest {
            useCase(backup.createdAt)

            assertEquals(0, repository.restoreCalls)
            assertEquals(backup.data, repository.snapshot)
        }
}
