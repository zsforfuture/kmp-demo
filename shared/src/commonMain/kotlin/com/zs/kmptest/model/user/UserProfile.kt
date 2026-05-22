package com.zs.kmptest.model.user

data class UserProfile(
    val id: String,
    val nickname: String,
    val createdAt: Long,
    val level: Int = 1,
    val xp: Int = 0,
    val growthPoints: Int = 0,
    val focusCoins: Int = 0,
    val battleEnergy: Int = 0,
    val onboardingCompleted: Boolean = false,
    val selectedGoals: List<GoalType> = emptyList(),
    val selectedSpace: GrowthSpaceType = GrowthSpaceType.GARDEN
)