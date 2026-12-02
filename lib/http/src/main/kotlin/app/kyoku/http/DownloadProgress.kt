package app.kyoku.http

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.MediaType
import okhttp3.Response
import okhttp3.ResponseBody
import okio.Buffer
import okio.BufferedSource
import okio.ForwardingSource
import okio.buffer
import java.util.concurrent.ConcurrentHashMap

class DownloadProgress : Interceptor {
    private val listeners = ConcurrentHashMap<String, (Int) -> Unit>()

    fun listen(url: String, onPercent: (Int) -> Unit): AutoCloseable {
        val key = url.toHttpUrlOrNull()?.toString() ?: url
        listeners[key] = onPercent
        return AutoCloseable { listeners.remove(key, onPercent) }
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)
        if (!response.isSuccessful || response.body.contentLength() <= 0) return response
        val key = request.url.toString()
        return response.newBuilder()
            .body(response.body.reportingPercent { percent -> listeners[key]?.invoke(percent) })
            .build()
    }
}

internal fun ResponseBody.reportingPercent(onPercent: (Int) -> Unit): ResponseBody = PercentBody(this, onPercent)

private class PercentBody(private val body: ResponseBody, private val onPercent: (Int) -> Unit) : ResponseBody() {
    private val length = body.contentLength()
    private val counted: BufferedSource by lazy(LazyThreadSafetyMode.NONE) { CountingSource().buffer() }

    override fun contentType(): MediaType? = body.contentType()

    override fun contentLength(): Long = length

    override fun source(): BufferedSource = counted

    private inner class CountingSource : ForwardingSource(body.source()) {
        private var received = 0L
        private var reported = -1

        override fun read(sink: Buffer, byteCount: Long): Long {
            val count = super.read(sink, byteCount)
            if (count > 0) received += count
            val percent = if (count == -1L) 100 else (received * 100 / length).toInt().coerceAtMost(100)
            if (percent != reported) {
                reported = percent
                onPercent(percent)
            }
            return count
        }
    }
}
