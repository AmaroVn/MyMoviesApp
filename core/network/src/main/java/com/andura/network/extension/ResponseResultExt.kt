package com.andura.network.extension

import com.andura.network.model.ResponseResult

inline fun <T> ResponseResult<T>.onSuccess(action: (T) -> Unit): ResponseResult<T> {
    if (this is ResponseResult.Success) {
        action(data)
    }
    return this
}

inline fun <T> ResponseResult<T>.onError(action: (Exception) -> Unit): ResponseResult<T> {
    if (this is ResponseResult.Fail) {
        action(exception)
    }
    return this
}
