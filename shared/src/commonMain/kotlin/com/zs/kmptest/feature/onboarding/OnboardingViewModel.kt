package com.zs.kmptest.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zs.kmptest.core.ai.EnemyTemplates
import com.zs.kmptest.core.util.generateId
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.model.ai.AiCompanionProfile
import com.zs.kmptest.model.ai.AiConfig
import com.zs.kmptest.model.ai.CompanionPersonality
import com.zs.kmptest.model.theme.LivingThemeState
import com.zs.kmptest.model.theme.ThemeStyle
import com.zs.kmptest.model.user.AbilityStats
import com.zs.kmptest.model.user.GoalType
import com.zs.kmptest.model.user.GrowthSpaceType
import com.zs.kmptest.model.user.UserProfile
import com.zs.kmptest.repository.AiRepository
import com.zs.kmptest.repository.EnemyRepository
import com.zs.kmptest.repository.ThemeRepository
import com.zs.kmptest.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock

data class OnboardingState(
    val step: Int = 0,
    val nickname: String = "",
    val selectedGoals: Set<GoalType> = emptySet(),
    val selectedSpace: GrowthSpaceType = GrowthSpaceType.GARDEN,
    val selectedPersonality: CompanionPersonality = CompanionPersonality.GENTLE,
    val aiBaseUrl: String = "",
    val aiApiKey: String = "",
    val aiModelName: String = "",
    val habitDescription: String = "",
    val isCompleted: Boolean = false,
    val userId: String? = null
)

class OnboardingViewModel(private val db: AppDatabase) : ViewModel() {
    private val userRepo = UserRepository(db)
    private val enemyRepo = EnemyRepository(db)
    private val aiRepo = AiRepository(db)
    private val themeRepo = ThemeRepository(db)

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state

    fun updateState(update: (OnboardingState) -> OnboardingState) {
        _state.value = update(_state.value)
    }

    fun nextStep() {
        _state.value = _state.value.copy(step = (_state.value.step + 1).coerceAtMost(5))
    }

    fun previousStep() {
        _state.value = _state.value.copy(step = (_state.value.step - 1).coerceAtLeast(0))
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            val s = _state.value
            val now = Clock.System.now().toEpochMilliseconds()
            val userId = generateId()

            val profile = UserProfile(
                id = userId,
                nickname = s.nickname.ifBlank { "冒险者" },
                createdAt = now,
                onboardingCompleted = true,
                selectedGoals = s.selectedGoals.toList(),
                selectedSpace = s.selectedSpace
            )
            userRepo.saveUserProfile(profile)

            val stats = AbilityStats(id = generateId(), userId = userId, updatedAt = now)
            userRepo.saveAbilityStats(stats)

            val companionProfile = AiCompanionProfile(
                id = generateId(),
                userId = userId,
                personality = s.selectedPersonality,
                createdAt = now,
                updatedAt = now
            )
            aiRepo.saveCompanionProfile(companionProfile)

            val isAiConfigured = s.aiBaseUrl.isNotBlank() && s.aiApiKey.isNotBlank()
            val aiConfig = AiConfig(
                id = generateId(),
                userId = userId,
                baseUrl = s.aiBaseUrl,
                apiKey = s.aiApiKey,
                modelName = s.aiModelName.ifBlank { "gpt-3.5-turbo" },
                isConfigured = isAiConfigured,
                createdAt = now,
                updatedAt = now
            )
            aiRepo.saveAiConfig(aiConfig)

            val themeState = LivingThemeState(
                id = generateId(),
                userId = userId,
                baseSpace = s.selectedSpace.key,
                activeStyle = ThemeStyle.WARM_ORGANIC,
                updatedAt = now
            )
            themeRepo.saveThemeState(themeState)

            if (s.habitDescription.isNotBlank()) {
                val enemy = EnemyTemplates.matchTemplate(s.habitDescription, userId)
                enemyRepo.saveEnemy(enemy)
            }

            _state.value = _state.value.copy(isCompleted = true, userId = userId)
        }
    }
}
