package com.sberg413.rickandmorty.di

import com.sberg413.rickandmorty.data.ApiResult
import com.sberg413.rickandmorty.data.remote.LocationRemoteDataSource
import com.squareup.moshi.JsonDataException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Retrofit

class AppModuleMoshiTest {
    private val module = AppModule()

    private fun retrofitReturning(json: String): Retrofit {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            Response.Builder()
                .request(chain.request())
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .body(json.toResponseBody("application/json".toMediaType()))
                .build()
        }.build()
        return module.provideRetrofit(client, module.providesMoshi())
    }

    @Test
    fun `location service decodes the model used by character details`() = runTest {
        val retrofit = retrofitReturning(
            """
            {
                "id": 3, "name": "Citadel of Ricks", "type": "Space station",
                "dimension": "unknown", "residents": ["character/2", "character/8"],
                "url": "location/3", "created": "2017-11-10T13:08:13.191Z"
            }
            """.trimIndent()
        )
        val source = LocationRemoteDataSource(module.provideLocationService(retrofit))
        val location = (source("3") as ApiResult.Success).data

        assertEquals("Citadel of Ricks", location.name)
        assertEquals("unknown", location.dimension)
        assertEquals(2, location.residentCount)
    }

    @Test
    fun `missing required location fields produce a parsing failure`() = runTest {
        val retrofit = retrofitReturning("""{"id":3}""")
        val source = LocationRemoteDataSource(module.provideLocationService(retrofit))
        val result = source("3")

        assertTrue(result is ApiResult.Exception && result.e is JsonDataException)
    }

    @Test
    fun `character page decodes without a generated adapter`() = runTest {
        val retrofit = retrofitReturning(
            """{"info":{"count":0,"pages":0,"next":null,"prev":null},"results":[]}"""
        )
        val service = module.provideCharacterService(retrofit)
        val page = service.getCharacterList(1, null, null)

        assertEquals(0, page.info.count)
        assertTrue(page.results.isEmpty())
    }
}
