package com.zs.kmptest.feature.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zs.kmptest.core.ai.AiAgent
import com.zs.kmptest.core.ai.PromptTemplates
import com.zs.kmptest.core.ai.SummaryTemplates
import com.zs.kmptest.core.util.generateId
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.model.ai.*
import com.zs.kmptest.model.user.AbilityStats
import com.zs.kmptest.model.user.UserProfile
import com.zs.kmptest.repository.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SummaryViewModel(private val db: AppDatabase) : ViewModel() {
    private val aiRepo = AiRepository(db)
    private val userRepo = UserRepository(db)

    private val _summaries = MutableStateFlow<List<AiSummary>>(emptyList())
    val summaries: StateFlow<List<AiSummary>> = _summaries.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile: StateFlow<UserProfile?> = _profile.asStateFlow()

    private val _abilities = MutableStateFlow<AbilityStats?>(null)
    val abilities: StateFlow<AbilityStats?> = _abilities.asStateFlow()

    private val aiAgent = AiAgent()

    fun load(userId: String) {
        viewModelScope.launch {
            aiRepo.getRecentSummariesFlow(userId, SummaryType.DAILY.key).collect {
                _summaries.value = it
            }
        }
        viewModelScope.launch {
            userRepo.getUserProfile(userId).collect { _profile.value = it }
        }
        viewModelScope.launch {
            userRepo.getAbilityStats(userId).collect { _abilities.value = it }
        }
    }

    fun generateDailySummary(userId: String) {
        viewModelScope.launch {
            _isGenerating.value = true
            try {
                val config = aiRepo.getAiConfigOnce(userId)
                val companionProfile = aiRepo.getCompanionProfileOnce(userId)
                val personality = companionProfile?.personality ?: CompanionPersonality.GENTLE

                val summary = if (config?.isConfigured == true) {
                    val context = buildContext(userId)
                    aiAgent.request(
                        config = config,
                        personality = personality,
                        systemPrompt = PromptTemplates.dailySummaryPrompt(context, personality),
                        userMessage = context,
                        parser = { raw ->
                            val parsed = com.zs.kmptest.core.ai.ResponseParser().parse<Map<String, String>>(raw)
                            parsed?.let { p ->
                                AiSummary(
                                    id = generateId(),
                                    userId = userId,
                                    type = SummaryType.DAILY,
                                    title = p["title"] ?: "今日总结",
                                    content = p["content"] ?: "",
                                    personalityUsed = personality.key,
                                    generatedBy = "ai",
                                    createdAt = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
                                )
                            }
                        },
                        fallback = {
                            SummaryTemplates.generateDailySummary(userId, personality, 0, 0, 0, 0)
                        }
                    )
                } else {
                    SummaryTemplates.generateDailySummary(userId, personality, 0, 0, 0, 0)
                }
                aiRepo.saveAiSummary(summary)
            } finally {
                _isGenerating.value = false
            }
        }
    }

    private suspend fun buildContext(userId: String): String {
        val p = _profile.value
        val a = _abilities.value
        val sb = StringBuilder("用户ID: $userId")
        if (p != null) sb.append(", 等级: ${p.level}, XP: ${p.xp}")
        if (a != null) sb.append(", 敏捷: ${a.agility}, 记忆: ${a.memory}, 专注: ${a.focus}")
        return sb.toString()
    }
}
