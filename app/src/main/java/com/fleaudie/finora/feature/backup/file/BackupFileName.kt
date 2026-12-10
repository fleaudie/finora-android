package com.fleaudie.finora.feature.backup.file

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object BackupFileName {
    const val MIME_TYPE = "application/json"

    private val formatter =
        DateTimeFormatter.ofPattern(
            "yyyy-MM-dd_HH-mm-ss",
            Locale.ROOT,
        )

    fun create(
        timestamp: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): String {
        val dateTime =
            Instant
                .ofEpochMilli(timestamp)
                .atZone(zoneId)

        return "finora-backup-${formatter.format(dateTime)}.json"
    }
}
