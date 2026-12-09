package com.andura.data.settings.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.andura.data.settings.createSettingsDataStore
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
@ComponentScan("com.andura.data.settings")
class DataSettingsModule {
    /** One DataStore per file per process: DataStore fails if two instances share a file. */
    @Single
    internal fun provideSettingsDataStore(context: Context): DataStore<Preferences> =
        createSettingsDataStore { context.preferencesDataStoreFile("settings") }
}
