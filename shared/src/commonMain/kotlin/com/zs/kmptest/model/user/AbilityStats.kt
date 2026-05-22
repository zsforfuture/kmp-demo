package com.zs.kmptest.model.user

data class AbilityStats(
    val id: String,
    val userId: String,
    val agility: Int = 0,
    val memory: Int = 0,
    val focus: Int = 0,
    val selfControl: Int = 0,
    val reflection: Int = 0,
    val updatedAt: Long = 0L
)