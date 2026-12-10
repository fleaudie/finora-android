package com.fleaudie.finora.data.backup

import com.fleaudie.finora.core.model.BackupFileLimits
import com.fleaudie.finora.core.model.BackupFormat
import com.fleaudie.finora.core.model.FinancialBackup
import com.fleaudie.finora.data.backup.dto.FinancialBackupDto
import com.fleaudie.finora.data.backup.mapper.toBackupDto
import com.fleaudie.finora.data.backup.mapper.toDomain
import com.fleaudie.finora.domain.repository.BackupCodec
import kotlinx.serialization.json.Json
import javax.inject.Inject

class JsonBackupCodec
    @Inject
    constructor() : BackupCodec {
        private val json =
            Json {
                prettyPrint = true
                encodeDefaults = true
                explicitNulls = true
                ignoreUnknownKeys = false
                isLenient = false
                coerceInputValues = false
                allowSpecialFloatingPointValues = false
            }

        override fun encode(backup: FinancialBackup): String {
            validateFormat(backup.format, backup.version)

            val content =
                json.encodeToString(
                    FinancialBackupDto.serializer(),
                    backup.toBackupDto(),
                )

            validateSize(content)

            return content
        }

        override fun decode(content: String): FinancialBackup {
            validateSize(content)

            val dto =
                json.decodeFromString(
                    FinancialBackupDto.serializer(),
                    content,
                )

            validateFormat(dto.format, dto.version)

            return dto.toDomain()
        }

        private fun validateFormat(
            format: String,
            version: Int,
        ) {
            require(format == BackupFormat.IDENTIFIER) {
                "Invalid backup format."
            }

            require(version == BackupFormat.CURRENT_VERSION) {
                "Unsupported backup version."
            }
        }

        private fun validateSize(content: String) {
            require(content.isNotBlank()) {
                "Backup content must not be empty."
            }

            require(content.length <= BackupFileLimits.MAX_FILE_SIZE_BYTES) {
                "Backup exceeds maximum file size."
            }

            require(
                content.toByteArray(Charsets.UTF_8).size <=
                    BackupFileLimits.MAX_FILE_SIZE_BYTES,
            ) {
                "Backup exceeds maximum file size."
            }
        }
    }
