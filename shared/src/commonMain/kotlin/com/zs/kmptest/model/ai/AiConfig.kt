package com.zs.kmptest.model.ai

data class AiConfig(
    val id: String,
    val userId: String,
    val baseUrl: String = "",
    val apiKey: String = "",
    val modelName: String = "",
    val temperature: Double = 0.7,
    val maxTokens: Int = 2048,
    val streamEnabled: Boolean = false,
    val proxyUrl: String? = null,
    val isConfigured: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)