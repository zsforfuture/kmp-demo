package com.zs.kmptest.feature.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zs.kmptest.core.adaptiveui.ComponentPool
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.model.enemy.HabitEnemy
import com.zs.kmptest.model.user.AbilityStats
import com.zs.kmptest.model.user.UserProfile
import com.zs.kmptest.usecase.LayoutResult

@Composable
fun HomeScreen(
    db: AppDatabase,
    userId: String? = null,
    modifier: Modifier = Modifier
) {
    val viewModel = remember { HomeViewModel(db) }
    val profile by viewModel.profile.collectAsState()
    val abilities by viewModel.abilities.collectAsState()
    val enemies by viewModel.enemies.collectAsState()
    val layoutResult by viewModel.layoutResult.collectAsState()
    val personality by viewModel.personality.collectAsState()

    LaunchedEffect(userId) {
        userId?.let { viewModel.loadUserData(it) }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        items(layoutResult.componentOrder) { componentId ->
            when (componentId) {
                ComponentPool.LEVEL_HEADER -> LevelHeaderCard(profile)
                ComponentPool.ACTIVE_ENEMY -> ActiveEnemyCard(enemies)
                ComponentPool.TODAY_QUEST -> TodayQuestCard(layoutResult)
                ComponentPool.AI_INSIGHT -> AiInsightCard(layoutResult, personality.label)
                ComponentPool.GROWTH_RADAR -> GrowthRadarCard(abilities)
            }
        }
    }
}

@Composable
private fun LevelHeaderCard(profile: UserProfile?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = profile?.nickname ?: "冒险者",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Lv.${profile?.level ?: 1}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            val xp = profile?.xp ?: 0
            val xpForLevel = 100
            LinearProgressIndicator(
                progress = { (xp % xpForLevel) / xpForLevel.toFloat() },
                modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "XP: $xp / $xpForLevel",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ActiveEnemyCard(enemies: List<HabitEnemy>) {
    if (enemies.isEmpty()) return
    val enemy = enemies.first()
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = enemy.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                AssistChip(
                    onClick = { },
                    label = { Text("对抗") }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            val hpRatio = if (enemy.maxHp > 0) enemy.hp.toFloat() / enemy.maxHp else 0f
            LinearProgressIndicator(
                progress = { hpRatio },
                modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small),
                color = if (hpRatio > 0.5f) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "HP: ${enemy.hp} / ${enemy.maxHp}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TodayQuestCard(layoutResult: LayoutResult) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "今日任务",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = layoutResult.primaryMessage,
                style = MaterialTheme.typography.bodyLarge
            )
            layoutResult.primaryAction?.let { action ->
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = { }) {
                    Text(action.label)
                }
            }
        }
    }
}

@Composable
private fun AiInsightCard(layoutResult: LayoutResult, personalityLabel: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$personalityLabel 的建议",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = layoutResult.primaryMessage,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun GrowthRadarCard(abilities: AbilityStats?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "能力雷达",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
            val stats = listOf(
                "专注力" to (abilities?.focus ?: 0),
                "记忆力" to (abilities?.memory ?: 0),
                "敏捷" to (abilities?.agility ?: 0),
                "自控力" to (abilities?.selfControl ?: 0),
                "反思" to (abilities?.reflection ?: 0)
            )
            stats.forEach { (label, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.width(56.dp)
                    )
                    LinearProgressIndicator(
                        progress = { (value / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.weight(1f).height(6.dp).clip(MaterialTheme.shapes.extraSmall),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$value",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
