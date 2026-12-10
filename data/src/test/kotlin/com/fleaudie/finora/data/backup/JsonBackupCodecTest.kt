package com.fleaudie.finora.data.backup

import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.data.testing.BackupCodecFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JsonBackupCodecTest {
    private val codec = JsonBackupCodec()
    private val backup = BackupCodecFixtures.populatedBackup()

    @Test
    fun populatedBackupSurvivesRoundTrip() {
        assertEquals(
            backup,
            codec.decode(codec.encode(backup)),
        )
    }

    @Test
    fun emptyBackupSurvivesRoundTrip() {
        val empty = BackupCodecFixtures.emptyBackup()

        assertEquals(
            empty,
            codec.decode(codec.encode(empty)),
        )
    }

    @Test
    fun metadataIsPreserved() {
        val result = codec.decode(codec.encode(backup))

        assertEquals(backup.format, result.format)
        assertEquals(backup.version, result.version)
        assertEquals(backup.createdAt, result.createdAt)
    }

    @Test
    fun accountsArePreserved() {
        val result = codec.decode(codec.encode(backup))

        assertEquals(backup.data.accounts, result.data.accounts)
    }

    @Test
    fun categoriesArePreserved() {
        val result = codec.decode(codec.encode(backup))

        assertEquals(backup.data.categories, result.data.categories)
    }

    @Test
    fun transactionsArePreserved() {
        val result = codec.decode(codec.encode(backup))

        assertEquals(backup.data.transactions, result.data.transactions)
    }

    @Test
    fun budgetsArePreserved() {
        val result = codec.decode(codec.encode(backup))

        assertEquals(backup.data.budgets, result.data.budgets)
    }

    @Test
    fun unicodeCharactersArePreserved() {
        val modified =
            backup.copy(
                data =
                    backup.data.copy(
                        accounts =
                            backup.data.accounts.map {
                                it.copy(name = "Türkçe 日本語 💰")
                            },
                    ),
            )

        assertEquals(
            modified,
            codec.decode(codec.encode(modified)),
        )
    }

    @Test
    fun escapedCharactersArePreserved() {
        val modified =
            backup.copy(
                data =
                    backup.data.copy(
                        transactions =
                            backup.data.transactions.map {
                                it.copy(
                                    note =
                                        """
                                        Line 1
                                        "Quoted"\Text
                                        """.trimIndent(),
                                )
                            },
                    ),
            )

        assertEquals(
            modified,
            codec.decode(codec.encode(modified)),
        )
    }

    @Test
    fun maximumLongAmountIsPreserved() {
        val modified =
            backup.copy(
                data =
                    backup.data.copy(
                        accounts =
                            backup.data.accounts.map {
                                it.copy(
                                    openingBalance =
                                        Money(Long.MAX_VALUE, "TRY"),
                                )
                            },
                    ),
            )

        assertEquals(
            modified,
            codec.decode(codec.encode(modified)),
        )
    }

    @Test
    fun minimumLongAmountIsPreserved() {
        val modified =
            backup.copy(
                data =
                    backup.data.copy(
                        accounts =
                            backup.data.accounts.map {
                                it.copy(
                                    openingBalance =
                                        Money(Long.MIN_VALUE, "TRY"),
                                )
                            },
                    ),
            )

        assertEquals(
            modified,
            codec.decode(codec.encode(modified)),
        )
    }

    @Test
    fun nullableFieldsAreExplicitlyEncoded() {
        val content = codec.encode(backup)

        assertTrue(content.contains("\"categoryId\": null"))
        assertTrue(content.contains("\"destinationAccountId\": null"))
    }

    @Test
    fun encodingIsDeterministic() {
        assertEquals(
            codec.encode(backup),
            codec.encode(backup),
        )
    }
}
