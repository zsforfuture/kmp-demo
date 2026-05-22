package com.zs.kmptest.feature.growth.training.game

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.datetime.Clock
import kotlin.random.Random

private enum class NumberEchoPhase { SHOW, INPUT, ROUND_RESULT }

@Composable
fun NumberEchoGame(
    difficulty: Int,
    onEnd: (score: Int, accuracy: Double, reactionTimeMs: Int) -> Unit
) {
    val digitCount = when (difficulty) { 1 -> 4; 2 -> 6; else -> 8 }
    val totalRounds = when (difficulty) { 1 -> 5; 2 -> 6; else -> 8 }

    var currentRound by remember { mutableIntStateOf(0) }
    var phase by remember { mutableStateOf(NumberEchoPhase.SHOW) }
    var sequence by remember { mutableStateOf(generateSequence(digitCount)) }
    var userInput by remember { mutableStateOf("") }
    var roundStartTime by remember { mutableLongStateOf(0L) }
    var totalCorrect by remember { mutableIntStateOf(0) }
    var totalDigits by remember { mutableIntStateOf(0) }
    var totalReactionMs by remember { mutableIntStateOf(0) }
    var showTimer by remember { mutableIntStateOf(0) }

    // Show phase timer
    LaunchedEffect(phase, currentRound) {
        if (phase == NumberEchoPhase.SHOW) {
            showTimer = 2 + digitCount // More digits = more time to memorize
            while (showTimer > 0) {
                delay(1000)
                showTimer--
            }
            phase = NumberEchoPhase.INPUT
            roundStartTime = Clock.System.now().toEpochMilliseconds()
        }
    }

    fun submitAnswer() {
        val correctInRound = sequence.asIterable().zip(userInput.asIterable()).count { (expected, actual) ->
            expected.digitToIntOrNull() == actual.digitToIntOrNull()
        }
        val reactionMs = (Clock.System.now().toEpochMilliseconds() - roundStartTime).toInt()

        totalCorrect += correctInRound
        totalDigits += sequence.length
        totalReactionMs += reactionMs
        currentRound++

        if (currentRound >= totalRounds) {
            val accuracy = if (totalDigits > 0) totalCorrect.toDouble() / totalDigits else 0.0
            val avgReaction = if (currentRound > 0) totalReactionMs / currentRound else 0
            onEnd(totalCorrect, accuracy, avgReaction)
        } else {
            sequence = generateSequence(digitCount)
            userInput = ""
            phase = NumberEchoPhase.SHOW
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Round indicator
        Text(
            "第 ${currentRound + 1} / $totalRounds 轮",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(16.dp))

        when (phase) {
            NumberEchoPhase.SHOW -> {
                Text("记住这个序列", style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text("剩余 ${showTimer}s", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Text(
                        text = sequence,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        letterSpacing = 8.sp,
                        modifier = Modifier.padding(32.dp).fillMaxWidth()
                    )
                }
            }

            NumberEchoPhase.INPUT -> {
                Text("输入你记住的数字", style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(24.dp))

                // Display input with blanks
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    sequence.forEachIndexed { index, _ ->
                        Card(
                            modifier = Modifier.size(48.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (index < userInput.length)
                                    MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Text(
                                    text = if (index < userInput.length) userInput[index].toString() else "_",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Number pad
                val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "清除", "0", "确认")
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(keys) { key ->
                        Button(
                            onClick = {
                                when {
                                    key == "清除" -> userInput = ""
                                    key == "确认" -> {
                                        if (userInput.isNotEmpty()) submitAnswer()
                                    }
                                    userInput.length < sequence.length -> userInput += key
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = if (key == "确认") ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ) else ButtonDefaults.buttonColors()
                        ) {
                            Text(key)
                        }
                    }
                }
            }

            NumberEchoPhase.ROUND_RESULT -> {
                // Handled by round transition logic
            }
        }
    }
}

private fun generateSequence(length: Int): String = buildString {
    repeat(length) {
        append(Random.nextInt(0, 10))
    }
}
