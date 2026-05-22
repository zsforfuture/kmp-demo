package com.zs.kmptest.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.model.ai.CompanionPersonality
import com.zs.kmptest.model.enemy.HabitEnemy
import com.zs.kmptest.model.user.AbilityStats
import com.zs.kmptest.model.user.UserProfile
import com.zs.kmptest.repository.AiRepository
import com.zs.kmptest.repository.EnemyRepository
import com.zs.kmptest.repository.UserRepository
import com.zs.kmptest.usecase.AdaptiveLayoutEngine
import com.zs.kmptest.usecase.LayoutResult
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel(private val db: AppDatabase) : ViewModel() {
    private val userRepo = UserRepository(db)
    private val enemyRepo = EnemyRepository(db)
    private val aiRepo = AiRepository(db)
    private val layoutEngine = AdaptiveLayoutEngine()

    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile: StateFlow<UserProfile?> = _profile.asStateFlow()

    private val _abilities = MutableStateFlow<AbilityStats?>(null)
    val abilities: StateFlow<AbilityStats?> = _abilities.asStateFlow()

    private val _enemies = MutableStateFlow<List<HabitEnemy>>(emptyList())
    val enemies: StateFlow<List<HabitEnemy>> = _enemies.asStateFlow()

    private val _personality = MutableStateFlow(CompanionPersonality.GENTLE)
    val personality: StateFlow<CompanionPersonality> = _personality.asStateFlow()

    private val _layoutResult = MutableStateFlow(
        layoutEngine.computeLayout(
            page = "home",
            personality = CompanionPersonality.GENTLE,
            hasActiveEnemy = false,
            frequentPomodoroUser = false,
            recentSkips = 0
        )
    )
    val layoutResult: StateFlow<LayoutResult> = _layoutResult.asStateFlow()

    fun loadUserData(userId: String) {
        viewModelScope.launch {
            userRepo.getUserProfile(userId).collect { _profile.value = it }
        }
        viewModelScope.launch {
            userRepo.getAbilityStats(userId).collect { _abilities.value = it }
        }
        viewModelScope.launch {
            enemyRepo.getActiveEnemies(userId).collect { list ->
                _enemies.value = list
                updateLayout()
            }
        }
        viewModelScope.launch {
            aiRepo.getCompanionProfile(userId).collect { profile ->
                _personality.value = profile?.personality ?: CompanionPersonality.GENTLE
                updateLayout()
            }
        }
    }

    private fun updateLayout() {
        val hasEnemy = _enemies.value.isNotEmpty()
        _layoutResult.value = layoutEngine.computeLayout(
            page = "home",
            personality = _personality.value,
            hasActiveEnemy = hasEnemy,
            frequentPomodoroUser = false,
            recentSkips = 0
        )
    }
}
