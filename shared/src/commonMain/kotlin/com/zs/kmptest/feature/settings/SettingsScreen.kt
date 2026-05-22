package com.zs.kmptest.feature.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.model.ai.AiCompanionProfile
import com.zs.kmptest.model.ai.CompanionPersonality
import com.zs.kmptest.model.theme.ThemeStyle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.reflect.KClass
import androidx.lifecycle.viewmodel.CreationExtras

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    userId: String,
    db: AppDatabase
) {
    val viewModel: SettingsViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: KClass<T>, extras: CreationExtras): T {
                @Suppress("UNCHECKED_CAST")
                return SettingsViewModel(db) as T
            }
        }
    )

    val config by viewModel.config.collectAsState()
    val profile by viewModel.profile.collectAsState()
    val themeState by viewModel.themeState.collectAsState()
    val testResult by viewModel.testResult.collectAsState()

    LaunchedEffect(userId) {
        viewModel.load(userId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("设置") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("返回") }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            // Section 1: AI Connection
            item {
                SectionHeader("AI 连接")
            }
            item {
                OutlinedTextField(
                    value = config.baseUrl,
                    onValueChange = { viewModel.updateConfig { c -> c.copy(baseUrl = it) } },
                    label = { Text("Base URL") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
            item {
                OutlinedTextField(
                    value = config.apiKey,
                    onValueChange = { viewModel.updateConfig { c -> c.copy(apiKey = it) } },
                    label = { Text("API Key") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )
            }
            item {
                OutlinedTextField(
                    value = config.modelName,
                    onValueChange = { viewModel.updateConfig { c -> c.copy(modelName = it) } },
                    label = { Text("Model Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = { viewModel.testConnection() }) {
                        Text("测试连接")
                    }
                    Button(onClick = { viewModel.saveConfig() }) {
                        Text("保存")
                    }
                }
            }
            if (testResult != null) {
                item {
                    Text(
                        testResult!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (testResult == "连接成功！")
                            MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.error
                    )
                }
            }

            // Section 2: AI Personality
            item { SectionHeader("AI 人格") }
            item {
                Column(modifier = Modifier.selectableGroup()) {
                    CompanionPersonality.entries.forEach { personality ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                .selectable(
                                    selected = profile.personality == personality,
                                    onClick = {
                                        viewModel.updateProfile { it.copy(personality = personality) }
                                    },
                                    role = Role.RadioButton
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (profile.personality == personality)
                                    MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = profile.personality == personality,
                                    onClick = null
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(personality.label, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        personalityExample(personality),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 3: AI Permissions
            item { SectionHeader("AI 权限") }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("自适应布局")
                    Switch(
                        checked = profile.enableAdaptiveLayout,
                        onCheckedChange = {
                            viewModel.updateProfile { p -> p.copy(enableAdaptiveLayout = it) }
                        }
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("训练说明")
                    Switch(
                        checked = profile.enableTrainingExplanation,
                        onCheckedChange = {
                            viewModel.updateProfile { p -> p.copy(enableTrainingExplanation = it) }
                        }
                    )
                }
            }

            // Section 4: Theme Style
            item { SectionHeader("主题风格") }
            item {
                Column(modifier = Modifier.selectableGroup()) {
                    ThemeStyle.entries.forEach { style ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                .selectable(
                                    selected = themeState.activeStyle == style,
                                    onClick = { viewModel.updateThemeStyle(style) },
                                    role = Role.RadioButton
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (themeState.activeStyle == style)
                                    MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = themeState.activeStyle == style,
                                    onClick = null
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(style.label, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            // Section 5: Animation Intensity
            item { SectionHeader("动效强度") }
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("无")
                        Text("强度: ${themeState.animationIntensity}")
                        Text("强")
                    }
                    Slider(
                        value = themeState.animationIntensity.toFloat(),
                        onValueChange = { viewModel.updateAnimationIntensity(it.toInt()) },
                        valueRange = 0f..3f,
                        steps = 2
                    )
                }
            }

            // Section 6: Privacy & Data
            item { SectionHeader("隐私与数据") }
            item {
                OutlinedButton(onClick = { /* placeholder */ }, modifier = Modifier.fillMaxWidth()) {
                    Text("导出数据")
                }
            }
            item {
                OutlinedButton(onClick = { /* placeholder */ }, modifier = Modifier.fillMaxWidth()) {
                    Text("导入数据")
                }
            }
            item {
                OutlinedButton(
                    onClick = { /* placeholder */ },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("删除所有数据")
                }
            }

            // Bottom spacing
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp)
    )
}

private fun personalityExample(personality: CompanionPersonality): String = when (personality) {
    CompanionPersonality.GENTLE -> "今天也在慢慢变好，每一步都算数"
    CompanionPersonality.STRICT -> "数据不会说谎，继续保持执行力"
    CompanionPersonality.HOT_BLOODED -> "今天的战斗很精彩，明天继续出击！"
    CompanionPersonality.ANALYTICAL -> "少情绪化表达，多数据洞察"
    CompanionPersonality.HUMOROUS -> "又一天安全度过，给自己鼓个掌吧"
}
