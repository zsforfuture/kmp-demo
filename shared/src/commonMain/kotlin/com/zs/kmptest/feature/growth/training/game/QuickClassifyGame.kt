package com.zs.kmptest.feature.growth.training.game

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.random.Random

private data class ClassifyItem(val word: String, val category: String)

private val allCategories = listOf("动物", "食物", "颜色", "数字")

private val dataset = listOf(
    ClassifyItem("猫", "动物"), ClassifyItem("狗", "动物"), ClassifyItem("鸟", "动物"),
    ClassifyItem("鱼", "动物"), ClassifyItem("兔", "动物"), ClassifyItem("马", "动物"),
    ClassifyItem("牛", "动物"), ClassifyItem("蛇", "动物"),
    ClassifyItem("苹果", "食物"), ClassifyItem("米饭", "食物"), ClassifyItem("面包", "食物"),
    ClassifyItem("牛奶", "食物"), ClassifyItem("鸡蛋", "食物"), ClassifyItem("面条", "食物"),
    ClassifyItem("香蕉", "食物"), ClassifyItem("蛋糕", "食物"),
    ClassifyItem("红色", "颜色"), ClassifyItem("蓝色", "颜色"), ClassifyItem("绿色", "颜色"),
    ClassifyItem("黄色", "颜色"), ClassifyItem("白色", "颜色"), ClassifyItem("黑色", "颜色"),
    ClassifyItem("紫色", "颜色"), ClassifyItem("橙色", "颜色"),
    ClassifyItem("一", "数字"), ClassifyItem("三", "数字"), ClassifyItem("七", "数字"),
    ClassifyItem("十", "数字"), ClassifyItem("百", "数字"), ClassifyItem("零", "数字"),
    ClassifyItem("五", "数字"), ClassifyItem("九", "数字")
)

@Composable
fun QuickClassifyGame(
    difficulty: Int,
    onEnd: (score: Int, accuracy: Double, reactionTimeMs: Int) -> Unit
) {
    val categoryCount = when (difficulty) { 1 -> 2; 2 -> 3; else -> 4 }
    val totalSeconds = when (difficulty) { 1 -> 30; 2 -> 60; else -> 90 }
    val activeCategories = allCategories.take(categoryCount)

    val filteredItems = remember(activeCategories) {
        dataset.filter { it.category in activeCategories }
    }

    var currentItem by remember { mutableStateOf(filteredItems.random()) }
    var correctCount by remember { mutableIntStateOf(0) }
    var totalAttempts by remember { mutableIntStateOf(0) }
    var totalReactionMs by remember { mutableIntStateOf(0) }
    var remainingSeconds by remember { mutableIntStateOf(totalSeconds) }
    var itemShownAt by remember { mutableLongStateOf(kotlinx.datetime.Clock.System.now().toEpochMilliseconds()) }
    var feedback by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        while (isActive && remainingSeconds > 0) {
            delay(1000)
            remainingSeconds--
        }
        if (remainingSeconds <= 0) {
            val accuracy = if (totalAttempts > 0) correctCount.toDouble() / totalAttempts else 0.0
            val avgReaction = if (totalAttempts > 0) (totalReactionMs / totalAttempts) else 0
            onEnd(correctCount, accuracy, avgReaction)
        }
    }

    LaunchedEffect(feedback) {
        if (feedback != null) {
            delay(400)
            feedback = null
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Timer
        Text(
            text = "${remainingSeconds}s",
            style = MaterialTheme.typography.headlineSmall,
            color = if (remainingSeconds <= 10) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { remainingSeconds.toFloat() / totalSeconds },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "正确: $correctCount / $totalAttempts",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Current item
        Card(
            modifier = Modifier.fillMaxWidth().weight(1f),
            colors = CardDefaults.cardColors(
                containerColor = when {
                    feedback == "correct" -> MaterialTheme.colorScheme.primaryContainer
                    feedback == "wrong" -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
            )
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = currentItem.word,
                    fontSize = 64.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Category buttons
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (categoryCount <= 2) 2 else categoryCount),
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(activeCategories) { category ->
                Button(
                    onClick = {
                        if (feedback != null) return@Button
                        val now = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
                        val reactionMs = (now - itemShownAt).toInt()
                        totalAttempts++
                        totalReactionMs += reactionMs

                        if (category == currentItem.category) {
                            correctCount++
                            feedback = "correct"
                        } else {
                            feedback = "wrong"
                        }

                        // Next item
                        currentItem = filteredItems.random()
                        itemShownAt = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text(category)
                }
            }
        }
    }
}
