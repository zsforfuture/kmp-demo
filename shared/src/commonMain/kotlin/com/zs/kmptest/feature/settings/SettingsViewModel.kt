package com.zs.kmptest.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zs.kmptest.core.ai.AiAgent
import com.zs.kmptest.core.util.generateId
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.model.ai.*
import com.zs.kmptest.model.theme.LivingThemeState
import com.zs.kmptest.model.theme.ThemeStyle
import com.zs.kmptest.repository.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock

class SettingsViewModel(private val db: AppDatabase) : ViewModel() {
    private val aiRepo = AiRepository(db)
    private val themeRepo = ThemeRepository(db)
    private val aiAgent = AiAgent()

    private val _config = MutableStateFlow(AiConfig(id = "", userId = ""))
    val config: StateFlow<AiConfig> = _config.asStateFlow()

    private val _profile = MutableStateFlow(AiCompanionProfile(id = "", userId = ""))
    val profile: StateFlow<AiCompanionProfile> = _profile.asStateFlow()

    private val _themeState = MutableStateFlow(LivingThemeState(id = "", userId = ""))
    val themeState: StateFlow<LivingThemeState> = _themeState.asStateFlow()

    private val _testResult = MutableStateFlow<String?>(null)
    val testResult: StateFlow<String?> = _testResult.asStateFlow()

    fun load(userId: String) {
        viewModelScope.launch {
            aiRepo.getAiConfig(userId).collect {
                _config.value = it ?: AiConfig(id = generateId(), userId = userId)
            }
        }
        viewModelScope.launch {
            aiRepo.getCompanionProfile(userId).collect {
                _profile.value = it ?: AiCompanionProfile(id = generateId(), userId = userId)
            }
        }
        viewModelScope.launch {
            themeRepo.getThemeState(userId).collect {
                _themeState.value = it ?: LivingThemeState(id = generateId(), userId = userId)
            }
        }
    }

    fun updateConfig(update: (AiConfig) -> AiConfig) {
        _config.value = update(_config.value)
    }

    fun saveConfig() {
        viewModelScope.launch {
            val toSave = _config.value.copy(
                isConfigured = _config.value.baseUrl.isNotBlank() && _config.value.apiKey.isNotBlank(),
                updatedAt = Clock.System.now().toEpochMilliseconds()
            )
            _config.value = toSave
            aiRepo.saveAiConfig(toSave)
        }
    }

    fun updateProfile(update: (AiCompanionProfile) -> AiCompanionProfile) {
        _profile.value = update(_profile.value)
        viewModelScope.launch {
            aiRepo.saveCompanionProfile(_profile.value.copy(
                updatedAt = Clock.System.now().toEpochMilliseconds()
            ))
        }
    }

    fun updateThemeStyle(style: ThemeStyle) {
        _themeState.value = _themeState.value.copy(activeStyle = style)
        viewModelScope.launch {
            themeRepo.saveThemeState(_themeState.value.copy(
                updatedAt = Clock.System.now().toEpochMilliseconds()
            ))
        }
    }

    fun updateAnimationIntensity(intensity: Int) {
        _themeState.value = _themeState.value.copy(animationIntensity = intensity.coerceIn(0, 3))
        viewModelScope.launch {
            themeRepo.saveThemeState(_themeState.value.copy(
                updatedAt = Clock.System.now().toEpochMilliseconds()
            ))
        }
    }

    fun testConnection() {
        viewModelScope.launch {
            _testResult.value = "测试中..."
            val result = aiAgent.testConnection(_config.value)
            _testResult.value = when (result) {
                is com.zs.kmptest.network.ApiResult.Success -> "连接成功！"
                is com.zs.kmptest.network.ApiResult.Error -> "连接失败: ${result.message}"
            }
        }
    }
}
