package com.zs.kmptest.feature.growth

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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zs.kmptest.core.ai.EnemyTemplates
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.feature.growth.training.game.GameScreen
import com.zs.kmptest.feature.growth.training.game.GameViewModel
import com.zs.kmptest.model.enemy.HabitEnemy
import com.zs.kmptest.model.training.TrainingType
import com.zs.kmptest.repository.EnemyRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.reflect.KClass
import androidx.lifecycle.viewmodel.CreationExtras

private enum class GrowthTab(val label: String) {
    TRAINING("训练"),
    BATTLE("战斗"),
    FOCUS("专注")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrowthScreen(
    modifier: Modifier = Modifier,
    db: AppDatabase? = null,
    userId: String = "default_user"
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedTrainingType by remember { mutableStateOf<TrainingType?>(null) }
    val tabs = GrowthTab.entries

    Column(modifier = modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            tabs.forEachIndexed { index, tab ->
                SegmentedButton(
                    selected = index == selectedTab,
                    onClick = {
                        selectedTab = index
                        selectedTrainingType = null
                    },
                    shape = SegmentedButtonDefaults.itemShape(index, tabs.size)
                ) {
                    Text(tab.label)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(modifier = Modifier.fillMaxSize()) {
            when (selectedTab) {
                0 -> {
                    val type = selectedTrainingType
                    if (type != null && db != null) {
                        val gameViewModel: GameViewModel = viewModel(
                            factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                                override fun <T : androidx.lifecycle.ViewModel> create(modelClass: KClass<T>, extras: CreationExtras): T {
                                    @Suppress("UNCHECKED_CAST")
                                    return GameViewModel(db, userId) as T
                                }
                            }
                        )
                        GameScreen(
                            trainingType = type,
                            difficulty = 1,
                            viewModel = gameViewModel,
                            onBack = { selectedTrainingType = null }
                        )
                    } else {
                        TrainingTab(onStartGame = { selectedTrainingType = it })
                    }
                }
                1 -> BattleTab(db = db, userId = userId)
                2 -> FocusTab()
            }
        }
    }
}

@Composable
private fun TrainingTab(onStartGame: (TrainingType) -> Unit) {
    val trainingInfo = listOf(
        Triple(TrainingType.QUICK_CLASSIFY, "快速判断刺激类别", "通过快速分类训练反应速度"),
        Triple(TrainingType.NUMBER_ECHO, "记忆并复现数字序列", "通过数字回声训练工作记忆"),
        Triple(TrainingType.DISTRACTION_FILTER, "在干扰中保持专注", "通过干扰过滤训练注意力控制")
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(trainingInfo) { (type, principle, description) ->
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
                        Text(type.label, style = MaterialTheme.typography.titleMedium)
                        AssistChip(
                            onClick = { },
                            label = { Text(type.targetAbility) }
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(principle, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { onStartGame(type) }, modifier = Modifier.align(Alignment.End)) {
                        Text("开始")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BattleTab(db: AppDatabase?, userId: String) {
    val enemies by remember(db, userId) {
        if (db != null) {
            EnemyRepository(db).getActiveEnemies(userId)
        } else {
            kotlinx.coroutines.flow.MutableStateFlow(emptyList())
        }
    }.collectAsState(initial = emptyList())

    var showDialog by remember { mutableStateOf(false) }
    var habitDescription by remember { mutableStateOf("") }
    var isCreating by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false; habitDescription = "" },
            title = { Text("创建敌人") },
            text = {
                Column {
                    Text(
                        "描述你想对抗的坏习惯：",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = habitDescription,
                        onValueChange = { habitDescription = it },
                        placeholder = { Text("例如：我总是熬夜刷短视频") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4,
                        enabled = !isCreating
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (db != null && habitDescription.isNotBlank()) {
                            isCreating = true
                            scope.launch {
                                val enemy = EnemyTemplates.matchTemplate(habitDescription, userId)
                                EnemyRepository(db).saveEnemy(enemy)
                                habitDescription = ""
                                showDialog = false
                                isCreating = false
                            }
                        }
                    },
                    enabled = habitDescription.isNotBlank() && !isCreating
                ) {
                    if (isCreating) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Text("生成敌人")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDialog = false; habitDescription = "" },
                    enabled = !isCreating
                ) {
                    Text("取消")
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (enemies.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "还没有敌人",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "点击右下角 + 创建你的第一个坏习惯敌人",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(enemies) { enemy ->
                    EnemyCard(enemy)
                }
            }
        }

        FloatingActionButton(
            onClick = { showDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Text("+")
        }
    }
}

@Composable
private fun EnemyCard(enemy: HabitEnemy) {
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
                    enemy.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                AssistChip(
                    onClick = { },
                    label = { Text(enemy.status.key) }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            val hpRatio = if (enemy.maxHp > 0) enemy.hp.toFloat() / enemy.maxHp else 0f
            LinearProgressIndicator(
                progress = { hpRatio },
                modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small),
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "HP: ${enemy.hp} / ${enemy.maxHp}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "弱点: " + enemy.weakness.take(2).joinToString(", "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun FocusTab() {
    var taskTitle by remember { mutableStateOf("") }
    var selectedDuration by remember { mutableIntStateOf(25) }
    var remainingSeconds by remember { mutableIntStateOf(25 * 60) }
    var isRunning by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }

    val durations = listOf(15, 25, 45, 60)

    LaunchedEffect(isRunning, isPaused) {
        if (isRunning && !isPaused) {
            while (isActive && remainingSeconds > 0) {
                delay(1000)
                remainingSeconds--
            }
            if (remainingSeconds == 0) {
                isRunning = false
                isPaused = false
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = taskTitle,
            onValueChange = { taskTitle = it },
            label = { Text("任务标题") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("选择时长（分钟）", style = MaterialTheme.typography.labelMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            durations.forEach { duration ->
                FilterChip(
                    selected = selectedDuration == duration,
                    onClick = {
                        if (!isRunning) {
                            selectedDuration = duration
                            remainingSeconds = duration * 60
                        }
                    },
                    label = { Text("$duration") }
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        val minutes = remainingSeconds / 60
        val seconds = remainingSeconds % 60
        val progress = if (selectedDuration > 0) {
            remainingSeconds.toFloat() / (selectedDuration * 60)
        } else 1f

        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.size(200.dp),
                strokeWidth = 8.dp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}",
                style = MaterialTheme.typography.headlineLarge
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!isRunning) {
                Button(onClick = {
                    remainingSeconds = selectedDuration * 60
                    isRunning = true
                    isPaused = false
                }) {
                    Text("开始")
                }
            } else {
                Button(onClick = {
                    isPaused = !isPaused
                }) {
                    Text(if (isPaused) "继续" else "暂停")
                }
                OutlinedButton(onClick = {
                    isRunning = false
                    isPaused = false
                    remainingSeconds = selectedDuration * 60
                }) {
                    Text("停止")
                }
            }
        }
    }
}
