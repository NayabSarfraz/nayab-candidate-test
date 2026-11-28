package com.yoti.android.cryptocurrencychallenge.data.network

import com.yoti.android.cryptocurrencychallenge.data.di.DataModule
import com.yoti.android.cryptocurrencychallenge.data.network.feature.assets.toAsset
import com.yoti.android.cryptocurrencychallenge.data.network.feature.markets.toMarket
import com.yoti.android.cryptocurrencychallenge.domain.util.AppError
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CoincapServiceContractTest {

    private lateinit var server: MockWebServer
    private lateinit var service: CoinCapService

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        // The production wiring: same client builder and Retrofit setup as the app, test url and key.
        service = DataModule.provideCoincapService(
            okHttpClient = DataModule.provideOkHttpClient(ApiKeyInterceptor("test-key")),
            baseUrl = server.url("/v3/").toString()
        )
    }

    @After
    fun tearDown() = server.shutdown()

    private fun json(body: String, code: Int = 200) =
        MockResponse().setResponseCode(code).setBody(body)

    @Test
    fun `assets request has the path, limit and offset`() = runBlocking {
        server.enqueue(json("""{"data":[],"timestamp":1}"""))

        service.getAssets(limit = 20, offset = 40)

        assertEquals("/v3/assets?limit=20&offset=40", server.takeRequest().path)
    }

    @Test
    fun `markets request has the path, base id and limit`() = runBlocking {
        server.enqueue(json("""{"data":[],"timestamp":1}"""))

        service.getMarkets(baseId = "bitcoin", limit = 100)

        assertEquals("/v3/markets?baseId=bitcoin&limit=100", server.takeRequest().path)
    }

    @Test
    fun `a real assets body is parsed and mapped`() = runBlocking {
        server.enqueue(
            json(
                """{"timestamp":1795464958167,"data":[
                    {"id":"bitcoin","rank":"1","symbol":"BTC","name":"Bitcoin","priceUsd":"61259.63",
                     "tokens":{},"status":"active","frozenAt":null}]}"""
            )
        )

        val body = service.getAssets(20, 0).body()!!

        assertEquals("Bitcoin", body.data!!.single().toAsset()?.name)
    }

    @Test
    fun `a real markets body is parsed and mapped`() = runBlocking {
        server.enqueue(
            json(
                """{"timestamp":1,"data":[{"exchangeId":"binance","rank":"1","baseSymbol":"BTC",
                    "baseId":"bitcoin","quoteSymbol":"USDT","quoteId":"tether","priceQuote":"60678.6",
                    "priceUsd":"60674.2","volumeUsd24Hr":"1697509359.17","percentExchangeVolume":"14.87",
                    "tradesCount24Hr":null,"updated":1795487567833}]}"""
            )
        )

        val market = service.getMarkets("bitcoin", 100).body()!!.data!!.single().toMarket()!!

        assertEquals("binance", market.exchangeId)
        assertEquals("60674.2", market.price)
    }

    @Test
    fun `a rate limit response reaches the error handler as RateLimited`() = runBlocking {
        server.enqueue(json("""{"error":"rate_limit","retry_after_ms":60000}""", code = 429))

        val response = service.getAssets(20, 0)

        assertTrue(ErrorHandler().handle(response) is AppError.RateLimited)
    }

    @Test
    fun `a server error reaches the error handler as Server`() = runBlocking {
        server.enqueue(json("oops", code = 500))

        val response = service.getAssets(20, 0)

        assertEquals(500, (ErrorHandler().handle(response) as AppError.Server).code)
    }

    @Test
    fun `every request carries the api key as a bearer token`() = runBlocking {
        server.enqueue(json("""{"data":[]}"""))
        server.enqueue(json("""{"data":[]}"""))

        service.getAssets(20, 0)
        service.getMarkets("bitcoin", 100)

        assertEquals("Bearer test-key", server.takeRequest().getHeader("Authorization"))
        assertEquals("Bearer test-key", server.takeRequest().getHeader("Authorization"))

    }
}
