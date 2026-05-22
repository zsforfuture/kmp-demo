package com.zs.kmptest.model.focus

data class PomodoroSession(
    val id: String,
    val userId: String,
    val taskTitle: String,
    val plannedMinutes: Int,
    val actualMinutes: Int = 0,
    val status: PomodoroStatus = PomodoroStatus.RUNNING,
    val linkedEnemyId: String? = null,
    val xpEarned: Int = 0,
    val createdAt: Long,
    val completedAt: Long? = null
)