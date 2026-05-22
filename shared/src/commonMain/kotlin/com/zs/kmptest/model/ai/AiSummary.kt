package com.zs.kmptest.model.ai

data class AiSummary(
    val id: String,
    val userId: String,
    val type: SummaryType,
    val title: String,
    val content: String,
    val structuredInsights: String = "{}",
    val personalityUsed: String = "",
    val generatedBy: String = "rule",
    val createdAt: Long
)