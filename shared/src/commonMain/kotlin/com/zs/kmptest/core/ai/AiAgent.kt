package com.zs.kmptest.core.ai

import com.zs.kmptest.model.ai.AiConfig
import com.zs.kmptest.model.ai.CompanionPersonality
import com.zs.kmptest.network.ApiResult

class AiAgent(
    private val llmClient: LlmClient = LlmClient(),
    private val responseParser: ResponseParser = ResponseParser(),
    private val safetyFilter: SafetyFilter = SafetyFilter()
) {
    suspend fun <T> request(
        config: AiConfig,
        personality: CompanionPersonality,
        systemPrompt: String,
        userMessage: String,
        parser: (String) -> T?,
        fallback: () -> T
    ): T {
        if (!config.isConfigured) return fallback()
        val result = llmClient.chat(config, systemPrompt, userMessage)
        val raw = when (result) {
            is ApiResult.Success -> result.data
            is ApiResult.Error -> return fallback()
        }
        val filtered = safetyFilter.filter(raw)
        return parser(filtered) ?: fallback()
    }

    suspend fun testConnection(config: AiConfig): ApiResult<String> {
        return llmClient.testConnection(config)
    }
}
