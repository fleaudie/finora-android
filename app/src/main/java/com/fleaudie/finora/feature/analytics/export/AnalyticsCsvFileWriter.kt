package com.fleaudie.finora.feature.analytics.export

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject

class AnalyticsCsvFileWriter
    @Inject
    constructor(
        @param:ApplicationContext
        private val context: Context,
    ) {
        suspend fun write(
            uri: Uri,
            content: String,
        ) = withContext(Dispatchers.IO) {
            val outputStream =
                context.contentResolver.openOutputStream(
                    uri,
                    "wt",
                ) ?: throw IOException(
                    "Unable to open CSV output stream.",
                )

            outputStream
                .bufferedWriter(Charsets.UTF_8)
                .use { writer ->
                    writer.write(UTF8_BOM)
                    writer.write(content)
                }
        }

        private companion object {
            const val UTF8_BOM = "\uFEFF"
        }
    }
