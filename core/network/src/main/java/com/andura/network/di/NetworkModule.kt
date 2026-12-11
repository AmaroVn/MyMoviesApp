package com.andura.network.di

import com.andura.network.config.CoroutinesDispatcherProvider
import com.andura.network.config.URLByEnvironment
import com.andura.network.interceptors.HeaderInterceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Factory
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Module
@ComponentScan("com.andura.network")
class NetworkModule {
    @Single
    fun provideRetrofit(
        client: OkHttpClient,
        urlByEnvironment: URLByEnvironment,
        headerInterceptor: HeaderInterceptor,
    ): Retrofit {
        val httpClient = getHttpClient(
            client,
            headerInterceptor,
            //TODO change for a dynamic way
            false
        )
        return Retrofit.Builder()
            .baseUrl(urlByEnvironment.getURLbyEnvironment())
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private fun getHttpClient(
        client: OkHttpClient,
        headerInterceptor: HeaderInterceptor,
        isProduction: Boolean
    ) = client.newBuilder().apply {
        if (isProduction.not()) {
            val logging = HttpLoggingInterceptor()
            logging.level = HttpLoggingInterceptor.Level.BODY
            addInterceptor(logging)
        }
        addInterceptor(headerInterceptor)
    }.build()

    @Single
    fun provideOkHttpClient(): OkHttpClient =
        OkHttpClient()

    @Factory
    fun coroutinesDispatcherProvider() = CoroutinesDispatcherProvider()
}
