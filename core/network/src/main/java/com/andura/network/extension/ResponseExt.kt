package com.andura.network.extension

import com.andura.network.model.ResponseResult
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Response

fun <P, R> Response<P>.handleResponse(mapper: (P) -> R): ResponseResult<R> = if (isSuccessful) {
    body()?.let { response ->
        ResponseResult.Success(mapper(response))
    } ?: ResponseResult.Fail(Exception("Server returned a malformed response"))
} else {
    when(code()) {
        401 -> ResponseResult.Fail(Exception("Unauthorized"))
        403 -> ResponseResult.Fail(Exception("Forbidden"))
        404 -> ResponseResult.Fail(Exception("Not found"))
        else -> getErrorFromResponse()
    }
}

fun <T> Response<T>.getErrorFromResponse(): ResponseResult.Fail {
    return errorBody()?.let {
        try {
            ResponseResult.Fail(Exception(JSONObject(it.string()).getString("message")))
        } catch (e: JSONException) {
            ResponseResult.Fail(Exception("Parsing server error response failed"))
        }
    } ?: ResponseResult.Fail(Exception("Server returned invalid error response."))
}