package app.kyoku.http

import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.net.SocketTimeoutException
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RetryInterceptorTest {
    private val retry = RetryInterceptor(delaysMillis = listOf(0, 0))

    private fun response(code: Int, vararg headers: Pair<String, String>): Response =
        Response.Builder()
            .request(Request("https://booru.example/posts.json".toHttpUrl()))
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("")
            .apply { headers.forEach { (name, value) -> header(name, value) } }
            .build()

    @Test
    fun `gateway errors and timeouts retry until attempts run out`() {
        assertTrue(retry.shouldRetry(response(503), attempt = 0))
        assertTrue(retry.shouldRetry(SocketTimeoutException(), attempt = 1))
        assertFalse(retry.shouldRetry(response(504), attempt = 2))
    }

    @Test
    fun `success, client errors, bot checks and other failures do not retry`() {
        assertFalse(retry.shouldRetry(response(200), attempt = 0))
        assertFalse(retry.shouldRetry(response(404), attempt = 0))
        assertFalse(retry.shouldRetry(response(503, "cf-mitigated" to "challenge"), attempt = 0))
        assertFalse(retry.shouldRetry(IOException("Canceled"), attempt = 0))
    }
}
