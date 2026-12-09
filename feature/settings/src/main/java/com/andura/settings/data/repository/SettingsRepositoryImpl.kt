package com.andura.settings.data.repository

import com.andura.data.settings.SettingsLocalDataSource
import com.andura.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Factory

@Factory
internal class SettingsRepositoryImpl(
    private val dataSource: SettingsLocalDataSource
) : SettingsRepository {
    override val darkMode: Flow<Boolean?> = dataSource.darkMode

    override suspend fun setDarkMode(enabled: Boolean) = dataSource.setDarkMode(enabled)
}
