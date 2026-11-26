package com.yoti.android.cryptocurrencychallenge.data.network

import com.yoti.android.cryptocurrencychallenge.domain.util.AppError
import retrofit2.Response
import java.io.IOException
import javax.inject.Inject

/** Translates failures raised while calling the API into an [AppError]. */
class ErrorHandler @Inject constructor() {

    /** For exceptions: no connectivity, malformed payload, NullPointerException... */
    fun handle(throwable: Throwable): AppError = when (throwable) {
        is AppError -> throwable
        is IOException -> AppError.Network(throwable)
        else -> AppError.Unexpected(throwable)
    }

    /** For a [response] that can't be used: a failed status code, or a success without a body. */
    fun handle(response: Response<*>): AppError {
        val code = response.code()
        return when {
            response.isSuccessful -> AppError.Unexpected(IllegalStateException("Empty response body"))
            code == HTTP_TOO_MANY_REQUESTS -> AppError.RateLimited()
            code in CLIENT_ERROR_CODES -> AppError.Client(code)
            code in SERVER_ERROR_CODES -> AppError.Server(code)
            else -> AppError.Unexpected(IllegalStateException("Unhandled HTTP status: $code"))
        }
    }

    private companion object {
        const val HTTP_TOO_MANY_REQUESTS = 429
        val CLIENT_ERROR_CODES = 400..499
        val SERVER_ERROR_CODES = 500..599
    }
}
