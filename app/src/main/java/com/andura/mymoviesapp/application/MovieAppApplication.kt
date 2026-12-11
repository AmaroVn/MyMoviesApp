package com.andura.mymoviesapp.application

import android.app.Application
import com.andura.data.movie.di.DataMovieModule
import com.andura.data.settings.di.DataSettingsModule
import com.andura.home.di.HomeModule
import com.andura.mymoviesapp.di.AppModule
import com.andura.movie.di.MovieModule
import com.andura.network.di.NetworkModule
import com.andura.settings.di.SettingsModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext.startKoin
import org.koin.ksp.generated.module
import org.koin.plugin.module.dsl.modules

class MovieAppApplication: Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@MovieAppApplication)
            modules(
                AppModule().module,
                HomeModule().module,
                NetworkModule().module,
                DataMovieModule().module,
                DataSettingsModule().module,
                MovieModule().module,
                SettingsModule().module
            )
        }
    }
}
