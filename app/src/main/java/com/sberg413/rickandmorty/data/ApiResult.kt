package com.sberg413.rickandmorty.data

import kotlinx.coroutines.CancellationException
import retrofit2.Response

sealed class ApiResult<out T> {
    data class Success<out T>(val data: T): ApiResult<T>()
    data class Error(val code: Int, val message: String): ApiResult<Nothing>()
    data class Exception(val e: Throwable): ApiResult<Nothing>()
}

suspend fun <T : Any> handleApiResponse(
    execute: suspend () -> Response<T>
): ApiResult<T> = handleApiResponse({ it }, execute)

/** Maps a successful, non-null response body and wraps HTTP and mapping failures. */
suspend fun <T : Any, R : Any> handleApiResponse(
    mapper: (T) -> R,
    execute: suspend () -> Response<T>
): ApiResult<R> {
    return try {
        val response = execute()
        val body = response.body()
        if (response.isSuccessful && body != null) {
            val mappedData = mapper(body)
            ApiResult.Success(mappedData)
        } else {
            ApiResult.Error(response.code(), response.message())
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        ApiResult.Exception(e)
    }
}
