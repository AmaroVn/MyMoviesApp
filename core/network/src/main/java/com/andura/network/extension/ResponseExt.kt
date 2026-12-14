package com.andura.network.extension

import com.andura.network.model.ResponseResult
import kotlinx.coroutines.CancellationException
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Response
import java.net.HttpURLConnection.HTTP_FORBIDDEN
import java.net.HttpURLConnection.HTTP_NOT_FOUND
import java.net.HttpURLConnection.HTTP_UNAUTHORIZED

fun <P, R> Response<P>.handleResponse(mapper: (P) -> R): ResponseResult<R> = if (isSuccessful) {
    body()?.let { response ->
        ResponseResult.Success(mapper(response))
    } ?: ResponseResult.Fail(Exception("Server returned a malformed response"))
} else {
    when(code()) {
        HTTP_UNAUTHORIZED -> ResponseResult.Fail(Exception("Unauthorized"))
        HTTP_FORBIDDEN -> ResponseResult.Fail(Exception("Forbidden"))
        HTTP_NOT_FOUND -> ResponseResult.Fail(Exception("Not found"))
        else -> getErrorFromResponse()
    }
}

fun <T> Response<T>.getErrorFromResponse(): ResponseResult.Fail {
    return errorBody()?.let {
        try {
            ResponseResult.Fail(Exception(JSONObject(it.string()).getString("message")))
        } catch (e: JSONException) {
            ResponseResult.Fail(Exception("Parsing server error response failed", e))
        }
    } ?: ResponseResult.Fail(Exception("Server returned invalid error response."))
}

/**
 * Runs a Retrofit [call] and maps it with [handleResponse]. Any failure (no connection, timeout,
 * a malformed body such as a captive-portal page) becomes [ResponseResult.Fail] instead of an
 * exception, so callers only ever deal with [ResponseResult]. Coroutine cancellation is rethrown.
 */
@Suppress("TooGenericExceptionCaught") // Any failure must reach the caller as Fail, not crash.
suspend fun <P, R> safeApiCall(
    call: suspend () -> Response<P>,
    mapper: (P) -> R
): ResponseResult<R> = try {
    call().handleResponse(mapper)
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    ResponseResult.Fail(e)
}
