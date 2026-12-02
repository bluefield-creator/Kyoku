package app.kyoku.http

import okhttp3.ResponseBody.Companion.toResponseBody
import kotlin.test.Test
import kotlin.test.assertEquals

class DownloadProgressTest {
    @Test
    fun `reports rising percentages up to 100`() {
        val reports = mutableListOf<Int>()
        val body = ByteArray(64 * 1024).toResponseBody().reportingPercent(reports::add)

        body.source().readByteArray()

        assertEquals(100, reports.last())
        assertEquals(reports.sorted(), reports)
        assertEquals(reports.distinct(), reports)
    }

    @Test
    fun `keeps the original length`() {
        val body = ByteArray(1_000).toResponseBody().reportingPercent {}

        assertEquals(1_000, body.contentLength())
    }
}
