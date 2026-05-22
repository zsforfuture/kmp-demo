package com.zs.kmptest.feature.growth.training.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.datetime.Clock
import kotlin.math.sqrt
import kotlin.random.Random

private data class Circle(
    val x: Float, val y: Float,
    val radius: Float,
    val isTarget: Boolean,
    val id: Int,
    val vx: Float, val vy: Float
)

@Composable
fun DistractionFilterGame(
    difficulty: Int,
    onEnd: (score: Int, accuracy: Double, reactionTimeMs: Int) -> Unit
) {
    val totalSeconds = when (difficulty) { 1 -> 30; 2 -> 45; else -> 60 }
    val circleCount = when (difficulty) { 1 -> 6; 2 -> 10; else -> 16 }
    val targetRatio = when (difficulty) { 1 -> 0.5f; 2 -> 0.4f; else -> 0.3f }
    val speed = when (difficulty) { 1 -> 1f; 2 -> 2f; else -> 3f }

    var remainingSeconds by remember { mutableIntStateOf(totalSeconds) }
    var circles by remember { mutableStateOf(listOf<Circle>()) }
    var hits by remember { mutableIntStateOf(0) }
    var falseTaps by remember { mutableIntStateOf(0) }
    var totalTaps by remember { mutableIntStateOf(0) }
    var totalReactionMs by remember { mutableIntStateOf(0) }
    var lastTargetTime by remember { mutableLongStateOf(Clock.System.now().toEpochMilliseconds()) }

    // Initialize circles
    LaunchedEffect(difficulty) {
        val initial = mutableListOf<Circle>()
        val targetCount = (circleCount * targetRatio).toInt()
        for (i in 0 until circleCount) {
            initial.add(Circle(
                x = Random.nextFloat() * 0.8f + 0.1f,
                y = Random.nextFloat() * 0.7f + 0.1f,
                radius = 0.04f,
                isTarget = i < targetCount,
                id = i,
                vx = (Random.nextFloat() - 0.5f) * speed * 0.01f,
                vy = (Random.nextFloat() - 0.5f) * speed * 0.01f
            ))
        }
        circles = initial
    }

    // Game timer and movement
    LaunchedEffect(Unit) {
        while (isActive && remainingSeconds > 0) {
            delay(1000)
            remainingSeconds--
        }
        if (remainingSeconds <= 0) {
            val accuracy = if (totalTaps > 0) hits.toDouble() / totalTaps else 0.0
            val avgReaction = if (hits > 0) totalReactionMs / hits else 0
            onEnd(hits, accuracy, avgReaction)
        }
    }

    // Animate circles
    LaunchedEffect(circles) {
        while (isActive) {
            delay(16) // ~60fps
            circles = circles.map { c ->
                var nx = c.x + c.vx
                var ny = c.y + c.vy
                if (nx < 0.05f || nx > 0.95f) return@map c.copy(vx = -c.vx, x = c.x + c.vx)
                if (ny < 0.1f || ny > 0.9f) return@map c.copy(vy = -c.vy, y = c.y + c.vy)
                c.copy(x = nx, y = ny)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Stats bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("${remainingSeconds}s", style = MaterialTheme.typography.titleMedium)
            Text("命中: $hits", style = MaterialTheme.typography.bodyMedium)
            Text("误触: $falseTaps", style = MaterialTheme.typography.bodyMedium)
        }
        LinearProgressIndicator(
            progress = { remainingSeconds.toFloat() / totalSeconds },
            modifier = Modifier.fillMaxWidth()
        )

        // Game canvas
        Canvas(
            modifier = Modifier.fillMaxSize().pointerInput(circles) {
                detectTapGestures { offset ->
                    val canvasWidth = size.width
                    val canvasHeight = size.height
                    val tapX = offset.x / canvasWidth
                    val tapY = offset.y / canvasHeight

                    // Find closest circle to tap
                    var hitCircle: Circle? = null
                    var minDist = Float.MAX_VALUE
                    for (c in circles) {
                        val dx = tapX - c.x
                        val dy = tapY - c.y
                        val dist = sqrt(dx * dx + dy * dy)
                        if (dist < c.radius * 2 && dist < minDist) {
                            minDist = dist
                            hitCircle = c
                        }
                    }

                    if (hitCircle != null) {
                        totalTaps++
                        if (hitCircle.isTarget) {
                            hits++
                            val now = Clock.System.now().toEpochMilliseconds()
                            totalReactionMs += (now - lastTargetTime).toInt()
                            lastTargetTime = now
                            // Respawn target at new position
                            circles = circles.map {
                                if (it.id == hitCircle.id) it.copy(
                                    x = Random.nextFloat() * 0.8f + 0.1f,
                                    y = Random.nextFloat() * 0.7f + 0.1f
                                ) else it
                            }
                        } else {
                            falseTaps++
                        }
                    }
                }
            }
        ) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            for (c in circles) {
                val color = if (c.isTarget) Color(0xFF4CAF50) else Color(0xFFF44336)
                drawCircle(
                    color = color,
                    radius = c.radius * canvasWidth,
                    center = Offset(c.x * canvasWidth, c.y * canvasHeight)
                )
            }
        }

        // Legend
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(modifier = Modifier.size(16.dp)) {
                drawCircle(color = Color(0xFF4CAF50), radius = 8f)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text("点击绿色", style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.width(24.dp))
            Canvas(modifier = Modifier.size(16.dp)) {
                drawCircle(color = Color(0xFFF44336), radius = 8f)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text("避开红色", style = MaterialTheme.typography.bodySmall)
        }
    }
}
