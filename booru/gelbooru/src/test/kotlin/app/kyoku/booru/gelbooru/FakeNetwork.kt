package app.kyoku.booru.gelbooru

import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.util.concurrent.CopyOnWriteArrayList

internal class FakeNetwork(private val respond: (HttpUrl) -> Pair<Int, String>) {
    val requests = CopyOnWriteArrayList<HttpUrl>()
    val client: OkHttpClient = OkHttpClient.Builder().addInterceptor { answer(it) }.build()

    fun requestsFor(section: String) = requests.filter { it.queryParameter("s") == section }

    private fun answer(chain: Interceptor.Chain): Response {
        val request = chain.request()
        requests += request.url
        val (code, body) = respond(request.url)
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("Fake")
            .body(body.toResponseBody("application/json".toMediaType()))
            .build()
    }
}
