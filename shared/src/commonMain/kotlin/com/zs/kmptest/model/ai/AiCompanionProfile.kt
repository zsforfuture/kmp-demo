package com.zs.kmptest.model.ai

data class AiCompanionProfile(
    val id: String,
    val userId: String,
    val personality: CompanionPersonality = CompanionPersonality.GENTLE,
    val toneIntensity: Int = 3,
    val proactiveReminderLevel: Int = 3,
    val enableAdaptiveLayout: Boolean = true,
    val enableTrainingExplanation: Boolean = true,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)