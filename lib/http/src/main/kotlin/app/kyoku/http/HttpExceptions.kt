package app.kyoku.http

import java.io.IOException

class HttpStatusException(val code: Int) : IOException("Server returned HTTP $code")

class MalformedResponseException(cause: Throwable) : IOException("Server sent an unreadable response", cause)
