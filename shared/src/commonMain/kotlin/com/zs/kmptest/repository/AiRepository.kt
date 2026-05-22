package com.zs.kmptest.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.model.ai.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class AiRepository(private val db: AppDatabase) {
    private val json = Json { ignoreUnknownKeys = true }

    fun getAiConfig(userId: String): Flow<AiConfig?> =
        db.aiConfigQueries.selectAiConfig(userId)
            .asFlow().mapToOneOrNull(Dispatchers.IO)
            .map { it?.toConfigDomain() }

    fun saveAiConfig(config: AiConfig) {
        db.aiConfigQueries.insertAiConfig(
            config.id, config.userId, config.baseUrl, config.apiKey,
            config.modelName, config.temperature, config.maxTokens.toLong(),
            if (config.streamEnabled) 1L else 0L, config.proxyUrl,
            if (config.isConfigured) 1L else 0L, config.createdAt, config.updatedAt
        )
    }

    fun getCompanionProfile(userId: String): Flow<AiCompanionProfile?> =
        db.companionProfileQueries.selectCompanionProfile(userId)
            .asFlow().mapToOneOrNull(Dispatchers.IO)
            .map { it?.toProfileDomain() }

    fun saveCompanionProfile(profile: AiCompanionProfile) {
        db.companionProfileQueries.insertCompanionProfile(
            profile.id, profile.userId, profile.personality.key,
            profile.toneIntensity.toLong(), profile.proactiveReminderLevel.toLong(),
            if (profile.enableAdaptiveLayout) 1L else 0L,
            if (profile.enableTrainingExplanation) 1L else 0L,
            profile.createdAt, profile.updatedAt
        )
    }

    fun getAdaptiveUiState(page: String): Flow<AdaptiveUiState?> =
        db.adaptiveUiStateQueries.selectAdaptiveUiState(page)
            .asFlow().mapToOneOrNull(Dispatchers.IO)
            .map { it?.toAdaptiveDomain() }

    fun saveAdaptiveUiState(state: AdaptiveUiState) {
        db.adaptiveUiStateQueries.insertAdaptiveUiState(
            state.id, state.page, state.layoutStyle,
            json.encodeToString(kotlinx.serialization.serializer<List<String>>(), state.componentOrder),
            state.primaryMessage,
            json.encodeToString(kotlinx.serialization.serializer<PageAction?>(), state.primaryAction),
            state.reason, state.generatedBy, state.createdAt
        )
    }

    private fun com.zs.kmptest.database.Ai_config.toConfigDomain() = AiConfig(
        id = id, userId = user_id, baseUrl = base_url, apiKey = api_key,
        modelName = model_name, temperature = temperature,
        maxTokens = max_tokens.toInt(),
        streamEnabled = stream_enabled == 1L,
        proxyUrl = proxy_url,
        isConfigured = is_configured == 1L,
        createdAt = created_at, updatedAt = updated_at
    )

    private fun com.zs.kmptest.database.Ai_companion_profile.toProfileDomain() = AiCompanionProfile(
        id = id, userId = user_id,
        personality = CompanionPersonality.fromKey(personality),
        toneIntensity = tone_intensity.toInt(),
        proactiveReminderLevel = proactive_reminder_level.toInt(),
        enableAdaptiveLayout = enable_adaptive_layout == 1L,
        enableTrainingExplanation = enable_training_explanation == 1L,
        createdAt = created_at, updatedAt = updated_at
    )

    private fun com.zs.kmptest.database.Adaptive_ui_state.toAdaptiveDomain() = AdaptiveUiState(
        id = id, page = page, layoutStyle = layout_style,
        componentOrder = runCatching { json.decodeFromString<List<String>>(component_order) }.getOrDefault(emptyList()),
        primaryMessage = primary_message,
        primaryAction = runCatching { json.decodeFromString<PageAction>(primary_action) }.getOrNull(),
        reason = reason, generatedBy = generated_by, createdAt = created_at
    )
}
