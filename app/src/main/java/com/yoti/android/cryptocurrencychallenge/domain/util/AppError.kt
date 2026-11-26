package com.yoti.android.cryptocurrencychallenge.domain.util

/**
 * Failures the app can react to, independent of the networking/parsing libraries.
 * Produced by the data layer's error handler; consumed by the presentation layer.
 */
sealed class AppError(message: String?, cause: Throwable?) : Exception(message, cause) {

    /** The request never completed: no connectivity, timeout, interrupted connection... */
    class Network(cause: Throwable? = null) : AppError("Network error", cause)

    /** HTTP 429: the API is throttling us. A client error, kept apart because the user can wait and retry. */
    class RateLimited(cause: Throwable? = null) : AppError("Too many requests", cause)

    /** Other HTTP 4xx: the request was rejected (bad request, invalid API key, not found...). */
    class Client(val code: Int, cause: Throwable? = null) : AppError("Client error: HTTP $code", cause)

    /** HTTP 5xx: the server failed to handle a valid request. */
    class Server(val code: Int, cause: Throwable? = null) : AppError("Server error: HTTP $code", cause)

    /** Anything else: malformed payload, NullPointerException, programming errors... */
    class Unexpected(cause: Throwable? = null) : AppError("Unexpected error", cause)
}
