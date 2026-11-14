package app.kyoku.http

import kotlinx.coroutines.runBlocking
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import okhttp3.FormBody
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class FetchJsonTest {
    private val url = "https://example.test/numbers.json".toHttpUrl()
    private val seen = mutableListOf<Request>()

    private fun clientReplying(code: Int, body: String) = OkHttpClient.Builder()
        .addInterceptor { chain ->
            seen += chain.request()
            Response.Builder()
                .request(chain.request())
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message("test")
                .body(body.toResponseBody())
                .build()
        }
        .build()

    @Test
    fun `decodes the body of a url`() {
        val numbers = runBlocking {
            clientReplying(200, "[1,2]").fetchJson(url, Json, ListSerializer(Int.serializer()))
        }

        assertEquals(listOf(1, 2), numbers)
        assertEquals(url, seen.single().url)
    }

    @Test
    fun `sends the request as built`() {
        val request = Request.Builder()
            .url(url)
            .header("X-Test", "yes")
            .post(FormBody.Builder().add("key", "value").build())
            .build()

        runBlocking { clientReplying(200, "3").fetchJson(request, Json, Int.serializer()) }

        assertEquals("POST", seen.single().method)
        assertEquals("yes", seen.single().header("X-Test"))
    }

    @Test
    fun `keeps status and body of a failure`() {
        val error = assertFailsWith<HttpStatusException> {
            runBlocking { clientReplying(422, "nope").send(Request(url)) }
        }

        assertEquals(422, error.code)
        assertEquals("nope", error.body)
    }

    @Test
    fun `reports a body that cannot be decoded`() {
        assertFailsWith<MalformedResponseException> {
            runBlocking { clientReplying(200, "{").fetchJson(url, Json, Int.serializer()) }
        }
    }
}
