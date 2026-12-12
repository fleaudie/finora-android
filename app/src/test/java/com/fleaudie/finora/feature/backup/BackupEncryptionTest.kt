package com.fleaudie.finora.feature.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupEncryptionTest {
    private val password = "a-long-test-password"
    private val content = """{"note":"Türkçe financial data"}"""

    @Test
    fun roundTrip() {
        val encrypted = BackupEncryption.encrypt(content, password)
        assertEquals(content, BackupEncryption.decrypt(encrypted, password))
        assertTrue(!encrypted.contains("financial data"))
    }

    @Test
    fun randomSaltAndNonce() {
        assertNotEquals(BackupEncryption.encrypt(content, password), BackupEncryption.encrypt(content, password))
    }

    @Test
    fun wrongPasswordRejected() {
        val encrypted = BackupEncryption.encrypt(content, password)
        assertTrue(runCatching { BackupEncryption.decrypt(encrypted, "wrong-password") }.isFailure)
    }

    @Test
    fun tamperingRejected() {
        val encrypted = BackupEncryption.encrypt(content, password)
        val index = encrypted.length - 10
        val replacement = if (encrypted[index] == 'A') 'B' else 'A'
        val damaged = encrypted.replaceRange(index, index + 1, replacement.toString())
        assertTrue(runCatching { BackupEncryption.decrypt(damaged, password) }.isFailure)
    }

    @Test
    fun legacyRequiresExplicitEmptyPassword() {
        assertEquals(content, BackupEncryption.decrypt(content, ""))
        assertTrue(runCatching { BackupEncryption.decrypt(content, password) }.isFailure)
    }

    @Test
    fun encryptedBackupRequiresPassword() {
        val encrypted = BackupEncryption.encrypt(content, password)
        assertTrue(runCatching { BackupEncryption.decrypt(encrypted, "") }.isFailure)
    }

    @Test
    fun shortPasswordRejected() {
        assertTrue(runCatching { BackupEncryption.encrypt(content, "short") }.isFailure)
    }
}
