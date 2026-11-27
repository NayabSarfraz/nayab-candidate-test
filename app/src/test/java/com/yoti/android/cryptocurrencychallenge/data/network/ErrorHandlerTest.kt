package com.yoti.android.cryptocurrencychallenge.data.network

import com.yoti.android.cryptocurrencychallenge.domain.util.AppError
import com.yoti.android.cryptocurrencychallenge.testutil.httpError
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class ErrorHandlerTest {

    private val handler = ErrorHandler()

    //EXCEPTIONS

    @Test
    fun `IOException becomes Network and keeps the cause`() {
        val cause = IOException("no route")

        val error = handler.handle(cause)

        assertTrue(error is AppError.Network)
        assertSame(cause, error.cause)
    }

    @Test
    fun `timeouts and unknown host are network errors too`() {
        assertTrue(handler.handle(SocketTimeoutException()) is AppError.Network)
        assertTrue(handler.handle(UnknownHostException()) is AppError.Network)
    }

    @Test
    fun `NullPointerException becomes Unexpected`() {
        val error = handler.handle(NullPointerException())

        assertTrue(error is AppError.Unexpected)
    }

    @Test
    fun `any other exception becomes Unexpected and keeps the cause`() {
        val cause = IllegalStateException("boom")

        val error = handler.handle(cause)

        assertTrue(error is AppError.Unexpected)
        assertSame(cause, error.cause)
    }

    // RESPONSES

    @Test
    fun `429 becomes RateLimited`() {
        assertTrue(handler.handle(httpError<Any>(429)) is AppError.RateLimited)
    }

    @Test
    fun `other 4xx become Client with the code`() {
        listOf(400, 401, 403, 404, 422).forEach { code ->
            val error = handler.handle(httpError<Any>(code))

            assertTrue("code $code", error is AppError.Client)
            assertEquals(code, (error as AppError.Client).code)
        }
    }

    @Test
    fun `5xx become Server with the code`() {
        listOf(500, 502, 503, 599).forEach { code ->
            val error = handler.handle(httpError<Any>(code))

            assertTrue("code $code", error is AppError.Server)
            assertEquals(code, (error as AppError.Server).code)
        }
    }

    @Test
    fun `a status outside 4xx and 5xx becomes Unexpected`() {
        listOf(302, 600).forEach { code ->
            assertTrue("code $code", handler.handle(rawErrorResponse(code)) is AppError.Unexpected)
        }
    }

    @Test
    fun `a successful response without a body becomes Unexpected`() {
        val error = handler.handle(Response.success<Any>(null))

        assertTrue(error is AppError.Unexpected)
    }

    // Retrofit's Response.error() only accepts 4xx/5xx, so build the raw response.
    private fun rawErrorResponse(code: Int): Response<Any> {
        val raw = okhttp3.Response.Builder()
            .code(code)
            .message("test")
            .protocol(Protocol.HTTP_1_1)
            .request(Request.Builder().url("http://localhost/").build())
            .build()
        return Response.error(ResponseBody.create(null, ""), raw)
    }
}
