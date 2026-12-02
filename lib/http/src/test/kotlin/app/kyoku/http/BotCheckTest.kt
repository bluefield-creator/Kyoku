package app.kyoku.http

import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BotCheckTest {
    private fun response(code: Int, vararg headers: Pair<String, String>): Response =
        Response.Builder()
            .request(Request("https://booru.example/posts.json".toHttpUrl()))
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("")
            .apply { headers.forEach { (name, value) -> header(name, value) } }
            .build()

    @Test
    fun `a cloudflare challenge header is a bot check`() {
        assertTrue(response(403, "cf-mitigated" to "challenge", "Content-Type" to "text/html").isBotCheck(""))
    }

    @Test
    fun `an anubis challenge page is a bot check`() {
        val page = """<script src="/.within.website/x/cmd/anubis/static/js/main.mjs"></script>"""
        assertTrue(response(200, "Content-Type" to "text/html; charset=utf-8").isBotCheck(page))
    }

    @Test
    fun `a web page instead of json is a bot check`() {
        val page = """<p id="challenge-prompt">Wait for signal before clicking the checkbox...</p>"""
        assertTrue(response(200, "Content-Type" to "text/html; charset=utf-8").isBotCheck(page))
        assertTrue(response(403, "Content-Type" to "text/html").isBotCheck("<h1>Forbidden</h1>"))
    }

    @Test
    fun `json, server errors and rate limits are not bot checks`() {
        assertFalse(response(200, "Content-Type" to "application/json").isBotCheck("[]"))
        assertFalse(response(500, "Content-Type" to "text/html").isBotCheck("<h1>Internal error</h1>"))
        assertFalse(response(429, "Content-Type" to "text/html").isBotCheck("<h1>Too Many Requests</h1>"))
    }
}
