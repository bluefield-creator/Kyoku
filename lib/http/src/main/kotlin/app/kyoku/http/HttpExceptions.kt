package app.kyoku.http

import java.io.IOException

class HttpStatusException(val code: Int, val body: String) : IOException("Server returned HTTP $code")

class MalformedResponseException(cause: Throwable) : IOException("Server sent an unreadable response", cause)
