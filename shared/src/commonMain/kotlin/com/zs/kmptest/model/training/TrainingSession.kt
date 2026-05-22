package com.zs.kmptest.model.training

data class TrainingSession(
    val id: String,
    val userId: String,
    val type: TrainingType,
    val difficulty: Int = 1,
    val score: Int = 0,
    val accuracy: Double = 0.0,
    val reactionTimeMs: Int = 0,
    val durationSeconds: Int = 0,
    val xpEarned: Int = 0,
    val createdAt: Long
)