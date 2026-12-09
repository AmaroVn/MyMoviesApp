package com.andura.settings.domain.usecases

import com.andura.settings.domain.repository.SettingsRepository
import org.koin.core.annotation.Factory

@Factory
class SetDarkModeUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(enabled: Boolean) = repository.setDarkMode(enabled)
}
