package com.andura.network.extension

import com.andura.network.model.ResponseResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class SafeApiCallTest {

    @Test
    fun safeApiCall_success_mapsBody() = runTest {
        val result = safeApiCall({ Response.success(2) }) { it * 10 }

        assertEquals(ResponseResult.Success(20), result)
    }

    @Test
    fun safeApiCall_ioException_returnsFail() = runTest {
        val offline = IOException("offline")

        val result = safeApiCall<Int, Int>({ throw offline }) { it }

        assertTrue(result is ResponseResult.Fail)
        assertSame(offline, (result as ResponseResult.Fail).exception)
    }

    @Test
    fun safeApiCall_httpError_returnsFail() = runTest {
        val result = safeApiCall({ Response.error<Int>(404, "".toResponseBody()) }) { it }

        assertTrue(result is ResponseResult.Fail)
    }

    @Test
    fun safeApiCall_mapperThrows_returnsFail() = runTest {
        // e.g. a malformed body (captive portal page) that fails while being mapped.
        val result = safeApiCall({ Response.success(2) }) { error("bad body") }

        assertTrue(result is ResponseResult.Fail)
    }

    @Test
    fun safeApiCall_cancellation_isRethrown() {
        assertThrows(CancellationException::class.java) {
            kotlinx.coroutines.runBlocking {
                safeApiCall<Int, Int>({ throw CancellationException("left the screen") }) { it }
            }
        }
    }
}
