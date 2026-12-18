package com.sberg413.rickandmorty.di

import okhttp3.logging.HttpLoggingInterceptor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppModuleTest {
    @Test
    fun nonDebugClientOmitsHttpLogging() {
        val client = AppModule().createOkHttpClient(debug = false)
        val interceptors = client.interceptors + client.networkInterceptors
        assertTrue(interceptors.none { it is HttpLoggingInterceptor })
    }

    @Test
    fun debugClientLogsBodies() {
        val client = AppModule().createOkHttpClient(debug = true)
        val logger = client.interceptors.filterIsInstance<HttpLoggingInterceptor>().single()
        assertEquals(HttpLoggingInterceptor.Level.BODY, logger.level)
    }
}
