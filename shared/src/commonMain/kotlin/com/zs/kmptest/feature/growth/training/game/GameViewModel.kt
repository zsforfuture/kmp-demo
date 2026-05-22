package com.zs.kmptest.feature.growth.training.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zs.kmptest.core.util.generateId
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.model.training.TrainingSession
import com.zs.kmptest.model.training.TrainingType
import com.zs.kmptest.repository.TrainingRepository
import com.zs.kmptest.usecase.GrowthEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock

enum class GamePhase {
    IDLE, EXPLAINING, COUNTDOWN, PLAYING, RESULT
}

data class GameState(
    val phase: GamePhase = GamePhase.IDLE,
    val trainingType: TrainingType = TrainingType.QUICK_CLASSIFY,
    val difficulty: Int = 1,
    val score: Int = 0,
    val accuracy: Double = 0.0,
    val reactionTimeMs: Int = 0,
    val durationSeconds: Int = 0,
    val xpEarned: Int = 0,
    val abilityDelta: Map<String, Int> = emptyMap()
)

class GameViewModel(private val db: AppDatabase, private val userId: String = "default_user") : ViewModel() {
    private val trainingRepo = TrainingRepository(db)
    private val growthEngine = GrowthEngine()

    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    private var startTimeMs: Long = 0L

    fun startGame(type: TrainingType, difficulty: Int) {
        _state.value = GameState(
            phase = GamePhase.EXPLAINING,
            trainingType = type,
            difficulty = difficulty
        )
    }

    fun beginCountdown() {
        _state.value = _state.value.copy(phase = GamePhase.COUNTDOWN)
    }

    fun startPlaying() {
        startTimeMs = Clock.System.now().toEpochMilliseconds()
        _state.value = _state.value.copy(phase = GamePhase.PLAYING)
    }

    fun endGame(score: Int, accuracy: Double, reactionTimeMs: Int) {
        val elapsed = ((Clock.System.now().toEpochMilliseconds() - startTimeMs) / 1000).toInt()
        val xp = growthEngine.xpForTraining(score, accuracy, _state.value.difficulty)
        val delta = growthEngine.abilityDeltaForTraining(_state.value.trainingType, _state.value.difficulty)

        _state.value = _state.value.copy(
            phase = GamePhase.RESULT,
            score = score,
            accuracy = accuracy,
            reactionTimeMs = reactionTimeMs,
            durationSeconds = elapsed,
            xpEarned = xp,
            abilityDelta = delta
        )

        viewModelScope.launch {
            val session = TrainingSession(
                id = generateId(),
                userId = userId,
                type = _state.value.trainingType,
                difficulty = _state.value.difficulty,
                score = score,
                accuracy = accuracy,
                reactionTimeMs = reactionTimeMs,
                durationSeconds = elapsed,
                xpEarned = xp,
                createdAt = Clock.System.now().toEpochMilliseconds()
            )
            trainingRepo.saveTrainingSession(session)
        }
    }

    fun reset() {
        _state.value = GameState()
    }
}
