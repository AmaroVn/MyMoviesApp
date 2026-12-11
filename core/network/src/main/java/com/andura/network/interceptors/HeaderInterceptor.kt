package com.andura.network.interceptors

import com.andura.network.BuildConfig
import okhttp3.Interceptor
import okhttp3.Response
import org.koin.core.annotation.Single

@Single
class HeaderInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response = chain.run {
        proceed(
            request()
                .newBuilder()
                .header(AUTHORIZATION, "Bearer ${BuildConfig.TMDB_API_TOKEN}")
                .header(ACCEPT, "application/json")
                .build()
        )
    }

    companion object {
        private const val AUTHORIZATION = "Authorization"
        private const val ACCEPT = "accept"
    }
}
