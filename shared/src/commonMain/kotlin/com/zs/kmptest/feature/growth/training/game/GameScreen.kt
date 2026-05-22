package com.zs.kmptest.feature.growth.training.game

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zs.kmptest.model.training.TrainingType
import kotlinx.coroutines.delay

private val trainingExplanations = mapOf(
    TrainingType.QUICK_CLASSIFY to Triple(
        "快速分类",
        "通过快速将项目归类到正确类别，训练你的反应速度和认知灵活性。",
        "反应速度是克服拖延的关键能力——当你能快速做出判断，就不容易陷入犹豫。"
    ),
    TrainingType.NUMBER_ECHO to Triple(
        "数字回声",
        "通过记忆和复现数字序列，训练你的工作记忆容量。",
        "工作记忆是执行功能的基石——更强的记忆让你能同时处理更多信息。"
    ),
    TrainingType.DISTRACTION_FILTER to Triple(
        "干扰过滤",
        "在干扰项中识别目标，训练你的注意力控制能力。",
        "注意力控制决定你能否在干扰中保持专注——这是抵抗诱惑的核心能力。"
    )
)

@Composable
fun GameScreen(
    trainingType: TrainingType,
    difficulty: Int,
    viewModel: GameViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(trainingType, difficulty) {
        if (state.phase == GamePhase.IDLE) {
            viewModel.startGame(trainingType, difficulty)
        }
    }

    when (state.phase) {
        GamePhase.EXPLAINING -> ExplainingPhase(
            trainingType = trainingType,
            onStart = { viewModel.beginCountdown() }
        )
        GamePhase.COUNTDOWN -> CountdownPhase(
            onFinished = { viewModel.startPlaying() }
        )
        GamePhase.PLAYING -> PlayingPhase(
            trainingType = trainingType,
            difficulty = difficulty,
            onEnd = { score, accuracy, reactionTime ->
                viewModel.endGame(score, accuracy, reactionTime)
            }
        )
        GamePhase.RESULT -> ResultPhase(
            state = state,
            onRetry = {
                viewModel.reset()
                viewModel.startGame(trainingType, difficulty)
            },
            onBack = onBack
        )
        GamePhase.IDLE -> {
            // Should not be visible
        }
    }
}

@Composable
private fun ExplainingPhase(
    trainingType: TrainingType,
    onStart: () -> Unit
) {
    val info = trainingExplanations[trainingType]!!
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = info.first,
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = info.second,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = info.third,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onStart) {
            Text("开始")
        }
    }
}

@Composable
private fun CountdownPhase(onFinished: () -> Unit) {
    var count by remember { mutableIntStateOf(3) }

    LaunchedEffect(count) {
        if (count > 0) {
            delay(1000)
            count--
        } else {
            onFinished()
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = if (count > 0) count.toString() else "GO!",
            fontSize = 72.sp,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun PlayingPhase(
    trainingType: TrainingType,
    difficulty: Int,
    onEnd: (score: Int, accuracy: Double, reactionTimeMs: Int) -> Unit
) {
    when (trainingType) {
        TrainingType.QUICK_CLASSIFY -> QuickClassifyGame(difficulty = difficulty, onEnd = onEnd)
        TrainingType.NUMBER_ECHO -> NumberEchoGame(difficulty = difficulty, onEnd = onEnd)
        TrainingType.DISTRACTION_FILTER -> DistractionFilterGame(difficulty = difficulty, onEnd = onEnd)
    }
}

@Composable
private fun ResultPhase(
    state: GameState,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("训练完成", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(24.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                ResultRow("得分", "${state.score}")
                ResultRow("准确率", "${(state.accuracy * 100).toInt()}%")
                ResultRow("反应时间", "${state.reactionTimeMs}ms")
                ResultRow("时长", "${state.durationSeconds}s")
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                ResultRow("获得 XP", "+${state.xpEarned}", highlight = true)
                if (state.abilityDelta.isNotEmpty()) {
                    val deltaText = state.abilityDelta.entries.joinToString(", ") { "${it.key} +${it.value}" }
                    ResultRow("能力提升", deltaText, highlight = true)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedButton(onClick = onBack) { Text("返回") }
            Button(onClick = onRetry) { Text("再来一次") }
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = if (highlight) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface
        )
    }
}
