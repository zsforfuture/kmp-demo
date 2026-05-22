package com.zs.kmptest.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.model.focus.PomodoroSession
import com.zs.kmptest.model.focus.PomodoroStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FocusRepository(private val db: AppDatabase) {

    fun getRecentPomodoros(userId: String): Flow<List<PomodoroSession>> =
        db.pomodoroSessionQueries.selectRecentPomodoros(userId)
            .asFlow().mapToList(Dispatchers.IO)
            .map { list -> list.map { it.toDomain() } }

    fun savePomodoroSession(session: PomodoroSession) {
        db.pomodoroSessionQueries.insertPomodoroSession(
            session.id, session.userId, session.taskTitle,
            session.plannedMinutes.toLong(), session.actualMinutes.toLong(),
            session.status.key, session.linkedEnemyId,
            session.xpEarned.toLong(), session.createdAt, session.completedAt
        )
    }

    fun updatePomodoroStatus(id: String, status: PomodoroStatus, actualMinutes: Int, completedAt: Long?) {
        db.pomodoroSessionQueries.updatePomodoroStatus(
            status.key, actualMinutes.toLong(), completedAt, id
        )
    }

    private fun com.zs.kmptest.database.Pomodoro_session.toDomain() = PomodoroSession(
        id = id, userId = user_id, taskTitle = task_title,
        plannedMinutes = planned_minutes.toInt(),
        actualMinutes = actual_minutes.toInt(),
        status = PomodoroStatus.fromKey(status),
        linkedEnemyId = linked_enemy_id,
        xpEarned = xp_earned.toInt(),
        createdAt = created_at, completedAt = completed_at
    )
}
