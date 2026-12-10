package com.fleaudie.finora.feature.analytics.export

import android.content.Context
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class AnalyticsCsvFileWriterTest {
    private lateinit var context: Context

    private lateinit var fileWriter: AnalyticsCsvFileWriter

    private lateinit var testFile: File

    @Before
    fun setUp() {
        context =
            InstrumentationRegistry
                .getInstrumentation()
                .targetContext

        fileWriter = AnalyticsCsvFileWriter(context)

        testFile =
            File.createTempFile(
                "finora-export-",
                ".csv",
                context.cacheDir,
            )
    }

    @After
    fun tearDown() {
        if (::testFile.isInitialized) {
            testFile.delete()
        }
    }

    @Test
    fun writesCsvContentSuccessfully() =
        runBlocking {
            val content =
                "Section,Item,Amount\r\nSummary,Income,100.00\r\n"

            fileWriter.write(
                uri = Uri.fromFile(testFile),
                content = content,
            )

            assertEquals(
                UTF8_BOM + content,
                testFile.readText(Charsets.UTF_8),
            )
        }

    @Test
    fun preservesTurkishCharacters() =
        runBlocking {
            val content =
                "Category\r\nYiyecek ve İçecek\r\n"

            fileWriter.write(
                uri = Uri.fromFile(testFile),
                content = content,
            )

            assertEquals(
                UTF8_BOM + content,
                testFile.readText(Charsets.UTF_8),
            )
        }

    @Test
    fun writesUtf8ByteOrderMark() =
        runBlocking {
            fileWriter.write(
                uri = Uri.fromFile(testFile),
                content = "Finora",
            )

            val expectedBytes =
                (UTF8_BOM + "Finora")
                    .toByteArray(Charsets.UTF_8)

            assertTrue(
                expectedBytes.contentEquals(
                    testFile.readBytes(),
                ),
            )
        }

    @Test
    fun replacesExistingFileContent() =
        runBlocking {
            testFile.writeText(
                "Previous report with longer content",
            )

            val content = "New report"

            fileWriter.write(
                uri = Uri.fromFile(testFile),
                content = content,
            )

            assertEquals(
                UTF8_BOM + content,
                testFile.readText(Charsets.UTF_8),
            )
        }

    @Test
    fun preservesCsvLineEndings() =
        runBlocking {
            val content =
                "Section,Amount\r\nIncome,100.00\r\n"

            fileWriter.write(
                uri = Uri.fromFile(testFile),
                content = content,
            )

            assertEquals(
                UTF8_BOM + content,
                testFile.readText(Charsets.UTF_8),
            )
        }

    @Test(expected = IOException::class)
    fun throwsIOExceptionForInvalidFileDestination() {
        runBlocking {
            fileWriter.write(
                uri = Uri.fromFile(context.cacheDir),
                content = "Finora report",
            )
        }
    }

    private companion object {
        const val UTF8_BOM = "\uFEFF"
    }
}
