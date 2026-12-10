package com.fleaudie.finora.feature.backup.file

import android.content.Context
import android.net.Uri
import com.fleaudie.finora.core.model.BackupFileLimits
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import javax.inject.Inject
import kotlin.coroutines.coroutineContext

class SafBackupFileHandler
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : BackupFileHandler {
        override suspend fun read(uri: String): String =
            withContext(Dispatchers.IO) {
                val input =
                    context.contentResolver.openInputStream(Uri.parse(uri))
                        ?: throw BackupFileException.CannotOpenFile()

                val bytes =
                    input.use {
                        readBounded(it)
                    }

                if (bytes.isEmpty()) {
                    throw BackupFileException.EmptyFile()
                }

                Charsets.UTF_8
                    .newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString()
            }

        override suspend fun write(
            uri: String,
            content: String,
        ) {
            withContext(Dispatchers.IO) {
                val bytes = prepareContent(content)

                val output =
                    context.contentResolver.openOutputStream(
                        Uri.parse(uri),
                        "wt",
                    ) ?: throw BackupFileException.CannotOpenFile()

                output.use {
                    it.write(bytes)
                    it.flush()
                }
            }
        }

        private fun prepareContent(content: String): ByteArray {
            if (content.isBlank()) {
                throw BackupFileException.EmptyFile()
            }

            validateSize(content.length)

            val bytes = content.toByteArray(Charsets.UTF_8)

            validateSize(bytes.size)

            return bytes
        }

        private fun validateSize(size: Int) {
            if (size > BackupFileLimits.MAX_FILE_SIZE_BYTES) {
                throw BackupFileException.FileTooLarge()
            }
        }

        private suspend fun readBounded(input: InputStream): ByteArray {
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            val output = ByteArrayOutputStream()
            var totalBytes = 0

            while (true) {
                coroutineContext.ensureActive()

                val bytesRead = input.read(buffer)

                if (bytesRead == -1) {
                    break
                }

                totalBytes += bytesRead

                validateSize(totalBytes)

                output.write(buffer, 0, bytesRead)
            }

            return output.toByteArray()
        }
    }
