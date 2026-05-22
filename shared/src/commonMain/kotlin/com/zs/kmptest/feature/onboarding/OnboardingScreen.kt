package com.zs.kmptest.feature.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.model.ai.CompanionPersonality
import com.zs.kmptest.model.user.GoalType
import com.zs.kmptest.model.user.GrowthSpaceType
import kotlinx.coroutines.flow.filter

@Composable
fun OnboardingScreen(
    db: AppDatabase,
    onComplete: (String) -> Unit
) {
    val viewModel = remember { OnboardingViewModel(db) }
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.state.filter { it.isCompleted }.collect { s ->
            s.userId?.let { onComplete(it) }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        StepIndicator(
            currentStep = state.step,
            totalSteps = 6,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            when (state.step) {
                0 -> WelcomeStep(onNext = { viewModel.nextStep() })
                1 -> GoalPickStep(
                    selectedGoals = state.selectedGoals,
                    onGoalsChange = { goals -> viewModel.updateState { it.copy(selectedGoals = goals) } },
                    onNext = { viewModel.nextStep() },
                    onPrevious = { viewModel.previousStep() }
                )
                2 -> GrowthSpaceStep(
                    selectedSpace = state.selectedSpace,
                    onSpaceChange = { space -> viewModel.updateState { it.copy(selectedSpace = space) } },
                    onNext = { viewModel.nextStep() },
                    onPrevious = { viewModel.previousStep() }
                )
                3 -> PersonalityStep(
                    selectedPersonality = state.selectedPersonality,
                    onPersonalityChange = { p -> viewModel.updateState { it.copy(selectedPersonality = p) } },
                    onNext = { viewModel.nextStep() },
                    onPrevious = { viewModel.previousStep() }
                )
                4 -> AiConfigStep(
                    baseUrl = state.aiBaseUrl,
                    apiKey = state.aiApiKey,
                    modelName = state.aiModelName,
                    onBaseUrlChange = { v -> viewModel.updateState { it.copy(aiBaseUrl = v) } },
                    onApiKeyChange = { v -> viewModel.updateState { it.copy(aiApiKey = v) } },
                    onModelNameChange = { v -> viewModel.updateState { it.copy(aiModelName = v) } },
                    onNext = { viewModel.nextStep() },
                    onSkip = { viewModel.nextStep() },
                    onPrevious = { viewModel.previousStep() }
                )
                5 -> FirstEnemyStep(
                    habitDescription = state.habitDescription,
                    onDescriptionChange = { v -> viewModel.updateState { it.copy(habitDescription = v) } },
                    onComplete = { viewModel.completeOnboarding() },
                    onPrevious = { viewModel.previousStep() }
                )
            }
        }
    }
}

@Composable
private fun StepIndicator(currentStep: Int, totalSteps: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until totalSteps) {
            val isActive = i == currentStep
            val isCompleted = i < currentStep
            Surface(
                modifier = Modifier.weight(1f).height(4.dp),
                color = when {
                    isActive -> MaterialTheme.colorScheme.primary
                    isCompleted -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    else -> MaterialTheme.colorScheme.outlineVariant
                },
                shape = MaterialTheme.shapes.extraSmall
            ) {}
        }
    }
}

@Composable
private fun WelcomeStep(onNext: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Noma / 诺玛",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "你的习惯对手，成长伙伴",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(48.dp))
        Button(onClick = onNext) {
            Text("开始")
        }
    }
}

@Composable
private fun GoalPickStep(
    selectedGoals: Set<GoalType>,
    onGoalsChange: (Set<GoalType>) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "选择你想提升的能力",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "至少选择一项",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(GoalType.entries) { goal ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = goal in selectedGoals,
                            onClick = {
                                val newGoals = if (goal in selectedGoals) {
                                    selectedGoals - goal
                                } else {
                                    selectedGoals + goal
                                }
                                onGoalsChange(newGoals)
                            },
                            role = Role.Checkbox
                        )
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = goal in selectedGoals,
                        onCheckedChange = { checked ->
                            val newGoals = if (checked) selectedGoals + goal else selectedGoals - goal
                            onGoalsChange(newGoals)
                        }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(goal.label, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        NavigationButtons(
            canNext = selectedGoals.isNotEmpty(),
            onNext = onNext,
            onPrevious = onPrevious
        )
    }
}

@Composable
private fun GrowthSpaceStep(
    selectedSpace: GrowthSpaceType,
    onSpaceChange: (GrowthSpaceType) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    val spaceEmojis = mapOf(
        GrowthSpaceType.GARDEN to "🌺",
        GrowthSpaceType.STUDY to "📚",
        GrowthSpaceType.CAMP to "⚔️",
        GrowthSpaceType.STAR_STATION to "🚀",
        GrowthSpaceType.MOUNTAIN_HUT to "⛰️",
        GrowthSpaceType.FUTURE_LAB to "🧪"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "选择你的成长空间",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GrowthSpaceType.entries.forEach { space ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = space == selectedSpace,
                            onClick = { onSpaceChange(space) },
                            role = Role.RadioButton
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (space == selectedSpace)
                            MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = spaceEmojis[space] ?: "",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(space.label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
        NavigationButtons(canNext = true, onNext = onNext, onPrevious = onPrevious)
    }
}

@Composable
private fun PersonalityStep(
    selectedPersonality: CompanionPersonality,
    onPersonalityChange: (CompanionPersonality) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    val personalityExamples = mapOf(
        CompanionPersonality.GENTLE to "“你已经很努力了，慢慢来”",
        CompanionPersonality.STRICT to "“设定目标，立即行动”",
        CompanionPersonality.HOT_BLOODED to "“加油！一起战胜它！”",
        CompanionPersonality.ANALYTICAL to "“查看数据，找到最佳行动点”",
        CompanionPersonality.HUMOROUS to "“别担心，我们边玩边赢”"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "选择伴侣性格",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CompanionPersonality.entries.forEach { personality ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = personality == selectedPersonality,
                            onClick = { onPersonalityChange(personality) },
                            role = Role.RadioButton
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (personality == selectedPersonality)
                            MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(personality.label, style = MaterialTheme.typography.bodyLarge)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            personalityExamples[personality] ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        NavigationButtons(canNext = true, onNext = onNext, onPrevious = onPrevious)
    }
}

@Composable
private fun AiConfigStep(
    baseUrl: String,
    apiKey: String,
    modelName: String,
    onBaseUrlChange: (String) -> Unit,
    onApiKeyChange: (String) -> Unit,
    onModelNameChange: (String) -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    onPrevious: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "配置 AI 服务",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "用于智能对话与分析，可稍后配置",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = baseUrl,
                onValueChange = onBaseUrlChange,
                label = { Text("Base URL") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = apiKey,
                onValueChange = onApiKeyChange,
                label = { Text("API Key") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = modelName,
                onValueChange = onModelNameChange,
                label = { Text("模型名称") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("gpt-3.5-turbo") }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = onPrevious) { Text("上一步") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onSkip) { Text("跳过") }
                Button(onClick = onNext) { Text("下一步") }
            }
        }
    }
}

@Composable
private fun FirstEnemyStep(
    habitDescription: String,
    onDescriptionChange: (String) -> Unit,
    onComplete: () -> Unit,
    onPrevious: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "创建你的第一个敌人",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "描述你想克服的习惯，会自动生成对应的敌人",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = habitDescription,
                onValueChange = onDescriptionChange,
                label = { Text("习惯描述") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5,
                placeholder = { Text("例：我经常熟夜刷短视频...") }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = onPrevious) { Text("上一步") }
            Button(onClick = onComplete) { Text("完成") }
        }
    }
}

@Composable
private fun NavigationButtons(
    canNext: Boolean,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        TextButton(onClick = onPrevious) { Text("上一步") }
        Button(onClick = onNext, enabled = canNext) { Text("下一步") }
    }
}
