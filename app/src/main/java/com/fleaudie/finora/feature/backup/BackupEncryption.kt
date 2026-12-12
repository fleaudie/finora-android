package com.fleaudie.finora.feature.backup

import com.fleaudie.finora.core.model.BackupFileLimits
import java.security.GeneralSecurityException
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

internal object BackupEncryption {
    const val MIN_PASSWORD_LENGTH = 12
    const val MAX_PASSWORD_LENGTH = 256
    private const val ITERATIONS = 600_000
    private const val KEY_BITS = 256
    private const val TAG_BITS = 128
    private const val SALT_BYTES = 16
    private const val NONCE_BYTES = 12
    private const val HEADER_BYTES = SALT_BYTES + NONCE_BYTES
    private const val BASE64_GROUP_BYTES = 3
    private const val BASE64_GROUP_CHARS = 4
    private const val PREFIX = """{"finoraEncryptedV1":""" + '"'
    private const val SUFFIX = "\"}"
    private val random = SecureRandom()

    fun encrypt(
        content: String,
        password: String,
    ): String {
        require(password.length in MIN_PASSWORD_LENGTH..MAX_PASSWORD_LENGTH)
        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        val nonce = ByteArray(NONCE_BYTES).also(random::nextBytes)
        val plain = content.toByteArray(Charsets.UTF_8)
        try {
            val encodedLength =
                ((plain.size.toLong() + HEADER_BYTES + TAG_BITS / Byte.SIZE_BITS + 2) / BASE64_GROUP_BYTES) *
                    BASE64_GROUP_CHARS
            require(encodedLength + PREFIX.length + SUFFIX.length <= BackupFileLimits.MAX_FILE_SIZE_BYTES)
            val encrypted = cipher(Cipher.ENCRYPT_MODE, password, salt, nonce).doFinal(plain)
            val result = PREFIX + Base64.getEncoder().encodeToString(salt + nonce + encrypted) + SUFFIX
            require(result.length <= BackupFileLimits.MAX_FILE_SIZE_BYTES)
            return result
        } finally {
            plain.fill(0)
        }
    }

    fun decrypt(
        content: String,
        password: String,
    ): String {
        if (password.isEmpty()) {
            require(!content.startsWith(PREFIX)) { "Password required." }
            return content
        }
        require(password.length <= MAX_PASSWORD_LENGTH)
        require(content.length <= BackupFileLimits.MAX_FILE_SIZE_BYTES)
        require(content.startsWith(PREFIX) && content.endsWith(SUFFIX))
        val bytes = Base64.getDecoder().decode(content.removePrefix(PREFIX).removeSuffix(SUFFIX))
        require(bytes.size >= HEADER_BYTES + TAG_BITS / Byte.SIZE_BITS)
        val salt = bytes.copyOfRange(0, SALT_BYTES)
        val nonce = bytes.copyOfRange(SALT_BYTES, HEADER_BYTES)
        val plain =
            cipher(Cipher.DECRYPT_MODE, password, salt, nonce)
                .doFinal(bytes, HEADER_BYTES, bytes.size - HEADER_BYTES)
        return try {
            plain.toString(Charsets.UTF_8)
        } finally {
            plain.fill(0)
        }
    }

    private fun cipher(
        mode: Int,
        password: String,
        salt: ByteArray,
        nonce: ByteArray,
    ): Cipher {
        val chars = password.toCharArray()
        val spec = PBEKeySpec(chars, salt, ITERATIONS, KEY_BITS)
        chars.fill('\u0000')
        try {
            val key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            try {
                return Cipher.getInstance("AES/GCM/NoPadding").apply {
                    init(mode, SecretKeySpec(key, "AES"), GCMParameterSpec(TAG_BITS, nonce))
                    updateAAD(PREFIX.toByteArray(Charsets.UTF_8))
                }
            } finally {
                key.fill(0)
            }
        } catch (exception: GeneralSecurityException) {
            throw IllegalArgumentException("Backup cryptography unavailable.", exception)
        } finally {
            spec.clearPassword()
        }
    }
}
