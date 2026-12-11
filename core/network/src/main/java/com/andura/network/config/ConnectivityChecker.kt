package com.andura.network.config

interface ConnectivityChecker {
    fun isInternetAvailable(): Boolean
}
