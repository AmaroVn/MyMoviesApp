package com.andura.settings.domain.usecases

import com.andura.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Factory

@Factory
class ObserveDarkModeUseCase(private val repository: SettingsRepository) {
    operator fun invoke(): Flow<Boolean?> = repository.darkMode
}
