package com.andura.network.config

interface URLByEnvironment {
    fun getURLbyEnvironment(): String
    fun getPosterURLbyEnvironment(): String
    fun getBackdropURLbyEnvironment(): String

    companion object {
        const val PRODUCTION = "production"
        const val STAGING = "staging"
    }
}
