package com.yoti.android.cryptocurrencychallenge.data.paging

import androidx.paging.PagingSource.LoadParams
import androidx.paging.PagingSource.LoadResult
import com.yoti.android.cryptocurrencychallenge.data.network.ErrorHandler
import com.yoti.android.cryptocurrencychallenge.data.network.FakeCoincapService
import com.yoti.android.cryptocurrencychallenge.data.network.feature.assets.AssetsApiResponse
import com.yoti.android.cryptocurrencychallenge.domain.feature.assets.model.Asset
import com.yoti.android.cryptocurrencychallenge.domain.util.AppError
import com.yoti.android.cryptocurrencychallenge.testutil.assetDto
import com.yoti.android.cryptocurrencychallenge.testutil.httpError
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.Response
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.assertFailsWith

class AssetsPagingSourceTest {

    private val service = FakeCoincapService()
    private val pagingSource = AssetsPagingSource(service, ErrorHandler())

    private suspend fun load(key: Int? = null, loadSize: Int = 20): LoadResult<Int, Asset> =
        pagingSource.load(LoadParams.Refresh(key, loadSize, placeholdersEnabled = false))

    private fun page(vararg ids: String?) = Response.success(
        AssetsApiResponse(ids.map { assetDto(it) }, 0L)
    )

    @Test
    fun `maps the rows, drops invalid ones and continues after the rows received`() = runBlocking {
        service.assetsHandler = { _, _ -> page("bitcoin", null, "ethereum") }

        val result = load(loadSize = 3) as LoadResult.Page

        assertEquals(listOf("bitcoin", "ethereum"), result.data.map { it.id })
        assertEquals(3, result.nextKey)
    }

    @Test
    fun `passes the limit and the offset to the service`() = runBlocking {
        load(key = 40, loadSize = 20)

        assertEquals(listOf(20 to 40), service.assetCalls)
    }

    @Test
    fun `the first page starts at offset 0`() = runBlocking {
        load(key = null)

        assertEquals(listOf(20 to 0), service.assetCalls)
    }

    @Test
    fun `a short page is the last one`() = runBlocking {
        service.assetsHandler = { _, _ -> page("bitcoin", "ethereum") }

        val result = load(loadSize = 3) as LoadResult.Page

        assertNull(result.nextKey)
    }

    @Test
    fun `null data gives an empty last page`() = runBlocking {
        service.assetsHandler = { _, _ -> Response.success(AssetsApiResponse(null, null)) }

        val result = load() as LoadResult.Page

        assertEquals(emptyList<Any>(), result.data)
        assertNull(result.nextKey)
    }

    @Test
    fun `rate limit gives a RateLimited error`() = runBlocking {
        service.assetsHandler = { _, _ -> httpError(429) }

        assertTrue((load() as LoadResult.Error).throwable is AppError.RateLimited)
    }

    @Test
    fun `response without a body gives an Unexpected error`() = runBlocking {
        service.assetsHandler = { _, _ -> Response.success<AssetsApiResponse>(null) }

        assertTrue((load() as LoadResult.Error).throwable is AppError.Unexpected)
    }

    @Test
    fun `IOException gives a Network error`() = runBlocking {
        service.assetsHandler = { _, _ -> throw IOException("offline") }

        assertTrue((load() as LoadResult.Error).throwable is AppError.Network)
    }

    @Test
    fun `cancellation is rethrown, not turned into an error`(): Unit = runBlocking {
        service.assetsHandler = { _, _ -> throw CancellationException("cancelled") }

        assertFailsWith<CancellationException> { load() }
    }
}
