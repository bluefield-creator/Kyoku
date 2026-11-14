package app.kyoku.booru.danbooru

import app.kyoku.booru.Credentials
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.util.concurrent.CopyOnWriteArrayList

internal data class Reply(val body: String = "[]", val code: Int = 200)

internal class FakeNetwork(private val respond: (Request) -> Reply = { Reply() }) : Interceptor {
    val requests = CopyOnWriteArrayList<Request>()
    val client: OkHttpClient = OkHttpClient.Builder().addInterceptor(this).build()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        requests += request
        val reply = respond(request)
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(reply.code)
            .message("fake")
            .body(reply.body.toResponseBody("application/json".toMediaType()))
            .build()
    }
}

internal fun danbooru(network: FakeNetwork, credentials: () -> Credentials? = { null }) =
    Danbooru(network.client, credentials)
