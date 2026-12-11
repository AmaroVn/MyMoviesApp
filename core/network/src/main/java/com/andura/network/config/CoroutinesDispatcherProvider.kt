package com.andura.network.config

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

open class CoroutinesDispatcherProvider {
    open val default = Dispatchers.Default
    open val io = Dispatchers.IO
    open val main: CoroutineDispatcher = Dispatchers.Main.immediate
}
