package app.kyoku.http

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import java.io.InterruptedIOException

private val RetryCodes = setOf(502, 503, 504)

class RetryInterceptor(private val delaysMillis: List<Long> = listOf(400, 1_200)) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.method != "GET") return chain.proceed(request)
        var attempt = 0
        while (true) {
            val response = try {
                chain.proceed(request)
            } catch (error: IOException) {
                if (chain.call().isCanceled() || !shouldRetry(error, attempt)) throw error
                null
            }
            if (response != null && !shouldRetry(response, attempt)) return response
            response?.close()
            Thread.sleep(delaysMillis[attempt])
            attempt++
        }
    }

    internal fun shouldRetry(response: Response, attempt: Int): Boolean =
        attempt < delaysMillis.size && response.code in RetryCodes && response.header("cf-mitigated") == null

    internal fun shouldRetry(error: IOException, attempt: Int): Boolean =
        attempt < delaysMillis.size && error is InterruptedIOException && !Thread.currentThread().isInterrupted
}
