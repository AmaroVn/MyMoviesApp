package com.andura.network.config

import com.andura.network.config.URLByEnvironment.Companion.PRODUCTION
import com.andura.network.config.URLByEnvironment.Companion.STAGING
import org.koin.core.annotation.Factory

@Factory
internal class UnifiedURLByEnvironment: URLByEnvironment {
    override fun getURLbyEnvironment(): String {
        // TODO update the production environment to a dynamic one
        return when (PRODUCTION) {
            PRODUCTION -> URL_PROD
            STAGING -> URL_STAGING
            else -> URL_DEV
        }
    }

    override fun getPosterURLbyEnvironment() = URL_POSTER

    override fun getBackdropURLbyEnvironment() = URL_BACKDROP

    companion object {
        private const val VERSION = "3"
        private const val URL_DEV = "https://api.themoviedb.org/$VERSION/"
        private const val URL_STAGING = "https://api.themoviedb.org/$VERSION/"
        private const val URL_PROD = "https://api.themoviedb.org/$VERSION/"
        private const val URL_POSTER = "https://image.tmdb.org/t/p/w400/"
        private const val URL_BACKDROP = "https://image.tmdb.org/t/p/w500/"
    }
}
