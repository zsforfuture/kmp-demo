package com.zs.kmptest.core.ai

import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer

class ResponseParser {

    val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun extractJson(raw: String): String? {
        val codeBlock = raw.findAnyOf(listOf("```json", "```"))?.let { start ->
            val jsonStart = raw.indexOf('{', start.first)
            val jsonEnd = raw.lastIndexOf('}')
            if (jsonStart >= 0 && jsonEnd > jsonStart) raw.substring(jsonStart, jsonEnd + 1) else null
        }
        if (codeBlock != null) return codeBlock
        val firstBrace = raw.indexOf('{')
        val lastBrace = raw.lastIndexOf('}')
        if (firstBrace >= 0 && lastBrace > firstBrace) return raw.substring(firstBrace, lastBrace + 1)
        return null
    }

    inline fun <reified T> parse(raw: String): T? {
        val jsonStr = extractJson(raw) ?: return null
        return try {
            json.decodeFromString(serializer<T>(), jsonStr)
        } catch (_: Exception) {
            null
        }
    }
}
