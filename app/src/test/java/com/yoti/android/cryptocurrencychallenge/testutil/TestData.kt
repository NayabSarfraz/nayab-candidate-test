package com.yoti.android.cryptocurrencychallenge.testutil

import okhttp3.ResponseBody
import retrofit2.Response

/** A failed HTTP response (code must be 400 or more). */
fun <T> httpError(code: Int): Response<T> = Response.error(code, ResponseBody.create(null, ""))
