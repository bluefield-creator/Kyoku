package app.kyoku.http

import okhttp3.HttpUrl
import java.io.IOException

class HttpStatusException(val code: Int, val body: String) : IOException("Server returned HTTP $code")

class BotCheckException(val url: HttpUrl) : IOException("${url.host} wants to confirm you are a person first.")

class MalformedResponseException(cause: Throwable) : IOException("Server sent an unreadable response", cause)
