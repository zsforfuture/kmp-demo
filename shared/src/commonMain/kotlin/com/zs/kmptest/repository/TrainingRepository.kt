package com.zs.kmptest.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.model.training.TrainingSession
import com.zs.kmptest.model.training.TrainingType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TrainingRepository(private val db: AppDatabase) {

    fun getRecentTraining(userId: String): Flow<List<TrainingSession>> =
        db.trainingSessionQueries.selectRecentTraining(userId)
            .asFlow().mapToList(Dispatchers.IO)
            .map { list -> list.map { it.toDomain() } }

    fun saveTrainingSession(session: TrainingSession) {
        db.trainingSessionQueries.insertTrainingSession(
            session.id, session.userId, session.type.key,
            session.difficulty.toLong(), session.score.toLong(),
            session.accuracy, session.reactionTimeMs.toLong(),
            session.durationSeconds.toLong(), session.xpEarned.toLong(),
            session.createdAt
        )
    }

    private fun com.zs.kmptest.database.Training_session.toDomain() = TrainingSession(
        id = id, userId = user_id, type = TrainingType.fromKey(type),
        difficulty = difficulty.toInt(), score = score.toInt(),
        accuracy = accuracy, reactionTimeMs = reaction_time_ms.toInt(),
        durationSeconds = duration_seconds.toInt(), xpEarned = xp_earned.toInt(),
        createdAt = created_at
    )
}
