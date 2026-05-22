package com.zs.kmptest.core.ai

import com.zs.kmptest.model.ai.AiConfig
import com.zs.kmptest.network.ApiResult
import com.zs.kmptest.network.KtorClient
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class ChatMessage(val role: String, val content: String)

@Serializable
data class ChatRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val temperature: Double = 0.7,
    val max_tokens: Int = 2048,
    val stream: Boolean = false
)

@Serializable
data class ChatResponse(val choices: List<ChatChoice>)

@Serializable
data class ChatChoice(val message: ChatMessage)

class LlmClient {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private val ktorClient = KtorClient()

    suspend fun chat(config: AiConfig, systemPrompt: String, userMessage: String): ApiResult<String> {
        return try {
            val request = ChatRequest(
                model = config.modelName,
                messages = listOf(
                    ChatMessage(role = "system", content = systemPrompt),
                    ChatMessage(role = "user", content = userMessage)
                ),
                temperature = config.temperature,
                max_tokens = config.maxTokens,
                stream = config.streamEnabled
            )
            val url = config.baseUrl.trimEnd('/') + "/chat/completions"
            val responseBody = ktorClient.httpClient.post(url) {
                contentType(ContentType.Application.Json)
                header("Authorization", "Bearer ${config.apiKey}")
                setBody(json.encodeToString(ChatRequest.serializer(), request))
            }.bodyAsText()
            val response = json.decodeFromString(ChatResponse.serializer(), responseBody)
            val content = response.choices.firstOrNull()?.message?.content ?: ""
            ApiResult.Success(content)
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "AI request failed")
        }
    }

    suspend fun testConnection(config: AiConfig): ApiResult<String> {
        return chat(config, "You are a test.", "Say hello in one word.")
    }
}
