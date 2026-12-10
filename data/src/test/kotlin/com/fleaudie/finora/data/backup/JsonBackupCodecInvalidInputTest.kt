package com.fleaudie.finora.data.backup

import com.fleaudie.finora.core.model.BackupFileLimits
import com.fleaudie.finora.data.testing.BackupCodecFixtures
import org.junit.Test
import java.time.format.DateTimeParseException

class JsonBackupCodecInvalidInputTest {
    private val codec = JsonBackupCodec()
    private val backup = BackupCodecFixtures.populatedBackup()

    private val validContent = codec.encode(backup)

    @Test(expected = IllegalArgumentException::class)
    fun emptyContentIsRejected() {
        codec.decode("")
    }

    @Test(expected = IllegalArgumentException::class)
    fun blankContentIsRejected() {
        codec.decode("   ")
    }

    @Test(expected = IllegalArgumentException::class)
    fun malformedJsonIsRejected() {
        codec.decode("{invalid")
    }

    @Test(expected = IllegalArgumentException::class)
    fun truncatedJsonIsRejected() {
        codec.decode(validContent.dropLast(1))
    }

    @Test(expected = IllegalArgumentException::class)
    fun emptyObjectIsRejected() {
        codec.decode("{}")
    }

    @Test(expected = IllegalArgumentException::class)
    fun jsonArrayIsRejected() {
        codec.decode("[]")
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidFormatIsRejected() {
        codec.decode(
            validContent.replace(
                "\"finora-backup\"",
                "\"unknown-backup\"",
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun unsupportedVersionIsRejected() {
        codec.decode(
            validContent.replace(
                "\"version\": 1",
                "\"version\": 999",
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun missingVersionIsRejected() {
        codec.decode(
            validContent.replace(
                "\"version\": 1,",
                "",
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun unknownFieldIsRejected() {
        codec.decode(
            validContent.replaceFirst(
                "{",
                "{\"unexpected\": true,",
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidAccountTypeIsRejected() {
        codec.decode(
            validContent.replace(
                "\"CASH\"",
                "\"UNKNOWN_ACCOUNT_TYPE\"",
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidTransactionTypeIsRejected() {
        codec.decode(
            validContent.replace(
                "\"TRANSFER\"",
                "\"UNKNOWN_TRANSACTION_TYPE\"",
            ),
        )
    }

    @Test(expected = DateTimeParseException::class)
    fun invalidBudgetMonthIsRejected() {
        codec.decode(
            validContent.replace(
                "\"2026-12\"",
                "\"2026-99\"",
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun nullTransactionNoteIsRejected() {
        codec.decode(
            validContent.replace(
                """"note": "Lunch"""",
                """"note": null""",
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun missingArchiveFlagIsRejected() {
        codec.decode(
            validContent.replaceFirst(
                Regex(""",\s*"isArchived"\s*:\s*false"""),
                "",
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun oversizedContentIsRejected() {
        codec.decode(
            "a".repeat(
                BackupFileLimits.MAX_FILE_SIZE_BYTES + 1,
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidFormatCannotBeEncoded() {
        codec.encode(
            backup.copy(format = "invalid"),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun unsupportedVersionCannotBeEncoded() {
        codec.encode(
            backup.copy(version = 999),
        )
    }
}
