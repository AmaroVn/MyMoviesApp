package com.andura.network.model

sealed class ResponseResult<out T> {
    data class Success<out T>(val data: T) : ResponseResult<T>()
    data class Fail(val exception: Exception) : ResponseResult<Nothing>()
}
