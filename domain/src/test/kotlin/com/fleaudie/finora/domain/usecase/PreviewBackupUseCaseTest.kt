package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.BackupSummary
import com.fleaudie.finora.domain.testing.BackupTestFixtures
import com.fleaudie.finora.domain.testing.FakeBackupCodec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PreviewBackupUseCaseTest {
    private val backup = BackupTestFixtures.validBackup()
    private val codec = FakeBackupCodec(backup)

    private val useCase =
        PreviewBackupUseCase(
            codec = codec,
            validateBackup = ValidateBackupUseCase(),
        )

    @Test
    fun returnsDecodedBackup() {
        val result = useCase("backup-content")

        assertEquals(backup, result.backup)
    }

    @Test
    fun decodesProvidedContent() {
        useCase("backup-content")

        assertEquals(
            "backup-content",
            codec.lastDecodedContent,
        )
    }

    @Test
    fun decodesContentExactlyOnce() {
        useCase("backup-content")

        assertEquals(1, codec.decodeCalls)
    }

    @Test
    fun returnsCorrectSummary() {
        val result = useCase("backup-content")

        assertEquals(
            BackupSummary.from(backup),
            result.summary,
        )
    }

    @Test
    fun emptyBackupCanBePreviewed() {
        val empty = BackupTestFixtures.emptyBackup()
        codec.decodedBackup = empty

        val result = useCase("backup-content")

        assertEquals(empty, result.backup)
        assertEquals(0, result.summary.accountCount)
        assertEquals(0, result.summary.categoryCount)
        assertEquals(0, result.summary.transactionCount)
        assertEquals(0, result.summary.budgetCount)
    }

    @Test
    fun invalidFormatIsRejected() {
        codec.decodedBackup =
            backup.copy(format = "invalid")

        assertThrows(IllegalArgumentException::class.java) {
            useCase("backup-content")
        }
    }

    @Test
    fun unsupportedVersionIsRejected() {
        codec.decodedBackup =
            backup.copy(version = Int.MAX_VALUE)

        assertThrows(IllegalArgumentException::class.java) {
            useCase("backup-content")
        }
    }

    @Test
    fun invalidRelationshipsAreRejected() {
        codec.decodedBackup =
            backup.copy(
                data =
                    backup.data.copy(
                        accounts = emptyList(),
                    ),
            )

        assertThrows(IllegalArgumentException::class.java) {
            useCase("backup-content")
        }
    }

    @Test
    fun decodingFailureIsPropagated() {
        val failure = IllegalArgumentException("Invalid JSON")
        codec.decodeFailure = failure

        val result =
            assertThrows(IllegalArgumentException::class.java) {
                useCase("invalid-content")
            }

        assertEquals(failure, result)
    }
}
