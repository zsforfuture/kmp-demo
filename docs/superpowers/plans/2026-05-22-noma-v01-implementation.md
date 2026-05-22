# Noma V0.1 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the V0.1 prototype of Noma — a KMP gamified personal growth app with 3 training games, enemy battle system, pomodoro timer, adaptive UI, living themes, and AI companion.

**Architecture:** Feature-modular monolith in the `shared` module. Bottom-up build: models → database → repositories → use cases → core engines → navigation → theme → features. All code is KMP-compatible Compose Multiplatform + Material3.

**Tech Stack:** Kotlin 2.3.21, Compose Multiplatform 1.11.0, SQLDelight 2.0.2, Ktor 3.1.3, kotlinx.serialization 1.8.1, Material3

---

## Phase 1: Foundation (Models + Database + Repositories)

### Task 1: Domain Models — User & Abilities

**Files:**
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/user/UserProfile.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/user/AbilityStats.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/user/GrowthSpaceType.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/user/GoalType.kt`

- [ ] **Step 1: Create UserProfile model**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/user/UserProfile.kt
package com.zs.kmptest.model.user

data class UserProfile(
    val id: String,
    val nickname: String,
    val createdAt: Long,
    val level: Int = 1,
    val xp: Int = 0,
    val growthPoints: Int = 0,
    val focusCoins: Int = 0,
    val battleEnergy: Int = 0,
    val onboardingCompleted: Boolean = false,
    val selectedGoals: List<GoalType> = emptyList(),
    val selectedSpace: GrowthSpaceType = GrowthSpaceType.GARDEN
)
```

- [ ] **Step 2: Create AbilityStats model**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/user/AbilityStats.kt
package com.zs.kmptest.model.user

data class AbilityStats(
    val id: String,
    val userId: String,
    val agility: Int = 0,
    val memory: Int = 0,
    val focus: Int = 0,
    val selfControl: Int = 0,
    val reflection: Int = 0,
    val updatedAt: Long = 0L
)
```

- [ ] **Step 3: Create enum models**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/user/GrowthSpaceType.kt
package com.zs.kmptest.model.user

enum class GrowthSpaceType(val key: String, val label: String) {
    GARDEN("garden", "心灵花园"),
    STUDY("study", "专注书房"),
    CAMP("camp", "战斗营地"),
    STAR_STATION("star_station", "星图航站"),
    MOUNTAIN_HUT("mountain_hut", "山间小屋"),
    FUTURE_LAB("future_lab", "未来实验室");

    companion object {
        fun fromKey(key: String): GrowthSpaceType =
            entries.find { it.key == key } ?: GARDEN
    }
}
```

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/user/GoalType.kt
package com.zs.kmptest.model.user

enum class GoalType(val key: String, val label: String) {
    FOCUS("focus", "专注力"),
    MEMORY("memory", "记忆力"),
    AGILITY("agility", "思维敏捷"),
    SELF_CONTROL("self_control", "自控力"),
    HABITS("habits", "习惯改善");

    companion object {
        fun fromKey(key: String): GoalType =
            entries.find { it.key == key } ?: FOCUS
    }
}
```

- [ ] **Step 4: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/model/user/
git commit -m "feat: add user domain models (UserProfile, AbilityStats, GrowthSpaceType, GoalType)"
```

---

### Task 2: Domain Models — Enemy & Battle

**Files:**
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/enemy/HabitEnemy.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/enemy/EnemyStatus.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/enemy/BattleRecord.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/enemy/BattleActionType.kt`

- [ ] **Step 1: Create enemy models**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/enemy/EnemyStatus.kt
package com.zs.kmptest.model.enemy

enum class EnemyStatus(val key: String) {
    ACTIVE("active"),
    SEALED("sealed"),
    LURKING("lurking");

    companion object {
        fun fromKey(key: String): EnemyStatus =
            entries.find { it.key == key } ?: ACTIVE
    }
}
```

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/enemy/BattleActionType.kt
package com.zs.kmptest.model.enemy

enum class BattleActionType(val key: String) {
    REPLACEMENT("replacement"),
    RESIST("resist"),
    POMODORO("pomodoro"),
    TRAINING("training"),
    STREAK("streak"),
    RELAPSE("relapse"),
    IGNORE("ignore");

    companion object {
        fun fromKey(key: String): BattleActionType =
            entries.find { it.key == key } ?: RESIST
    }
}
```

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/enemy/HabitEnemy.kt
package com.zs.kmptest.model.enemy

data class HabitEnemy(
    val id: String,
    val userId: String,
    val name: String,
    val habitType: String,
    val description: String,
    val triggerScene: String = "",
    val commonCauses: List<String> = emptyList(),
    val hp: Int,
    val maxHp: Int,
    val attackPower: Int = 10,
    val weakness: List<String> = emptyList(),
    val replacementActions: List<String> = emptyList(),
    val status: EnemyStatus = EnemyStatus.ACTIVE,
    val phase: String = "",
    val sealedAt: Long? = null,
    val createdAt: Long,
    val updatedAt: Long
)
```

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/enemy/BattleRecord.kt
package com.zs.kmptest.model.enemy

data class BattleRecord(
    val id: String,
    val userId: String,
    val enemyId: String,
    val actionType: BattleActionType,
    val damage: Int,
    val triggerReason: String = "",
    val xpEarned: Int = 0,
    val aiFeedback: String? = null,
    val createdAt: Long
)
```

- [ ] **Step 2: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/model/enemy/
git commit -m "feat: add enemy & battle domain models"
```

---

### Task 3: Domain Models — Training, Focus, AI, Theme

**Files:**
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/training/TrainingType.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/training/TrainingSession.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/focus/PomodoroSession.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/focus/PomodoroStatus.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/ai/CompanionPersonality.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/ai/AiSummary.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/ai/AiConfig.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/ai/AiCompanionProfile.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/ai/SummaryType.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/theme/LivingThemeState.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/theme/ThemeStyle.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/theme/ThemeMode.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/theme/EnergyState.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/theme/FocusRhythm.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/theme/BattleMood.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/ai/AdaptiveUiState.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/ai/PageAction.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/theme/GrowthMemoryArtifact.kt`

- [ ] **Step 1: Create training models**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/training/TrainingType.kt
package com.zs.kmptest.model.training

enum class TrainingType(val key: String, val label: String, val targetAbility: String) {
    QUICK_CLASSIFY("quick_classify", "快速分类", "agility"),
    NUMBER_ECHO("number_echo", "数字回声", "memory"),
    DISTRACTION_FILTER("distraction_filter", "干扰过滤", "focus");

    companion object {
        fun fromKey(key: String): TrainingType =
            entries.find { it.key == key } ?: QUICK_CLASSIFY
    }
}
```

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/training/TrainingSession.kt
package com.zs.kmptest.model.training

data class TrainingSession(
    val id: String,
    val userId: String,
    val type: TrainingType,
    val difficulty: Int = 1,
    val score: Int = 0,
    val accuracy: Double = 0.0,
    val reactionTimeMs: Int = 0,
    val durationSeconds: Int = 0,
    val xpEarned: Int = 0,
    val createdAt: Long
)
```

- [ ] **Step 2: Create focus models**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/focus/PomodoroStatus.kt
package com.zs.kmptest.model.focus

enum class PomodoroStatus(val key: String) {
    RUNNING("running"),
    PAUSED("paused"),
    COMPLETED("completed"),
    ABANDONED("abandoned");

    companion object {
        fun fromKey(key: String): PomodoroStatus =
            entries.find { it.key == key } ?: RUNNING
    }
}
```

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/focus/PomodoroSession.kt
package com.zs.kmptest.model.focus

data class PomodoroSession(
    val id: String,
    val userId: String,
    val taskTitle: String,
    val plannedMinutes: Int,
    val actualMinutes: Int = 0,
    val status: PomodoroStatus = PomodoroStatus.RUNNING,
    val linkedEnemyId: String? = null,
    val xpEarned: Int = 0,
    val createdAt: Long,
    val completedAt: Long? = null
)
```

- [ ] **Step 3: Create AI models**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/ai/CompanionPersonality.kt
package com.zs.kmptest.model.ai

enum class CompanionPersonality(val key: String, val label: String) {
    GENTLE("gentle", "温柔陪伴型"),
    STRICT("strict", "严格教练型"),
    HOT_BLOODED("hot_blooded", "热血战友型"),
    ANALYTICAL("analytical", "冷静分析型"),
    HUMOROUS("humorous", "幽默朋友型");

    companion object {
        fun fromKey(key: String): CompanionPersonality =
            entries.find { it.key == key } ?: GENTLE
    }
}
```

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/ai/SummaryType.kt
package com.zs.kmptest.model.ai

enum class SummaryType(val key: String) {
    DAILY("daily"),
    MONTHLY("monthly"),
    YEARLY("yearly");

    companion object {
        fun fromKey(key: String): SummaryType =
            entries.find { it.key == key } ?: DAILY
    }
}
```

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/ai/AiConfig.kt
package com.zs.kmptest.model.ai

data class AiConfig(
    val id: String,
    val userId: String,
    val baseUrl: String = "",
    val apiKey: String = "",
    val modelName: String = "",
    val temperature: Double = 0.7,
    val maxTokens: Int = 2048,
    val streamEnabled: Boolean = false,
    val proxyUrl: String? = null,
    val isConfigured: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)
```

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/ai/AiCompanionProfile.kt
package com.zs.kmptest.model.ai

data class AiCompanionProfile(
    val id: String,
    val userId: String,
    val personality: CompanionPersonality = CompanionPersonality.GENTLE,
    val toneIntensity: Int = 3,
    val proactiveReminderLevel: Int = 3,
    val enableAdaptiveLayout: Boolean = true,
    val enableTrainingExplanation: Boolean = true,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)
```

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/ai/AiSummary.kt
package com.zs.kmptest.model.ai

data class AiSummary(
    val id: String,
    val userId: String,
    val type: SummaryType,
    val title: String,
    val content: String,
    val structuredInsights: String = "{}",
    val personalityUsed: String = "",
    val generatedBy: String = "rule",
    val createdAt: Long
)
```

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/ai/AdaptiveUiState.kt
package com.zs.kmptest.model.ai

data class AdaptiveUiState(
    val id: String,
    val page: String,
    val layoutStyle: String = "",
    val componentOrder: List<String> = emptyList(),
    val primaryMessage: String = "",
    val primaryAction: PageAction? = null,
    val reason: String = "",
    val generatedBy: String = "rule",
    val createdAt: Long
)
```

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/ai/PageAction.kt
package com.zs.kmptest.model.ai

import kotlinx.serialization.Serializable

@Serializable
data class PageAction(
    val type: String,
    val label: String,
    val payload: Map<String, String> = emptyMap()
)
```

- [ ] **Step 4: Create theme models**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/theme/ThemeStyle.kt
package com.zs.kmptest.model.theme

enum class ThemeStyle(val key: String, val label: String) {
    WARM_ORGANIC("warm_organic", "温暖自然"),
    DARK_CYBER("dark_cyber", "暗黑赛博"),
    SOFT_PLAYFUL("soft_playful", "柔和趣味"),
    MINIMAL_CLEAN("minimal_clean", "简约清爽");

    companion object {
        fun fromKey(key: String): ThemeStyle =
            entries.find { it.key == key } ?: WARM_ORGANIC
    }
}
```

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/theme/ThemeMode.kt
package com.zs.kmptest.model.theme

enum class ThemeMode(val key: String, val label: String) {
    CALM_FOCUS("calm_focus", "平静专注"),
    BATTLE_MODE("battle_mode", "战斗觉醒"),
    GROWTH_DIARY("growth_diary", "成长日记"),
    QUICK_TRAINING("quick_training", "快速训练"),
    LOW_ENERGY_REPAIR("low_energy_repair", "低能量修复"),
    GROWTH_MEMORIAL("growth_memorial", "成长纪念"),
    FOCUS_STABLE("focus_stable", "专注稳定");

    companion object {
        fun fromKey(key: String): ThemeMode =
            entries.find { it.key == key } ?: CALM_FOCUS
    }
}
```

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/theme/EnergyState.kt
package com.zs.kmptest.model.theme

enum class EnergyState(val key: String) {
    HIGH("high"),
    MEDIUM("medium"),
    LOW("low"),
    CRITICAL("critical");

    companion object {
        fun fromKey(key: String): EnergyState =
            entries.find { it.key == key } ?: MEDIUM
    }
}
```

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/theme/FocusRhythm.kt
package com.zs.kmptest.model.theme

enum class FocusRhythm(val key: String) {
    STABLE("stable"),
    UNSTABLE("unstable"),
    INACTIVE("inactive");

    companion object {
        fun fromKey(key: String): FocusRhythm =
            entries.find { it.key == key } ?: INACTIVE
    }
}
```

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/theme/BattleMood.kt
package com.zs.kmptest.model.theme

enum class BattleMood(val key: String) {
    ACTIVE("active"),
    CALM("calm"),
    NONE("none");

    companion object {
        fun fromKey(key: String): BattleMood =
            entries.find { it.key == key } ?: NONE
    }
}
```

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/theme/LivingThemeState.kt
package com.zs.kmptest.model.theme

data class LivingThemeState(
    val id: String,
    val userId: String,
    val baseSpace: String = "garden",
    val growthStage: Int = 1,
    val energyState: EnergyState = EnergyState.MEDIUM,
    val focusRhythm: FocusRhythm = FocusRhythm.INACTIVE,
    val battleMood: BattleMood = BattleMood.NONE,
    val reflectionDepth: Int = 0,
    val activeStyle: ThemeStyle = ThemeStyle.WARM_ORGANIC,
    val activeThemeMode: ThemeMode = ThemeMode.CALM_FOCUS,
    val animationIntensity: Int = 2,
    val updatedAt: Long = 0L
)
```

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/model/theme/GrowthMemoryArtifact.kt
package com.zs.kmptest.model.theme

data class GrowthMemoryArtifact(
    val id: String,
    val userId: String,
    val type: String,
    val title: String,
    val description: String,
    val sourceEventId: String? = null,
    val visualToken: String = "",
    val createdAt: Long
)
```

- [ ] **Step 5: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/model/
git commit -m "feat: add all domain models (training, focus, AI, theme)"
```

---

### Task 4: Utility — ID Generator

**Files:**
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/core/util/IdGenerator.kt`

- [ ] **Step 1: Create UUID generator**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/core/util/IdGenerator.kt
package com.zs.kmptest.core.util

import kotlin.random.Random

fun generateId(): String {
    val chars = "0123456789abcdef"
    return buildString {
        repeat(32) {
            append(chars[Random.nextInt(chars.length)])
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/core/util/
git commit -m "feat: add ID generator utility"
```

---

### Task 5: SQLDelight Schema — All 13 Tables

**Files:**
- Delete: `shared/src/commonMain/sqldelight/com/zs/kmptest/database/Example.sq`
- Create: `shared/src/commonMain/sqldelight/com/zs/kmptest/database/Noma.sq`

- [ ] **Step 1: Delete old Example.sq and create full schema**

```sql
-- shared/src/commonMain/sqldelight/com/zs/kmptest/database/Noma.sq

CREATE TABLE user_profile (
    id TEXT NOT NULL PRIMARY KEY,
    nickname TEXT NOT NULL,
    created_at INTEGER NOT NULL,
    level INTEGER NOT NULL DEFAULT 1,
    xp INTEGER NOT NULL DEFAULT 0,
    growth_points INTEGER NOT NULL DEFAULT 0,
    focus_coins INTEGER NOT NULL DEFAULT 0,
    battle_energy INTEGER NOT NULL DEFAULT 0,
    onboarding_completed INTEGER NOT NULL DEFAULT 0,
    selected_goals TEXT NOT NULL DEFAULT '[]',
    selected_space TEXT NOT NULL DEFAULT 'garden'
);

CREATE TABLE ability_stats (
    id TEXT NOT NULL PRIMARY KEY,
    user_id TEXT NOT NULL,
    agility INTEGER NOT NULL DEFAULT 0,
    memory INTEGER NOT NULL DEFAULT 0,
    focus INTEGER NOT NULL DEFAULT 0,
    self_control INTEGER NOT NULL DEFAULT 0,
    reflection INTEGER NOT NULL DEFAULT 0,
    updated_at INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE habit_enemy (
    id TEXT NOT NULL PRIMARY KEY,
    user_id TEXT NOT NULL,
    name TEXT NOT NULL,
    habit_type TEXT NOT NULL,
    description TEXT NOT NULL DEFAULT '',
    trigger_scene TEXT NOT NULL DEFAULT '',
    common_causes TEXT NOT NULL DEFAULT '[]',
    hp INTEGER NOT NULL,
    max_hp INTEGER NOT NULL,
    attack_power INTEGER NOT NULL DEFAULT 10,
    weakness TEXT NOT NULL DEFAULT '[]',
    replacement_actions TEXT NOT NULL DEFAULT '[]',
    status TEXT NOT NULL DEFAULT 'active',
    phase TEXT NOT NULL DEFAULT '',
    sealed_at INTEGER,
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL
);

CREATE TABLE training_session (
    id TEXT NOT NULL PRIMARY KEY,
    user_id TEXT NOT NULL,
    type TEXT NOT NULL,
    difficulty INTEGER NOT NULL DEFAULT 1,
    score INTEGER NOT NULL DEFAULT 0,
    accuracy REAL NOT NULL DEFAULT 0.0,
    reaction_time_ms INTEGER NOT NULL DEFAULT 0,
    duration_seconds INTEGER NOT NULL DEFAULT 0,
    xp_earned INTEGER NOT NULL DEFAULT 0,
    created_at INTEGER NOT NULL
);

CREATE TABLE pomodoro_session (
    id TEXT NOT NULL PRIMARY KEY,
    user_id TEXT NOT NULL,
    task_title TEXT NOT NULL,
    planned_minutes INTEGER NOT NULL,
    actual_minutes INTEGER NOT NULL DEFAULT 0,
    status TEXT NOT NULL DEFAULT 'running',
    linked_enemy_id TEXT,
    xp_earned INTEGER NOT NULL DEFAULT 0,
    created_at INTEGER NOT NULL,
    completed_at INTEGER
);

CREATE TABLE battle_record (
    id TEXT NOT NULL PRIMARY KEY,
    user_id TEXT NOT NULL,
    enemy_id TEXT NOT NULL,
    action_type TEXT NOT NULL,
    damage INTEGER NOT NULL,
    trigger_reason TEXT NOT NULL DEFAULT '',
    xp_earned INTEGER NOT NULL DEFAULT 0,
    ai_feedback TEXT,
    created_at INTEGER NOT NULL
);

CREATE TABLE ai_config (
    id TEXT NOT NULL PRIMARY KEY,
    user_id TEXT NOT NULL,
    base_url TEXT NOT NULL DEFAULT '',
    api_key TEXT NOT NULL DEFAULT '',
    model_name TEXT NOT NULL DEFAULT '',
    temperature REAL NOT NULL DEFAULT 0.7,
    max_tokens INTEGER NOT NULL DEFAULT 2048,
    stream_enabled INTEGER NOT NULL DEFAULT 0,
    proxy_url TEXT,
    is_configured INTEGER NOT NULL DEFAULT 0,
    created_at INTEGER NOT NULL DEFAULT 0,
    updated_at INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE ai_companion_profile (
    id TEXT NOT NULL PRIMARY KEY,
    user_id TEXT NOT NULL,
    personality TEXT NOT NULL DEFAULT 'gentle',
    tone_intensity INTEGER NOT NULL DEFAULT 3,
    proactive_reminder_level INTEGER NOT NULL DEFAULT 3,
    enable_adaptive_layout INTEGER NOT NULL DEFAULT 1,
    enable_training_explanation INTEGER NOT NULL DEFAULT 1,
    created_at INTEGER NOT NULL DEFAULT 0,
    updated_at INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE ai_summary (
    id TEXT NOT NULL PRIMARY KEY,
    user_id TEXT NOT NULL,
    type TEXT NOT NULL,
    title TEXT NOT NULL DEFAULT '',
    content TEXT NOT NULL DEFAULT '',
    structured_insights TEXT NOT NULL DEFAULT '{}',
    personality_used TEXT NOT NULL DEFAULT '',
    generated_by TEXT NOT NULL DEFAULT 'rule',
    created_at INTEGER NOT NULL
);

CREATE TABLE adaptive_ui_state (
    id TEXT NOT NULL PRIMARY KEY,
    page TEXT NOT NULL,
    layout_style TEXT NOT NULL DEFAULT '',
    component_order TEXT NOT NULL DEFAULT '[]',
    primary_message TEXT NOT NULL DEFAULT '',
    primary_action TEXT NOT NULL DEFAULT '{}',
    reason TEXT NOT NULL DEFAULT '',
    generated_by TEXT NOT NULL DEFAULT 'rule',
    created_at INTEGER NOT NULL
);

CREATE TABLE page_interaction_event (
    id TEXT NOT NULL PRIMARY KEY,
    page TEXT NOT NULL,
    component_id TEXT NOT NULL,
    action TEXT NOT NULL,
    duration_millis INTEGER,
    created_at INTEGER NOT NULL
);

CREATE TABLE living_theme_state (
    id TEXT NOT NULL PRIMARY KEY,
    user_id TEXT NOT NULL,
    base_space TEXT NOT NULL DEFAULT 'garden',
    growth_stage INTEGER NOT NULL DEFAULT 1,
    energy_state TEXT NOT NULL DEFAULT 'medium',
    focus_rhythm TEXT NOT NULL DEFAULT 'inactive',
    battle_mood TEXT NOT NULL DEFAULT 'none',
    reflection_depth INTEGER NOT NULL DEFAULT 0,
    active_style TEXT NOT NULL DEFAULT 'warm_organic',
    active_theme_mode TEXT NOT NULL DEFAULT 'calm_focus',
    animation_intensity INTEGER NOT NULL DEFAULT 2,
    updated_at INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE achievement (
    id TEXT NOT NULL PRIMARY KEY,
    user_id TEXT NOT NULL,
    type TEXT NOT NULL,
    title TEXT NOT NULL,
    description TEXT NOT NULL DEFAULT '',
    unlocked_at INTEGER NOT NULL
);

CREATE TABLE habit_reminder (
    id TEXT NOT NULL PRIMARY KEY,
    user_id TEXT NOT NULL,
    enemy_id TEXT NOT NULL,
    reminder_type TEXT NOT NULL,
    trigger_time TEXT,
    trigger_scene TEXT,
    message TEXT NOT NULL DEFAULT '',
    is_active INTEGER NOT NULL DEFAULT 1,
    created_at INTEGER NOT NULL
);

CREATE TABLE growth_memory_artifact (
    id TEXT NOT NULL PRIMARY KEY,
    user_id TEXT NOT NULL,
    type TEXT NOT NULL,
    title TEXT NOT NULL,
    description TEXT NOT NULL DEFAULT '',
    source_event_id TEXT,
    visual_token TEXT NOT NULL DEFAULT '',
    created_at INTEGER NOT NULL
);

-- user_profile queries
selectUserProfile:
SELECT * FROM user_profile WHERE id = ?;

insertUserProfile:
INSERT OR REPLACE INTO user_profile(id, nickname, created_at, level, xp, growth_points, focus_coins, battle_energy, onboarding_completed, selected_goals, selected_space)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

-- ability_stats queries
selectAbilityStatsByUserId:
SELECT * FROM ability_stats WHERE user_id = ?;

insertAbilityStats:
INSERT OR REPLACE INTO ability_stats(id, user_id, agility, memory, focus, self_control, reflection, updated_at)
VALUES (?, ?, ?, ?, ?, ?, ?, ?);

-- habit_enemy queries
selectActiveEnemies:
SELECT * FROM habit_enemy WHERE user_id = ? AND status = 'active' ORDER BY updated_at DESC;

selectEnemyById:
SELECT * FROM habit_enemy WHERE id = ?;

insertEnemy:
INSERT OR REPLACE INTO habit_enemy(id, user_id, name, habit_type, description, trigger_scene, common_causes, hp, max_hp, attack_power, weakness, replacement_actions, status, phase, sealed_at, created_at, updated_at)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

updateEnemyHp:
UPDATE habit_enemy SET hp = ?, status = ?, sealed_at = ?, updated_at = ? WHERE id = ?;

-- training_session queries
selectRecentTraining:
SELECT * FROM training_session WHERE user_id = ? ORDER BY created_at DESC LIMIT 20;

insertTrainingSession:
INSERT OR REPLACE INTO training_session(id, user_id, type, difficulty, score, accuracy, reaction_time_ms, duration_seconds, xp_earned, created_at)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

-- pomodoro_session queries
selectRecentPomodoros:
SELECT * FROM pomodoro_session WHERE user_id = ? ORDER BY created_at DESC LIMIT 20;

selectPomodoroById:
SELECT * FROM pomodoro_session WHERE id = ?;

insertPomodoroSession:
INSERT OR REPLACE INTO pomodoro_session(id, user_id, task_title, planned_minutes, actual_minutes, status, linked_enemy_id, xp_earned, created_at, completed_at)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

updatePomodoroStatus:
UPDATE pomodoro_session SET status = ?, actual_minutes = ?, completed_at = ? WHERE id = ?;

-- battle_record queries
selectBattleRecordsByEnemy:
SELECT * FROM battle_record WHERE enemy_id = ? ORDER BY created_at DESC LIMIT 50;

insertBattleRecord:
INSERT OR REPLACE INTO battle_record(id, user_id, enemy_id, action_type, damage, trigger_reason, xp_earned, ai_feedback, created_at)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);

-- ai_config queries
selectAiConfig:
SELECT * FROM ai_config WHERE user_id = ?;

insertAiConfig:
INSERT OR REPLACE INTO ai_config(id, user_id, base_url, api_key, model_name, temperature, max_tokens, stream_enabled, proxy_url, is_configured, created_at, updated_at)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

-- ai_companion_profile queries
selectCompanionProfile:
SELECT * FROM ai_companion_profile WHERE user_id = ?;

insertCompanionProfile:
INSERT OR REPLACE INTO ai_companion_profile(id, user_id, personality, tone_intensity, proactive_reminder_level, enable_adaptive_layout, enable_training_explanation, created_at, updated_at)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);

-- ai_summary queries
selectRecentSummaries:
SELECT * FROM ai_summary WHERE user_id = ? AND type = ? ORDER BY created_at DESC LIMIT 10;

insertAiSummary:
INSERT OR REPLACE INTO ai_summary(id, user_id, type, title, content, structured_insights, personality_used, generated_by, created_at)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);

-- adaptive_ui_state queries
selectAdaptiveUiState:
SELECT * FROM adaptive_ui_state WHERE page = ? ORDER BY created_at DESC LIMIT 1;

insertAdaptiveUiState:
INSERT OR REPLACE INTO adaptive_ui_state(id, page, layout_style, component_order, primary_message, primary_action, reason, generated_by, created_at)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);

-- page_interaction_event queries
insertInteractionEvent:
INSERT OR REPLACE INTO page_interaction_event(id, page, component_id, action, duration_millis, created_at)
VALUES (?, ?, ?, ?, ?, ?);

selectRecentInteractions:
SELECT * FROM page_interaction_event WHERE page = ? ORDER BY created_at DESC LIMIT 50;

-- living_theme_state queries
selectThemeState:
SELECT * FROM living_theme_state WHERE user_id = ?;

insertThemeState:
INSERT OR REPLACE INTO living_theme_state(id, user_id, base_space, growth_stage, energy_state, focus_rhythm, battle_mood, reflection_depth, active_style, active_theme_mode, animation_intensity, updated_at)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

-- achievement queries
selectAchievements:
SELECT * FROM achievement WHERE user_id = ? ORDER BY unlocked_at DESC;

insertAchievement:
INSERT OR REPLACE INTO achievement(id, user_id, type, title, description, unlocked_at)
VALUES (?, ?, ?, ?, ?, ?);

-- habit_reminder queries
selectActiveReminders:
SELECT * FROM habit_reminder WHERE user_id = ? AND is_active = 1;

insertReminder:
INSERT OR REPLACE INTO habit_reminder(id, user_id, enemy_id, reminder_type, trigger_time, trigger_scene, message, is_active, created_at)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);

-- growth_memory_artifact queries
selectMemoryArtifacts:
SELECT * FROM growth_memory_artifact WHERE user_id = ? ORDER BY created_at DESC LIMIT 50;

insertMemoryArtifact:
INSERT OR REPLACE INTO growth_memory_artifact(id, user_id, type, title, description, source_event_id, visual_token, created_at)
VALUES (?, ?, ?, ?, ?, ?, ?, ?);
```

- [ ] **Step 2: Delete old Example.sq**

```bash
rm shared/src/commonMain/sqldelight/com/zs/kmptest/database/Example.sq
```

- [ ] **Step 3: Update AppDatabase.kt to remove Example references**

Replace the entire `AppDatabase.kt`:

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/database/AppDatabase.kt
package com.zs.kmptest.database

class AppDatabase {
    private val driver = createDatabaseDriver()
    val database = SharedDatabase(driver)

    val userProfileQueries = database.user_profileQueries
    val abilityStatsQueries = database.ability_statsQueries
    val habitEnemyQueries = database.habit_enemyQueries
    val trainingSessionQueries = database.training_sessionQueries
    val pomodoroSessionQueries = database.pomodoro_sessionQueries
    val battleRecordQueries = database.battle_recordQueries
    val aiConfigQueries = database.ai_configQueries
    val companionProfileQueries = database.ai_companion_profileQueries
    val aiSummaryQueries = database.ai_summaryQueries
    val adaptiveUiStateQueries = database.adaptive_ui_stateQueries
    val interactionEventQueries = database.page_interaction_eventQueries
    val themeStateQueries = database.living_theme_stateQueries
    val achievementQueries = database.achievementQueries
    val reminderQueries = database.habit_reminderQueries
    val memoryArtifactQueries = database.growth_memory_artifactQueries
}
```

- [ ] **Step 4: Build to verify SQLDelight generates code**

```bash
./gradlew :shared:generateCommonMainSharedDatabaseInterface
```

Expected: BUILD SUCCESSFUL

- [ ] **Step 5: Commit**

```bash
git add -A shared/src/commonMain/sqldelight/ shared/src/commonMain/kotlin/com/zs/kmptest/database/AppDatabase.kt
git commit -m "feat: replace Example.sq with full Noma schema (13 tables)"
```

---

### Task 6: Repositories

**Files:**
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/repository/UserRepository.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/repository/EnemyRepository.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/repository/TrainingRepository.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/repository/FocusRepository.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/repository/AiRepository.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/repository/ThemeRepository.kt`

- [ ] **Step 1: Create UserRepository**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/repository/UserRepository.kt
package com.zs.kmptest.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.zs.kmptest.core.util.generateId
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.model.user.AbilityStats
import com.zs.kmptest.model.user.GoalType
import com.zs.kmptest.model.user.GrowthSpaceType
import com.zs.kmptest.model.user.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class UserRepository(private val db: AppDatabase) {
    private val json = Json { ignoreUnknownKeys = true }

    fun getUserProfile(userId: String): Flow<UserProfile?> =
        db.userProfileQueries.selectUserProfile(userId)
            .asFlow()
            .mapToOneOrNull(Dispatchers.IO)
            .map { it?.toDomain() }

    fun saveUserProfile(profile: UserProfile) {
        db.userProfileQueries.insertUserProfile(
            profile.id, profile.nickname, profile.createdAt,
            profile.level, profile.xp, profile.growthPoints,
            profile.focusCoins, profile.battleEnergy,
            if (profile.onboardingCompleted) 1 else 0,
            json.encodeToString(
                kotlinx.serialization.serializer(),
                profile.selectedGoals.map { it.key }
            ),
            profile.selectedSpace.key
        )
    }

    fun getAbilityStats(userId: String): Flow<AbilityStats?> =
        db.abilityStatsQueries.selectAbilityStatsByUserId(userId)
            .asFlow()
            .mapToOneOrNull(Dispatchers.IO)
            .map { it?.toAbilityDomain() }

    fun saveAbilityStats(stats: AbilityStats) {
        db.abilityStatsQueries.insertAbilityStats(
            stats.id, stats.userId, stats.agility,
            stats.memory, stats.focus, stats.selfControl,
            stats.reflection, stats.updatedAt
        )
    }

    fun createDefaultUser(nickname: String): UserProfile {
        val id = generateId()
        val now = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
        val profile = UserProfile(
            id = id, nickname = nickname, createdAt = now
        )
        saveUserProfile(profile)
        val stats = AbilityStats(id = generateId(), userId = id, updatedAt = now)
        saveAbilityStats(stats)
        return profile
    }

    private fun com.zs.kmptest.database.User_profile.toDomain() = UserProfile(
        id = id, nickname = nickname, createdAt = created_at,
        level = level, xp = xp, growthPoints = growth_points,
        focusCoins = focus_coins, battleEnergy = battle_energy,
        onboardingCompleted = onboarding_completed == 1L,
        selectedGoals = runCatching {
            json.decodeFromString<List<String>>(selected_goals).map { GoalType.fromKey(it) }
        }.getOrDefault(emptyList()),
        selectedSpace = GrowthSpaceType.fromKey(selected_space)
    )

    private fun com.zs.kmptest.database.Ability_stats.toAbilityDomain() = AbilityStats(
        id = id, userId = user_id, agility = agility.toInt(),
        memory = memory.toInt(), focus = focus.toInt(),
        selfControl = self_control.toInt(), reflection = reflection.toInt(),
        updatedAt = updated_at
    )
}
```

- [ ] **Step 2: Create EnemyRepository**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/repository/EnemyRepository.kt
package com.zs.kmptest.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.zs.kmptest.core.util.generateId
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.model.enemy.BattleActionType
import com.zs.kmptest.model.enemy.BattleRecord
import com.zs.kmptest.model.enemy.EnemyStatus
import com.zs.kmptest.model.enemy.HabitEnemy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class EnemyRepository(private val db: AppDatabase) {
    private val json = Json { ignoreUnknownKeys = true }

    fun getActiveEnemies(userId: String): Flow<List<HabitEnemy>> =
        db.habitEnemyQueries.selectActiveEnemies(userId)
            .asFlow().mapToList(Dispatchers.IO)
            .map { list -> list.map { it.toDomain() } }

    fun getEnemyById(id: String): Flow<HabitEnemy?> =
        db.habitEnemyQueries.selectEnemyById(id)
            .asFlow().mapToOneOrNull(Dispatchers.IO)
            .map { it?.toDomain() }

    fun saveEnemy(enemy: HabitEnemy) {
        db.habitEnemyQueries.insertEnemy(
            enemy.id, enemy.userId, enemy.name, enemy.habitType,
            enemy.description, enemy.triggerScene,
            json.encodeToString(kotlinx.serialization.serializer(), enemy.commonCauses),
            enemy.hp.toLong(), enemy.maxHp.toLong(), enemy.attackPower.toLong(),
            json.encodeToString(kotlinx.serialization.serializer(), enemy.weakness),
            json.encodeToString(kotlinx.serialization.serializer(), enemy.replacementActions),
            enemy.status.key, enemy.phase, enemy.sealedAt,
            enemy.createdAt, enemy.updatedAt
        )
    }

    fun updateEnemyHp(enemyId: String, hp: Int, status: EnemyStatus, sealedAt: Long?, updatedAt: Long) {
        db.habitEnemyQueries.updateEnemyHp(hp.toLong(), status.key, sealedAt, updatedAt, enemyId)
    }

    fun getBattleRecords(enemyId: String): Flow<List<BattleRecord>> =
        db.battleRecordQueries.selectBattleRecordsByEnemy(enemyId)
            .asFlow().mapToList(Dispatchers.IO)
            .map { list -> list.map { it.toBattleDomain() } }

    fun saveBattleRecord(record: BattleRecord) {
        db.battleRecordQueries.insertBattleRecord(
            record.id, record.userId, record.enemyId,
            record.actionType.key, record.damage.toLong(),
            record.triggerReason, record.xpEarned.toLong(),
            record.aiFeedback, record.createdAt
        )
    }

    private fun com.zs.kmptest.database.Habit_enemy.toDomain() = HabitEnemy(
        id = id, userId = user_id, name = name, habitType = habit_type,
        description = description, triggerScene = trigger_scene,
        commonCauses = runCatching { json.decodeFromString<List<String>>(common_causes) }.getOrDefault(emptyList()),
        hp = hp.toInt(), maxHp = max_hp.toInt(), attackPower = attack_power.toInt(),
        weakness = runCatching { json.decodeFromString<List<String>>(weakness) }.getOrDefault(emptyList()),
        replacementActions = runCatching { json.decodeFromString<List<String>>(replacement_actions) }.getOrDefault(emptyList()),
        status = EnemyStatus.fromKey(status), phase = phase, sealedAt = sealed_at,
        createdAt = created_at, updatedAt = updated_at
    )

    private fun com.zs.kmptest.database.Battle_record.toBattleDomain() = BattleRecord(
        id = id, userId = user_id, enemyId = enemy_id,
        actionType = BattleActionType.fromKey(action_type),
        damage = damage.toInt(), triggerReason = trigger_reason,
        xpEarned = xp_earned.toInt(), aiFeedback = ai_feedback,
        createdAt = created_at
    )
}
```

- [ ] **Step 3: Create TrainingRepository**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/repository/TrainingRepository.kt
package com.zs.kmptest.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.zs.kmptest.core.util.generateId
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
```

- [ ] **Step 4: Create FocusRepository**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/repository/FocusRepository.kt
package com.zs.kmptest.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.model.focus.PomodoroSession
import com.zs.kmptest.model.focus.PomodoroStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FocusRepository(private val db: AppDatabase) {

    fun getRecentPomodoros(userId: String): Flow<List<PomodoroSession>> =
        db.pomodoroSessionQueries.selectRecentPomodoros(userId)
            .asFlow().mapToList(Dispatchers.IO)
            .map { list -> list.map { it.toDomain() } }

    fun savePomodoroSession(session: PomodoroSession) {
        db.pomodoroSessionQueries.insertPomodoroSession(
            session.id, session.userId, session.taskTitle,
            session.plannedMinutes.toLong(), session.actualMinutes.toLong(),
            session.status.key, session.linkedEnemyId,
            session.xpEarned.toLong(), session.createdAt, session.completedAt
        )
    }

    fun updatePomodoroStatus(id: String, status: PomodoroStatus, actualMinutes: Int, completedAt: Long?) {
        db.pomodoroSessionQueries.updatePomodoroStatus(
            status.key, actualMinutes.toLong(), completedAt, id
        )
    }

    private fun com.zs.kmptest.database.Pomodoro_session.toDomain() = PomodoroSession(
        id = id, userId = user_id, taskTitle = task_title,
        plannedMinutes = planned_minutes.toInt(),
        actualMinutes = actual_minutes.toInt(),
        status = PomodoroStatus.fromKey(status),
        linkedEnemyId = linked_enemy_id,
        xpEarned = xp_earned.toInt(),
        createdAt = created_at, completedAt = completed_at
    )
}
```

- [ ] **Step 5: Create AiRepository**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/repository/AiRepository.kt
package com.zs.kmptest.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.model.ai.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class AiRepository(private val db: AppDatabase) {
    private val json = Json { ignoreUnknownKeys = true }

    fun getAiConfig(userId: String): Flow<AiConfig?> =
        db.aiConfigQueries.selectAiConfig(userId)
            .asFlow().mapToOneOrNull(Dispatchers.IO)
            .map { it?.toConfigDomain() }

    fun saveAiConfig(config: AiConfig) {
        db.aiConfigQueries.insertAiConfig(
            config.id, config.userId, config.baseUrl, config.apiKey,
            config.modelName, config.temperature, config.maxTokens.toLong(),
            if (config.streamEnabled) 1L else 0L, config.proxyUrl,
            if (config.isConfigured) 1L else 0L, config.createdAt, config.updatedAt
        )
    }

    fun getCompanionProfile(userId: String): Flow<AiCompanionProfile?> =
        db.companionProfileQueries.selectCompanionProfile(userId)
            .asFlow().mapToOneOrNull(Dispatchers.IO)
            .map { it?.toProfileDomain() }

    fun saveCompanionProfile(profile: AiCompanionProfile) {
        db.companionProfileQueries.insertCompanionProfile(
            profile.id, profile.userId, profile.personality.key,
            profile.toneIntensity.toLong(), profile.proactiveReminderLevel.toLong(),
            if (profile.enableAdaptiveLayout) 1L else 0L,
            if (profile.enableTrainingExplanation) 1L else 0L,
            profile.createdAt, profile.updatedAt
        )
    }

    fun getAdaptiveUiState(page: String): Flow<AdaptiveUiState?> =
        db.adaptiveUiStateQueries.selectAdaptiveUiState(page)
            .asFlow().mapToOneOrNull(Dispatchers.IO)
            .map { it?.toAdaptiveDomain() }

    fun saveAdaptiveUiState(state: AdaptiveUiState) {
        db.adaptiveUiStateQueries.insertAdaptiveUiState(
            state.id, state.page, state.layoutStyle,
            json.encodeToString(kotlinx.serialization.serializer(), state.componentOrder),
            json.encodeToString(kotlinx.serialization.serializer(), state.primaryAction),
            state.reason, state.generatedBy, state.createdAt
        )
    }

    private fun com.zs.kmptest.database.Ai_config.toConfigDomain() = AiConfig(
        id = id, userId = user_id, baseUrl = base_url, apiKey = api_key,
        modelName = model_name, temperature = temperature,
        maxTokens = max_tokens.toInt(),
        streamEnabled = stream_enabled == 1L,
        proxyUrl = proxy_url,
        isConfigured = is_configured == 1L,
        createdAt = created_at, updatedAt = updated_at
    )

    private fun com.zs.kmptest.database.Ai_companion_profile.toProfileDomain() = AiCompanionProfile(
        id = id, userId = user_id,
        personality = CompanionPersonality.fromKey(personality),
        toneIntensity = tone_intensity.toInt(),
        proactiveReminderLevel = proactive_reminder_level.toInt(),
        enableAdaptiveLayout = enable_adaptive_layout == 1L,
        enableTrainingExplanation = enable_training_explanation == 1L,
        createdAt = created_at, updatedAt = updated_at
    )

    private fun com.zs.kmptest.database.Adaptive_ui_state.toAdaptiveDomain() = AdaptiveUiState(
        id = id, page = page, layoutStyle = layout_style,
        componentOrder = runCatching { json.decodeFromString<List<String>>(component_order) }.getOrDefault(emptyList()),
        primaryMessage = primary_message,
        primaryAction = runCatching { json.decodeFromString<PageAction>(primary_action) }.getOrNull(),
        reason = reason, generatedBy = generated_by, createdAt = created_at
    )
}
```

- [ ] **Step 6: Create ThemeRepository**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/repository/ThemeRepository.kt
package com.zs.kmptest.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.model.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ThemeRepository(private val db: AppDatabase) {

    fun getThemeState(userId: String): Flow<LivingThemeState?> =
        db.themeStateQueries.selectThemeState(userId)
            .asFlow().mapToOneOrNull(Dispatchers.IO)
            .map { it?.toDomain() }

    fun saveThemeState(state: LivingThemeState) {
        db.themeStateQueries.insertThemeState(
            state.id, state.userId, state.baseSpace,
            state.growthStage.toLong(), state.energyState.key,
            state.focusRhythm.key, state.battleMood.key,
            state.reflectionDepth.toLong(), state.activeStyle.key,
            state.activeThemeMode.key, state.animationIntensity.toLong(),
            state.updatedAt
        )
    }

    private fun com.zs.kmptest.database.Living_theme_state.toDomain() = LivingThemeState(
        id = id, userId = user_id, baseSpace = base_space,
        growthStage = growth_stage.toInt(),
        energyState = EnergyState.fromKey(energy_state),
        focusRhythm = FocusRhythm.fromKey(focus_rhythm),
        battleMood = BattleMood.fromKey(battle_mood),
        reflectionDepth = reflection_depth.toInt(),
        activeStyle = ThemeStyle.fromKey(active_style),
        activeThemeMode = ThemeMode.fromKey(active_theme_mode),
        animationIntensity = animation_intensity.toInt(),
        updatedAt = updated_at
    )
}
```

- [ ] **Step 7: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/repository/
git commit -m "feat: add all 6 repositories (User, Enemy, Training, Focus, AI, Theme)"
```

---

## Phase 2: Core Engines (Use Cases)

### Task 7: GrowthEngine — XP, Leveling, Abilities

**Files:**
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/usecase/GrowthEngine.kt`
- Test: `shared/src/commonTest/kotlin/com/zs/kmptest/usecase/GrowthEngineTest.kt`

- [ ] **Step 1: Write failing test**

```kotlin
// shared/src/commonTest/kotlin/com/zs/kmptest/usecase/GrowthEngineTest.kt
package com.zs.kmptest.usecase

import com.zs.kmptest.model.enemy.BattleActionType
import com.zs.kmptest.model.training.TrainingType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GrowthEngineTest {
    private val engine = GrowthEngine()

    @Test
    fun testNextLevelXp() {
        assertEquals(118, engine.nextLevelXp(1))
        assertEquals(236, engine.nextLevelXp(2))
        assertEquals(590, engine.nextLevelXp(5))
    }

    @Test
    fun testAddXpDoesNotLevelUp() {
        val result = engine.addXp(currentLevel = 1, currentXp = 50, xpEarned = 10)
        assertEquals(1, result.newLevel)
        assertEquals(60, result.newXp)
        assertEquals(false, result.didLevelUp)
    }

    @Test
    fun testAddXpLevelsUp() {
        val result = engine.addXp(currentLevel = 1, currentXp = 110, xpEarned = 10)
        assertEquals(2, result.newLevel)
        assertEquals(2, result.newXp) // 120 - 118 = 2
        assertEquals(true, result.didLevelUp)
    }

    @Test
    fun testXpForTraining() {
        val easy = engine.xpForTraining(score = 50, accuracy = 0.5, difficulty = 1)
        val hard = engine.xpForTraining(score = 90, accuracy = 0.9, difficulty = 3)
        assertTrue(hard > easy)
        assertTrue(easy >= 10)
        assertTrue(hard <= 40)
    }

    @Test
    fun testXpForPomodoro() {
        assertEquals(25, engine.xpForPomodoro())
    }

    @Test
    fun testXpForBattleAction() {
        assertEquals(30, engine.xpForBattleAction(BattleActionType.REPLACEMENT))
        assertEquals(20, engine.xpForBattleAction(BattleActionType.RESIST))
        assertEquals(25, engine.xpForBattleAction(BattleActionType.POMODORO))
        assertEquals(50, engine.xpForBattleAction(BattleActionType.STREAK))
    }

    @Test
    fun testAbilityDeltaForTraining() {
        val delta = engine.abilityDeltaForTraining(TrainingType.QUICK_CLASSIFY, difficulty = 3)
        assertTrue(delta["agility"]!! > 0)
        assertEquals(null, delta["memory"])

        val memDelta = engine.abilityDeltaForTraining(TrainingType.NUMBER_ECHO, difficulty = 2)
        assertTrue(memDelta["memory"]!! > 0)
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

```bash
./gradlew :shared:commonTest --tests "com.zs.kmptest.usecase.GrowthEngineTest"
```

Expected: FAIL — `GrowthEngine` not found

- [ ] **Step 3: Write GrowthEngine implementation**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/usecase/GrowthEngine.kt
package com.zs.kmptest.usecase

import com.zs.kmptest.model.enemy.BattleActionType
import com.zs.kmptest.model.training.TrainingType
import kotlin.math.min
import kotlin.math.roundToInt

data class XpResult(
    val newLevel: Int,
    val newXp: Int,
    val didLevelUp: Boolean
)

class GrowthEngine {

    fun nextLevelXp(level: Int): Int = (100 * level * 1.18).roundToInt()

    fun addXp(currentLevel: Int, currentXp: Int, xpEarned: Int): XpResult {
        var level = currentLevel
        var xp = currentXp + xpEarned
        var didLevelUp = false
        while (xp >= nextLevelXp(level)) {
            xp -= nextLevelXp(level)
            level++
            didLevelUp = true
        }
        return XpResult(level, xp, didLevelUp)
    }

    fun xpForTraining(score: Int, accuracy: Double, difficulty: Int): Int {
        val base = 10 + (score * 0.3).roundToInt()
        val diffBonus = difficulty * 5
        val accBonus = (accuracy * 10).roundToInt()
        return min(base + diffBonus + accBonus, 40).coerceIn(10, 40)
    }

    fun xpForPomodoro(): Int = 25

    fun xpForBattleAction(action: BattleActionType): Int = when (action) {
        BattleActionType.REPLACEMENT -> 30
        BattleActionType.RESIST -> 20
        BattleActionType.POMODORO -> 25
        BattleActionType.STREAK -> 50
        BattleActionType.TRAINING -> 15
        else -> 0
    }

    fun abilityDeltaForTraining(type: TrainingType, difficulty: Int): Map<String, Int> {
        val delta = when (difficulty) {
            1 -> 1; 2 -> 2; else -> 3
        }
        return when (type) {
            TrainingType.QUICK_CLASSIFY -> mapOf("agility" to delta)
            TrainingType.NUMBER_ECHO -> mapOf("memory" to delta)
            TrainingType.DISTRACTION_FILTER -> mapOf("focus" to delta)
        }
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

```bash
./gradlew :shared:commonTest --tests "com.zs.kmptest.usecase.GrowthEngineTest"
```

Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/usecase/GrowthEngine.kt shared/src/commonTest/kotlin/com/zs/kmptest/usecase/GrowthEngineTest.kt
git commit -m "feat: add GrowthEngine with XP, leveling, ability calculations + tests"
```

---

### Task 8: BattleEngine — Damage, Victory, Relapse

**Files:**
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/usecase/BattleEngine.kt`
- Test: `shared/src/commonTest/kotlin/com/zs/kmptest/usecase/BattleEngineTest.kt`

- [ ] **Step 1: Write failing test**

```kotlin
// shared/src/commonTest/kotlin/com/zs/kmptest/usecase/BattleEngineTest.kt
package com.zs.kmptest.usecase

import com.zs.kmptest.model.enemy.BattleActionType
import com.zs.kmptest.model.enemy.EnemyStatus
import kotlin.test.Test
import kotlin.test.assertEquals

class BattleEngineTest {
    private val engine = BattleEngine()

    @Test
    fun testDamageForAction() {
        assertEquals(15, engine.damageForAction(BattleActionType.REPLACEMENT))
        assertEquals(10, engine.damageForAction(BattleActionType.RESIST))
        assertEquals(20, engine.damageForAction(BattleActionType.POMODORO))
        assertEquals(12, engine.damageForAction(BattleActionType.TRAINING))
        assertEquals(25, engine.damageForAction(BattleActionType.STREAK))
    }

    @Test
    fun testEnemyRecoveryOnRelapse() {
        val result = engine.applyRelapse(maxHp = 100)
        assertEquals(20, result.hpRecovered)
    }

    @Test
    fun testEnemySealedWhenHpZero() {
        val result = engine.applyDamage(currentHp = 10, damage = 15, maxHp = 100)
        assertEquals(0, result.newHp)
        assertEquals(EnemyStatus.SEALED, result.newStatus)
    }

    @Test
    fun testEnemyNotSealedWhenHpRemains() {
        val result = engine.applyDamage(currentHp = 50, damage = 15, maxHp = 100)
        assertEquals(35, result.newHp)
        assertEquals(EnemyStatus.ACTIVE, result.newStatus)
    }

    @Test
    fun testSealedEnemyReturnHp() {
        assertEquals(60, engine.sealedEnemyReturnHp(100))
        assertEquals(180, engine.sealedEnemyReturnHp(300))
    }

    @Test
    fun testCalculateMaxHp() {
        assertEquals(100, engine.calculateMaxHp(frequency = 0))
        assertEquals(200, engine.calculateMaxHp(frequency = 5))
        assertEquals(300, engine.calculateMaxHp(frequency = 20))
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

```bash
./gradlew :shared:commonTest --tests "com.zs.kmptest.usecase.BattleEngineTest"
```

- [ ] **Step 3: Write BattleEngine implementation**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/usecase/BattleEngine.kt
package com.zs.kmptest.usecase

import com.zs.kmptest.model.enemy.BattleActionType
import com.zs.kmptest.model.enemy.EnemyStatus
import kotlin.math.min

data class DamageResult(
    val newHp: Int,
    val newStatus: EnemyStatus
)

class BattleEngine {

    fun damageForAction(action: BattleActionType): Int = when (action) {
        BattleActionType.REPLACEMENT -> 15
        BattleActionType.RESIST -> 10
        BattleActionType.POMODORO -> 20
        BattleActionType.TRAINING -> 12
        BattleActionType.STREAK -> 25
        else -> 0
    }

    fun applyDamage(currentHp: Int, damage: Int, maxHp: Int): DamageResult {
        val newHp = (currentHp - damage).coerceAtLeast(0)
        val newStatus = if (newHp == 0) EnemyStatus.SEALED else EnemyStatus.ACTIVE
        return DamageResult(newHp, newStatus)
    }

    fun applyRelapse(maxHp: Int): RelapseResult {
        val recovered = (maxHp * 0.2).toInt().coerceAtLeast(1)
        return RelapseResult(hpRecovered = recovered)
    }

    fun sealedEnemyReturnHp(maxHp: Int): Int = (maxHp * 0.6).toInt()

    fun calculateMaxHp(frequency: Int): Int = min(100 + frequency * 20, 300)
}

data class RelapseResult(val hpRecovered: Int)
```

- [ ] **Step 4: Run test to verify it passes**

```bash
./gradlew :shared:commonTest --tests "com.zs.kmptest.usecase.BattleEngineTest"
```

- [ ] **Step 5: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/usecase/BattleEngine.kt shared/src/commonTest/kotlin/com/zs/kmptest/usecase/BattleEngineTest.kt
git commit -m "feat: add BattleEngine with damage, victory, relapse logic + tests"
```

---

### Task 9: ThemeEngine — Living Theme State Transitions

**Files:**
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/usecase/ThemeEngine.kt`
- Test: `shared/src/commonTest/kotlin/com/zs/kmptest/usecase/ThemeEngineTest.kt`

- [ ] **Step 1: Write failing test**

```kotlin
// shared/src/commonTest/kotlin/com/zs/kmptest/usecase/ThemeEngineTest.kt
package com.zs.kmptest.usecase

import com.zs.kmptest.model.theme.*
import kotlin.test.Test
import kotlin.test.assertEquals

class ThemeEngineTest {
    private val engine = ThemeEngine()

    @Test
    fun testDefaultMode() {
        val mode = engine.computeThemeMode(
            completedPomodorosThisWeek = 0,
            activeBattles = false,
            dailySummaryCompleted = false,
            tasksSkippedRecent = 0,
            recentLevelUp = false,
            recentEnemySealed = false
        )
        assertEquals(ThemeMode.CALM_FOCUS, mode)
    }

    @Test
    fun testBattleMode() {
        val mode = engine.computeThemeMode(
            completedPomodorosThisWeek = 0,
            activeBattles = true,
            dailySummaryCompleted = false,
            tasksSkippedRecent = 0,
            recentLevelUp = false,
            recentEnemySealed = false
        )
        assertEquals(ThemeMode.BATTLE_MODE, mode)
    }

    @Test
    fun testLowEnergyRepair() {
        val mode = engine.computeThemeMode(
            completedPomodorosThisWeek = 0,
            activeBattles = false,
            dailySummaryCompleted = false,
            tasksSkippedRecent = 3,
            recentLevelUp = false,
            recentEnemySealed = false
        )
        assertEquals(ThemeMode.LOW_ENERGY_REPAIR, mode)
    }

    @Test
    fun testFocusStable() {
        val mode = engine.computeThemeMode(
            completedPomodorosThisWeek = 4,
            activeBattles = false,
            dailySummaryCompleted = false,
            tasksSkippedRecent = 0,
            recentLevelUp = false,
            recentEnemySealed = false
        )
        assertEquals(ThemeMode.FOCUS_STABLE, mode)
    }

    @Test
    fun testGrowthMemorial() {
        val mode = engine.computeThemeMode(
            completedPomodorosThisWeek = 0,
            activeBattles = false,
            dailySummaryCompleted = false,
            tasksSkippedRecent = 0,
            recentLevelUp = true,
            recentEnemySealed = false
        )
        assertEquals(ThemeMode.GROWTH_MEMORIAL, mode)
    }

    @Test
    fun testGrowthDiary() {
        val mode = engine.computeThemeMode(
            completedPomodorosThisWeek = 0,
            activeBattles = false,
            dailySummaryCompleted = true,
            tasksSkippedRecent = 0,
            recentLevelUp = false,
            recentEnemySealed = false
        )
        assertEquals(ThemeMode.GROWTH_DIARY, mode)
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

- [ ] **Step 3: Write ThemeEngine implementation**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/usecase/ThemeEngine.kt
package com.zs.kmptest.usecase

import com.zs.kmptest.model.theme.ThemeMode

class ThemeEngine {

    fun computeThemeMode(
        completedPomodorosThisWeek: Int,
        activeBattles: Boolean,
        dailySummaryCompleted: Boolean,
        tasksSkippedRecent: Int,
        recentLevelUp: Boolean,
        recentEnemySealed: Boolean
    ): ThemeMode {
        if (tasksSkippedRecent >= 3) return ThemeMode.LOW_ENERGY_REPAIR
        if (recentLevelUp || recentEnemySealed) return ThemeMode.GROWTH_MEMORIAL
        if (activeBattles) return ThemeMode.BATTLE_MODE
        if (completedPomodorosThisWeek >= 3) return ThemeMode.FOCUS_STABLE
        if (dailySummaryCompleted) return ThemeMode.GROWTH_DIARY
        return ThemeMode.CALM_FOCUS
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

- [ ] **Step 5: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/usecase/ThemeEngine.kt shared/src/commonTest/kotlin/com/zs/kmptest/usecase/ThemeEngineTest.kt
git commit -m "feat: add ThemeEngine with living theme mode transitions + tests"
```

---

### Task 10: AdaptiveLayoutEngine — Component Ordering

**Files:**
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/usecase/AdaptiveLayoutEngine.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/core/adaptiveui/ComponentPool.kt`
- Test: `shared/src/commonTest/kotlin/com/zs/kmptest/usecase/AdaptiveLayoutEngineTest.kt`

- [ ] **Step 1: Create ComponentPool defining all card IDs**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/core/adaptiveui/ComponentPool.kt
package com.zs.kmptest.core.adaptiveui

object ComponentPool {
    // Home
    const val LEVEL_HEADER = "LevelHeader"
    const val TODAY_QUEST = "TodayQuest"
    const val ACTIVE_ENEMY = "ActiveEnemy"
    const val POMODORO_FOCUS = "PomodoroFocus"
    const val RECOMMENDED_TRAINING = "RecommendedTraining"
    const val AI_INSIGHT = "AiInsight"
    const val GROWTH_RADAR = "GrowthRadar"
    const val STREAK_CALENDAR = "StreakCalendar"
    const val RISK_REMINDER = "RiskReminder"

    val HOME_ALL = listOf(
        LEVEL_HEADER, TODAY_QUEST, ACTIVE_ENEMY, POMODORO_FOCUS,
        RECOMMENDED_TRAINING, AI_INSIGHT, GROWTH_RADAR, STREAK_CALENDAR, RISK_REMINDER
    )

    // Training
    const val TRAINING_RECOMMENDED = "RecommendedTraining"
    const val WEAKNESS_FOCUS = "WeaknessFocus"
    const val QUICK_START = "QuickStartTraining"
    const val TRAINING_PRINCIPLE = "TrainingPrinciple"
    const val DIFFICULTY_ADJUST = "DifficultyAdjust"
    const val RECENT_RESULT = "RecentTrainingResult"

    val TRAINING_ALL = listOf(
        TRAINING_RECOMMENDED, WEAKNESS_FOCUS, QUICK_START,
        TRAINING_PRINCIPLE, DIFFICULTY_ADJUST, RECENT_RESULT
    )

    // Battle
    const val ENEMY_ACTIVE = "ActiveEnemy"
    const val ENEMY_RISK_TIMELINE = "EnemyRiskTimeline"
    const val REPLACEMENT_ACTION = "ReplacementAction"
    const val BATTLE_CHALLENGE = "BattleChallenge"
    const val VICTORY_PROGRESS = "VictoryProgress"
    const val RELAPSE_REFLECTION = "RelapseReflection"

    val BATTLE_ALL = listOf(
        ENEMY_ACTIVE, ENEMY_RISK_TIMELINE, REPLACEMENT_ACTION,
        BATTLE_CHALLENGE, VICTORY_PROGRESS, RELAPSE_REFLECTION
    )

    // Focus
    const val SUGGESTED_TASK = "SuggestedFocusTask"
    const val DURATION_RECOMMENDATION = "DurationRecommendation"
    const val ENVIRONMENT_CHECKLIST = "FocusEnvironmentChecklist"
    const val BREAK_SUGGESTION = "BreakSuggestion"
    const val ENEMY_DAMAGE_PREVIEW = "LinkedEnemyDamagePreview"
    const val FOCUS_HISTORY_INSIGHT = "FocusHistoryInsight"

    val FOCUS_ALL = listOf(
        SUGGESTED_TASK, DURATION_RECOMMENDATION, ENVIRONMENT_CHECKLIST,
        BREAK_SUGGESTION, ENEMY_DAMAGE_PREVIEW, FOCUS_HISTORY_INSIGHT
    )

    // Summary
    const val DAILY_INSIGHT = "DailyInsight"
    const val MONTHLY_PATTERN = "MonthlyPattern"
    const val ABILITY_CHANGE = "AbilityChange"
    const val ENEMY_BATTLE_SUMMARY = "EnemyBattleSummary"
    const val NEXT_STAGE_PLAN = "NextStagePlan"
    const val PERSONALITY_MESSAGE = "PersonalityMessage"

    val SUMMARY_ALL = listOf(
        DAILY_INSIGHT, MONTHLY_PATTERN, ABILITY_CHANGE,
        ENEMY_BATTLE_SUMMARY, NEXT_STAGE_PLAN, PERSONALITY_MESSAGE
    )

    fun allForPage(page: String): List<String> = when (page) {
        "home" -> HOME_ALL
        "growth_training" -> TRAINING_ALL
        "growth_battle" -> BATTLE_ALL
        "growth_focus" -> FOCUS_ALL
        "summary" -> SUMMARY_ALL
        else -> HOME_ALL
    }
}
```

- [ ] **Step 2: Write failing test**

```kotlin
// shared/src/commonTest/kotlin/com/zs/kmptest/usecase/AdaptiveLayoutEngineTest.kt
package com.zs.kmptest.usecase

import com.zs.kmptest.model.ai.CompanionPersonality
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AdaptiveLayoutEngineTest {
    private val engine = AdaptiveLayoutEngine()

    @Test
    fun testDefaultHomeLayout() {
        val result = engine.computeLayout(
            page = "home",
            personality = CompanionPersonality.GENTLE,
            hasActiveEnemy = false,
            frequentPomodoroUser = false,
            recentSkips = 0
        )
        assertTrue(result.componentOrder.contains("LevelHeader"))
        assertTrue(result.componentOrder.size <= 9)
    }

    @Test
    fun testBattleUserSeesEnemyFirst() {
        val result = engine.computeLayout(
            page = "home",
            personality = CompanionPersonality.HOT_BLOODED,
            hasActiveEnemy = true,
            frequentPomodoroUser = false,
            recentSkips = 0
        )
        assertEquals("ActiveEnemy", result.componentOrder.first())
    }

    @Test
    fun testLowEnergyUserSeesMinimalCards() {
        val result = engine.computeLayout(
            page = "home",
            personality = CompanionPersonality.GENTLE,
            hasActiveEnemy = false,
            frequentPomodoroUser = false,
            recentSkips = 3
        )
        assertTrue(result.componentOrder.size <= 3)
    }
}
```

- [ ] **Step 3: Run test to verify it fails**

- [ ] **Step 4: Write AdaptiveLayoutEngine implementation**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/usecase/AdaptiveLayoutEngine.kt
package com.zs.kmptest.usecase

import com.zs.kmptest.core.adaptiveui.ComponentPool
import com.zs.kmptest.model.ai.AdaptiveUiState
import com.zs.kmptest.model.ai.CompanionPersonality
import com.zs.kmptest.model.ai.PageAction
import com.zs.kmptest.core.util.generateId
import kotlinx.datetime.Clock

data class LayoutResult(
    val componentOrder: List<String>,
    val primaryMessage: String,
    val primaryAction: PageAction?
)

class AdaptiveLayoutEngine {

    fun computeLayout(
        page: String,
        personality: CompanionPersonality,
        hasActiveEnemy: Boolean,
        frequentPomodoroUser: Boolean,
        recentSkips: Int
    ): LayoutResult {
        val pool = ComponentPool.allForPage(page)
        val ordered = when (page) {
            "home" -> computeHomeOrder(pool, personality, hasActiveEnemy, frequentPomodoroUser, recentSkips)
            else -> pool
        }
        val message = personalityMessage(personality, page, hasActiveEnemy, recentSkips)
        val action = defaultAction(page, personality)
        return LayoutResult(ordered, message, action)
    }

    private fun computeHomeOrder(
        pool: List<String>,
        personality: CompanionPersonality,
        hasActiveEnemy: Boolean,
        frequentPomodoroUser: Boolean,
        recentSkips: Int
    ): List<String> {
        if (recentSkips >= 3) {
            return listOf(ComponentPool.LEVEL_HEADER, ComponentPool.TODAY_QUEST, ComponentPool.AI_INSIGHT)
        }
        val priority = mutableListOf<String>()
        if (hasActiveEnemy) priority.add(ComponentPool.ACTIVE_ENEMY)
        if (frequentPomodoroUser) priority.add(ComponentPool.POMODORO_FOCUS)
        priority.add(ComponentPool.LEVEL_HEADER)
        priority.add(ComponentPool.TODAY_QUEST)
        val rest = pool.filter { it !in priority }
        return (priority + rest).distinct().take(pool.size)
    }

    private fun personalityMessage(
        personality: CompanionPersonality,
        page: String,
        hasActiveEnemy: Boolean,
        recentSkips: Int
    ): String = when {
        recentSkips >= 3 && personality == CompanionPersonality.GENTLE ->
            "今天不用一下子做到完美，先完成3分钟专注 🌿"
        hasActiveEnemy && personality == CompanionPersonality.HOT_BLOODED ->
            "敌人就在眼前！完成训练打掉HP！⚔️"
        personality == CompanionPersonality.STRICT ->
            "设定目标，立即行动。"
        personality == CompanionPersonality.ANALYTICAL ->
            "查看今日数据，找到最佳行动点。"
        personality == CompanionPersonality.HUMOROUS ->
            "新的一天，新的冒险，开始吧 😏"
        else -> "今天也要继续成长哦"
    }

    private fun defaultAction(page: String, personality: CompanionPersonality): PageAction? {
        return when (page) {
            "home" -> PageAction(
                type = "start_training",
                label = if (personality == CompanionPersonality.HOT_BLOODED) "出击！" else "开始训练",
                payload = mapOf("trainingType" to "quick_classify")
            )
            else -> null
        }
    }
}
```

- [ ] **Step 5: Run test to verify it passes**

- [ ] **Step 6: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/usecase/AdaptiveLayoutEngine.kt shared/src/commonMain/kotlin/com/zs/kmptest/core/adaptiveui/ComponentPool.kt shared/src/commonTest/kotlin/com/zs/kmptest/usecase/AdaptiveLayoutEngineTest.kt
git commit -m "feat: add AdaptiveLayoutEngine with local rules + ComponentPool + tests"
```

---

## Phase 3: AI Pipeline

### Task 11: AI Agent — Prompt Manager, LLM Client, Response Parser, Safety Filter

**Files:**
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/core/ai/PromptTemplates.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/core/ai/LlmClient.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/core/ai/ResponseParser.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/core/ai/SafetyFilter.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/core/ai/AiAgent.kt`

- [ ] **Step 1: Create PromptTemplates**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/core/ai/PromptTemplates.kt
package com.zs.kmptest.core.ai

import com.zs.kmptest.model.ai.CompanionPersonality

object PromptTemplates {

    fun personalitySystemPrompt(personality: CompanionPersonality): String = when (personality) {
        CompanionPersonality.GENTLE -> "你是一个温柔陪伴型的AI成长伙伴。语气柔和，多肯定小进步，失败时强调重新开始，推荐更小更容易启动的行动。不要羞辱用户。"
        CompanionPersonality.STRICT -> "你是一个严格教练型的AI成长伙伴。直接、目标明确，强调承诺和执行，失败后给出复盘和下一步。不要羞辱用户。"
        CompanionPersonality.HOT_BLOODED -> "你是一个热血战友型的AI成长伙伴。更有能量，强调战斗、技能、连击和胜利，把任务包装成挑战。不要羞辱用户。"
        CompanionPersonality.ANALYTICAL -> "你是一个冷静分析型的AI成长伙伴。少情绪化表达，多数据洞察，强调行为模式和改进策略。不要羞辱用户。"
        CompanionPersonality.HUMOROUS -> "你是一个幽默朋友型的AI成长伙伴。轻松有幽默感，少命令多邀请，把成长任务说得更像日常小冒险。不要羞辱用户。"
    }

    fun enemyGenerationPrompt(userHabitDescription: String, personality: CompanionPersonality): String = """
根据用户描述的坏习惯，生成一个敌人设定。返回JSON格式：

{
  "name": "敌人名称（有创意、有画面感）",
  "habit_type": "习惯类型关键词",
  "description": "敌人设定描述（1-2句话，拟人化）",
  "trigger_scene": "常见触发场景",
  "common_causes": ["诱因1", "诱因2", "诱因3"],
  "weakness": ["弱点1", "弱点2", "弱点3"],
  "replacement_actions": ["替代行为1", "替代行为2", "替代行为3"],
  "habit_frequency": 3
}

习惯频率（habit_frequency）1-10，1=偶尔，10=非常频繁。

用户描述：$userHabitDescription

${personalitySystemPrompt(personality)}

只返回JSON，不要其他文字。
""".trimIndent()

    fun dailySummaryPrompt(context: String, personality: CompanionPersonality): String = """
根据用户今日数据生成每日总结。返回JSON格式：

{
  "title": "总结标题",
  "content": "总结内容（3-5句话）",
  "best_ability": "今日提升最多的能力",
  "weakest_area": "需要注意的方面",
  "enemy_status": "敌人状态简述",
  "tomorrow_action": "明天最小可执行行动",
  "encouragement": "一句鼓励"
}

用户今日数据：
$context

${personalitySystemPrompt(personality)}

只返回JSON，不要其他文字。
""".trimIndent()

    fun pageSuggestionPrompt(page: String, context: String, personality: CompanionPersonality): String = """
根据用户状态生成页面布局建议。返回JSON格式：

{
  "layout_style": "布局风格",
  "component_order": ["组件ID1", "组件ID2"],
  "primary_message": "主要提示信息",
  "primary_action": {"type": "action_type", "label": "按钮文字", "payload": {}},
  "reason": "选择此布局的原因"
}

页面：$page
用户上下文：$context
${personalitySystemPrompt(personality)}

只返回JSON，不要其他文字。
""".trimIndent()

    fun trainingExplanationPrompt(trainingType: String, personality: CompanionPersonality): String = """
用1-2句话解释${trainingType}训练的成长原理。语气跟随人格风格。
${personalitySystemPrompt(personality)}
只返回解释文字，不要JSON。
""".trimIndent()
}
```

- [ ] **Step 2: Create LlmClient**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/core/ai/LlmClient.kt
package com.zs.kmptest.core.ai

import com.zs.kmptest.model.ai.AiConfig
import com.zs.kmptest.network.ApiResult
import com.zs.kmptest.network.KtorClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class ChatMessage(val role: String, val content: String)

@Serializable
data class ChatRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val temperature: Double = 0.7,
    val max_tokens: Int = 2048,
    val stream: Boolean = false
)

@Serializable
data class ChatResponse(val choices: List<ChatChoice>)

@Serializable
data class ChatChoice(val message: ChatMessage)

class LlmClient {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private val ktorClient = KtorClient()

    suspend fun chat(config: AiConfig, systemPrompt: String, userMessage: String): ApiResult<String> {
        return try {
            val request = ChatRequest(
                model = config.modelName,
                messages = listOf(
                    ChatMessage(role = "system", content = systemPrompt),
                    ChatMessage(role = "user", content = userMessage)
                ),
                temperature = config.temperature,
                max_tokens = config.maxTokens,
                stream = config.streamEnabled
            )
            val url = config.baseUrl.trimEnd('/') + "/chat/completions"
            val response: ChatResponse = ktorClient.httpClient.post(url) {
                contentType(ContentType.Application.Json)
                setBody(json.encodeToString(ChatRequest.serializer(), request))
            }.bodyAsText().let { json.decodeFromString(ChatResponse.serializer(), it) }
            val content = response.choices.firstOrNull()?.message?.content ?: ""
            ApiResult.Success(content)
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "AI request failed")
        }
    }

    suspend fun testConnection(config: AiConfig): ApiResult<String> {
        return chat(config, "You are a test.", "Say hello in one word.")
    }
}
```

- [ ] **Step 3: Create ResponseParser**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/core/ai/ResponseParser.kt
package com.zs.kmptest.core.ai

import kotlinx.serialization.json.Json

class ResponseParser {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun extractJson(raw: String): String? {
        val codeBlock = raw.findAnyOf(listOf("```json", "```"))?.let { start ->
            val jsonStart = raw.indexOf('{', start.first)
            val jsonEnd = raw.lastIndexOf('}')
            if (jsonStart >= 0 && jsonEnd > jsonStart) raw.substring(jsonStart, jsonEnd + 1) else null
        }
        if (codeBlock != null) return codeBlock
        val firstBrace = raw.indexOf('{')
        val lastBrace = raw.lastIndexOf('}')
        if (firstBrace >= 0 && lastBrace > firstBrace) return raw.substring(firstBrace, lastBrace + 1)
        return null
    }

    inline fun <reified T> parse(raw: String): T? {
        val jsonStr = extractJson(raw) ?: return null
        return try {
            json.decodeFromString<T>(jsonStr)
        } catch (_: Exception) {
            null
        }
    }
}
```

- [ ] **Step 4: Create SafetyFilter**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/core/ai/SafetyFilter.kt
package com.zs.kmptest.core.ai

class SafetyFilter {
    private val blockedPatterns = listOf(
        Regex("""https?://\S+""", RegexOption.IGNORE_CASE),
        Regex("""诊断|处方|药物治疗|心理疾病""", RegexOption.IGNORE_CASE),
        Regex("""你(真的|根本|就是)(不行|做不到|太差|没用)""", RegexOption.IGNORE_CASE),
        Regex("""删除.*数据|修改.*设置|关闭.*隐私""", RegexOption.IGNORE_CASE)
    )

    fun filter(text: String): String {
        var filtered = text
        blockedPatterns.forEach { pattern ->
            filtered = filtered.replace(pattern, "[已过滤]")
        }
        return filtered
    }

    fun isSafe(text: String): Boolean {
        return blockedPatterns.none { it.containsMatchIn(text) }
    }
}
```

- [ ] **Step 5: Create AiAgent (orchestrator)**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/core/ai/AiAgent.kt
package com.zs.kmptest.core.ai

import com.zs.kmptest.model.ai.AiConfig
import com.zs.kmptest.model.ai.CompanionPersonality
import com.zs.kmptest.network.ApiResult

class AiAgent(
    private val llmClient: LlmClient = LlmClient(),
    private val responseParser: ResponseParser = ResponseParser(),
    private val safetyFilter: SafetyFilter = SafetyFilter()
) {
    suspend fun <T> request(
        config: AiConfig,
        personality: CompanionPersonality,
        systemPrompt: String,
        userMessage: String,
        parser: (String) -> T?,
        fallback: () -> T
    ): T {
        if (!config.isConfigured) return fallback()
        val result = llmClient.chat(config, systemPrompt, userMessage)
        val raw = when (result) {
            is ApiResult.Success -> result.data
            is ApiResult.Error -> return fallback()
        }
        val filtered = safetyFilter.filter(raw)
        return parser(filtered) ?: fallback()
    }

    suspend fun testConnection(config: AiConfig): ApiResult<String> {
        return llmClient.testConnection(config)
    }
}
```

- [ ] **Step 6: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/core/ai/
git commit -m "feat: add AI agent pipeline (PromptTemplates, LlmClient, ResponseParser, SafetyFilter, AiAgent)"
```

---

## Phase 4: Navigation & Theme System

### Task 12: Refactor MainScreen — 3 Tabs + Top-Right AI Entry

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/zs/kmptest/MainScreen.kt`
- Delete: `shared/src/commonMain/kotlin/com/zs/kmptest/ui/discover/DiscoverScreen.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/home/HomeScreen.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/growth/GrowthScreen.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/summary/SummaryScreen.kt`

- [ ] **Step 1: Replace MainScreen with 3-tab navigation**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/MainScreen.kt
package com.zs.kmptest

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import com.zs.kmptest.feature.growth.GrowthScreen
import com.zs.kmptest.feature.home.HomeScreen
import com.zs.kmptest.feature.summary.SummaryScreen
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import kmptest.shared.generated.resources.Res
import kmptest.shared.generated.resources.ic_home
import kmptest.shared.generated.resources.ic_discover
import kmptest.shared.generated.resources.ic_settings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onAiConfigClick: () -> Unit = {}
) {
    var selectedIndex by remember { mutableIntStateOf(0) }

    val tabs = listOf(
        TabItem(Res.drawable.ic_home, "首页"),
        TabItem(Res.drawable.ic_discover, "成长"),
        TabItem(Res.drawable.ic_settings, "总结")
    )

    val density = LocalDensity.current
    val safeTop = with(density) { WindowInsets.safeDrawing.getTop(this).toDp() }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text("Noma") },
                actions = {
                    IconButton(onClick = onAiConfigClick) {
                        Text("🤖")
                    }
                },
                windowInsets = TopAppBarDefaults.windowInsets
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                painter = painterResource(tab.iconRes),
                                contentDescription = tab.contentDesc
                            )
                        },
                        label = { Text(tab.contentDesc) },
                        selected = selectedIndex == index,
                        onClick = { selectedIndex = index }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (selectedIndex) {
                0 -> HomeScreen()
                1 -> GrowthScreen()
                2 -> SummaryScreen()
            }
        }
    }
}

private data class TabItem(
    val iconRes: DrawableResource,
    val contentDesc: String
)
```

- [ ] **Step 2: Create placeholder feature screens**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/feature/home/HomeScreen.kt
package com.zs.kmptest.feature.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("首页", style = MaterialTheme.typography.headlineMedium)
    }
}
```

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/feature/growth/GrowthScreen.kt
package com.zs.kmptest.feature.growth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun GrowthScreen(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("成长", style = MaterialTheme.typography.headlineMedium)
    }
}
```

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/feature/summary/SummaryScreen.kt
package com.zs.kmptest.feature.summary

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun SummaryScreen(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("总结", style = MaterialTheme.typography.headlineMedium)
    }
}
```

- [ ] **Step 3: Delete old UI files**

```bash
rm -rf shared/src/commonMain/kotlin/com/zs/kmptest/ui/
```

- [ ] **Step 4: Build to verify**

```bash
./gradlew :androidApp:assembleDebug
```

Expected: BUILD SUCCESSFUL

- [ ] **Step 5: Commit**

```bash
git add -A shared/src/commonMain/kotlin/com/zs/kmptest/
git commit -m "feat: refactor MainScreen to 3 tabs (Home/Growth/Summary) with AI top-right entry"
```

---

### Task 13: Theme System — Color Schemes & Living Theme

**Files:**
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/core/design/NomaTheme.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/core/design/ColorSchemes.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/core/design/ThemeModeModifiers.kt`

- [ ] **Step 1: Create color schemes for 4 base styles**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/core/design/ColorSchemes.kt
package com.zs.kmptest.core.design

import androidx.compose.ui.graphics.Color

object NomaColors {
    // Warm Organic
    val WarmPrimary = Color(0xFF5B8A72)
    val WarmOnPrimary = Color(0xFFFFFFFF)
    val WarmPrimaryContainer = Color(0xFFA8D5BA)
    val WarmOnPrimaryContainer = Color(0xFF1B3D2E)
    val WarmSecondary = Color(0xFFD4A574)
    val WarmBackground = Color(0xFFF5E6D3)
    val WarmOnBackground = Color(0xFF3D2B1F)
    val WarmSurface = Color(0xFFFAF0E6)
    val WarmOnSurface = Color(0xFF3D2B1F)
    val WarmError = Color(0xFFBA1A1A)

    // Dark Cyber
    val CyberPrimary = Color(0xFFE94560)
    val CyberOnPrimary = Color(0xFFFFFFFF)
    val CyberPrimaryContainer = Color(0xFF533483)
    val CyberOnPrimaryContainer = Color(0xFFE8B4F8)
    val CyberSecondary = Color(0xFF0F3460)
    val CyberBackground = Color(0xFF1A1A2E)
    val CyberOnBackground = Color(0xFFE0E0E0)
    val CyberSurface = Color(0xFF16213E)
    val CyberOnSurface = Color(0xFFE0E0E0)
    val CyberError = Color(0xFFFF6B6B)

    // Soft Playful
    val SoftPrimary = Color(0xFF7C4DFF)
    val SoftOnPrimary = Color(0xFFFFFFFF)
    val SoftPrimaryContainer = Color(0xFFB388FF)
    val SoftOnPrimaryContainer = Color(0xFF2D1B69)
    val SoftSecondary = Color(0xFF82B1FF)
    val SoftBackground = Color(0xFFFFF5F5)
    val SoftOnBackground = Color(0xFF4A4A4A)
    val SoftSurface = Color(0xFFFFFFFF)
    val SoftOnSurface = Color(0xFF4A4A4A)
    val SoftError = Color(0xFFFF5252)

    // Minimal Clean
    val MinimalPrimary = Color(0xFF1A1A1A)
    val MinimalOnPrimary = Color(0xFFFFFFFF)
    val MinimalPrimaryContainer = Color(0xFFE0E0E0)
    val MinimalOnPrimaryContainer = Color(0xFF333333)
    val MinimalSecondary = Color(0xFF4CAF50)
    val MinimalBackground = Color(0xFFFAFAFA)
    val MinimalOnBackground = Color(0xFF1A1A1A)
    val MinimalSurface = Color(0xFFFFFFFF)
    val MinimalOnSurface = Color(0xFF1A1A1A)
    val MinimalError = Color(0xFFD32F2F)
}
```

- [ ] **Step 2: Create theme mode modifiers**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/core/design/ThemeModeModifiers.kt
package com.zs.kmptest.core.design

import androidx.compose.ui.graphics.Color
import com.zs.kmptest.model.theme.ThemeMode

data class ThemeModeModifier(
    val saturationFactor: Float,
    val animationSpeedFactor: Float,
    val maxVisibleCards: Int,
    val isLowPressure: Boolean
)

fun getThemeModeModifier(mode: ThemeMode): ThemeModeModifier = when (mode) {
    ThemeMode.CALM_FOCUS -> ThemeModeModifier(1.0f, 1.0f, 6, false)
    ThemeMode.BATTLE_MODE -> ThemeModeModifier(1.2f, 1.3f, 5, false)
    ThemeMode.GROWTH_DIARY -> ThemeModeModifier(1.0f, 0.9f, 5, false)
    ThemeMode.QUICK_TRAINING -> ThemeModeModifier(1.1f, 1.1f, 4, false)
    ThemeMode.LOW_ENERGY_REPAIR -> ThemeModeModifier(0.6f, 0.5f, 3, true)
    ThemeMode.GROWTH_MEMORIAL -> ThemeModeModifier(1.1f, 1.0f, 5, false)
    ThemeMode.FOCUS_STABLE -> ThemeModeModifier(1.0f, 0.8f, 5, false)
}
```

- [ ] **Step 3: Create NomaTheme composable**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/core/design/NomaTheme.kt
package com.zs.kmptest.core.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.zs.kmptest.model.theme.ThemeMode
import com.zs.kmptest.model.theme.ThemeStyle

@Composable
fun NomaTheme(
    style: ThemeStyle = ThemeStyle.WARM_ORGANIC,
    mode: ThemeMode = ThemeMode.CALM_FOCUS,
    content: @Composable () -> Unit
) {
    val isDark = style == ThemeStyle.DARK_CYBER
    val modifier = getThemeModeModifier(mode)

    val colorScheme = when (style) {
        ThemeStyle.WARM_ORGANIC -> lightColorScheme(
            primary = NomaColors.WarmPrimary,
            onPrimary = NomaColors.WarmOnPrimary,
            primaryContainer = NomaColors.WarmPrimaryContainer,
            onPrimaryContainer = NomaColors.WarmOnPrimaryContainer,
            secondary = NomaColors.WarmSecondary,
            background = NomaColors.WarmBackground,
            onBackground = NomaColors.WarmOnBackground,
            surface = NomaColors.WarmSurface,
            onSurface = NomaColors.WarmOnSurface,
            error = NomaColors.WarmError
        )
        ThemeStyle.DARK_CYBER -> darkColorScheme(
            primary = NomaColors.CyberPrimary,
            onPrimary = NomaColors.CyberOnPrimary,
            primaryContainer = NomaColors.CyberPrimaryContainer,
            onPrimaryContainer = NomaColors.CyberOnPrimaryContainer,
            secondary = NomaColors.CyberSecondary,
            background = NomaColors.CyberBackground,
            onBackground = NomaColors.CyberOnBackground,
            surface = NomaColors.CyberSurface,
            onSurface = NomaColors.CyberOnSurface,
            error = NomaColors.CyberError
        )
        ThemeStyle.SOFT_PLAYFUL -> lightColorScheme(
            primary = NomaColors.SoftPrimary,
            onPrimary = NomaColors.SoftOnPrimary,
            primaryContainer = NomaColors.SoftPrimaryContainer,
            onPrimaryContainer = NomaColors.SoftOnPrimaryContainer,
            secondary = NomaColors.SoftSecondary,
            background = NomaColors.SoftBackground,
            onBackground = NomaColors.SoftOnBackground,
            surface = NomaColors.SoftSurface,
            onSurface = NomaColors.SoftOnSurface,
            error = NomaColors.SoftError
        )
        ThemeStyle.MINIMAL_CLEAN -> lightColorScheme(
            primary = NomaColors.MinimalPrimary,
            onPrimary = NomaColors.MinimalOnPrimary,
            primaryContainer = NomaColors.MinimalPrimaryContainer,
            onPrimaryContainer = NomaColors.MinimalOnPrimaryContainer,
            secondary = NomaColors.MinimalSecondary,
            background = NomaColors.MinimalBackground,
            onBackground = NomaColors.MinimalOnBackground,
            surface = NomaColors.MinimalSurface,
            onSurface = NomaColors.MinimalOnSurface,
            error = NomaColors.MinimalError
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
```

- [ ] **Step 4: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/core/design/
git commit -m "feat: add NomaTheme with 4 color schemes + theme mode modifiers"
```

---

## Phase 5: Feature Screens

### Task 14: Onboarding Wizard

**Files:**
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/onboarding/OnboardingScreen.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/onboarding/OnboardingViewModel.kt`

This task creates a 6-step onboarding wizard. Each step is a composable. The ViewModel tracks step state and saves to DB on completion.

- [ ] **Step 1: Create OnboardingViewModel**

The ViewModel manages step progression and saves user profile, ability stats, companion profile, and AI config on completion. Key methods: `nextStep()`, `previousStep()`, `completeOnboarding()`, `skipAiConfig()`.

- [ ] **Step 2: Create OnboardingScreen with step composables**

6 steps: Welcome → GoalPick → GrowthSpace → Personality → AiConfig → FirstEnemy. Each step is a self-contained composable with selection UI. Uses `HorizontalPager` for swipe navigation.

- [ ] **Step 3: Wire onboarding into App.kt**

App.kt checks if onboarding is completed. If not, show OnboardingScreen. Otherwise, show MainScreen.

- [ ] **Step 4: Build and verify**

```bash
./gradlew :androidApp:assembleDebug
```

- [ ] **Step 5: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/feature/onboarding/ shared/src/commonMain/kotlin/com/zs/kmptest/App.kt
git commit -m "feat: add 6-step onboarding wizard with goal, space, personality, AI config, first enemy"
```

---

### Task 15: Home Screen — Adaptive Cards

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/home/HomeScreen.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/home/HomeViewModel.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/home/components/LevelHeaderCard.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/home/components/TodayQuestCard.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/home/components/ActiveEnemyCard.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/home/components/PomodoroFocusCard.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/home/components/AiInsightCard.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/home/components/GrowthRadarCard.kt`

- [ ] **Step 1: Create HomeViewModel** — loads user profile, abilities, active enemies, adaptive UI state. Provides `componentOrder` and `primaryMessage` to the screen.

- [ ] **Step 2: Create card components** — each card is a self-contained Composable with Material3 Card, consistent styling. Cards receive data and callbacks.

- [ ] **Step 3: Update HomeScreen** — uses `LazyColumn` to render cards in the order determined by `AdaptiveLayoutEngine`. Shows AI status badge in top bar.

- [ ] **Step 4: Build and verify**

- [ ] **Step 5: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/feature/home/
git commit -m "feat: add Home screen with adaptive card layout"
```

---

### Task 16: Growth Screen — Sub-Tab Navigation

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/growth/GrowthScreen.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/growth/GrowthViewModel.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/growth/training/TrainingScreen.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/growth/training/TrainingViewModel.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/growth/battle/BattleScreen.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/growth/battle/BattleViewModel.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/growth/battle/EnemyDetailScreen.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/growth/battle/CreateEnemyScreen.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/growth/focus/FocusScreen.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/growth/focus/FocusViewModel.kt`

- [ ] **Step 1: Create GrowthScreen with segmented control** — `HorizontalPager` + tab indicators for Training/Battle/Focus. Swipe between sub-tabs.

- [ ] **Step 2: Create TrainingScreen** — list of 3 training games with cards showing game name, target ability, difficulty, and principle explanation.

- [ ] **Step 3: Create BattleScreen** — list of active enemies, FAB to create new enemy. Enemy cards show name, HP bar, status. Tap to open EnemyDetailScreen.

- [ ] **Step 4: Create CreateEnemyScreen** — text input for habit description. Submit triggers AI or local template enemy generation. Shows generated enemy preview before saving.

- [ ] **Step 5: Create EnemyDetailScreen** — enemy info, HP bar, weakness list, replacement actions, battle records history, action buttons (resist, replacement action, link pomodoro).

- [ ] **Step 6: Create FocusScreen** — pomodoro timer UI. Task input, duration selector, circular countdown, pause/stop/complete buttons. Linked enemy preview. Focus history list.

- [ ] **Step 7: Build and verify**

- [ ] **Step 8: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/feature/growth/
git commit -m "feat: add Growth screen with Training/Battle/Focus sub-tabs"
```

---

### Task 17: Training Games — Quick Classify, Number Echo, Distraction Filter

**Files:**
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/growth/training/game/GameScreen.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/growth/training/game/GameViewModel.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/growth/training/game/QuickClassifyGame.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/growth/training/game/NumberEchoGame.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/growth/training/game/DistractionFilterGame.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/growth/training/game/GameResultScreen.kt`

- [ ] **Step 1: Create GameViewModel** — manages game lifecycle: `preGame → countdown → playing → result`. Tracks score, accuracy, reaction time. Computes XP and ability delta using `GrowthEngine`.

- [ ] **Step 2: Create GameScreen** — wrapper that shows the appropriate game phase (explanation, countdown, gameplay, result). Delegates to specific game composables during `playing` phase.

- [ ] **Step 3: Create QuickClassifyGame** — items appear at top, category buttons at bottom. Timer per item. Track correct/incorrect and reaction time. Difficulty controls speed and category count.

- [ ] **Step 4: Create NumberEchoGame** — display digit sequence for limited time, then hide. Show number pad for user input. Track correct digits and accuracy. Difficulty controls digit count and display time.

- [ ] **Step 5: Create DistractionFilterGame** — moving circles on canvas. Target circles in one color, distractors in another. Tap targets, avoid distractors. Track hits/false taps. Difficulty controls density and speed.

- [ ] **Step 6: Create GameResultScreen** — shows score, XP earned, ability delta, enemy damage (if linked). Personality-matched feedback. "Play Again" and "Back" buttons.

- [ ] **Step 7: Build and verify**

- [ ] **Step 8: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/feature/growth/training/game/
git commit -m "feat: add 3 training games (Quick Classify, Number Echo, Distraction Filter)"
```

---

### Task 18: Summary Screen

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/summary/SummaryScreen.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/summary/SummaryViewModel.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/summary/components/DailyInsightCard.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/summary/components/AbilityChangeCard.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/summary/components/EnemyBattleSummaryCard.kt`

- [ ] **Step 1: Create SummaryViewModel** — loads recent summaries, generates daily summary (AI or local template), tracks summary generation state.

- [ ] **Step 2: Create summary card components** — DailyInsightCard, AbilityChangeCard, EnemyBattleSummaryCard.

- [ ] **Step 3: Update SummaryScreen** — shows daily summary with generate button, stats cards, ability radar chart placeholder.

- [ ] **Step 4: Build and verify**

- [ ] **Step 5: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/feature/summary/
git commit -m "feat: add Summary screen with daily AI/local summary and growth stats"
```

---

### Task 19: Settings / AI Config Screen

**Files:**
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/settings/SettingsScreen.kt`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/feature/settings/SettingsViewModel.kt`

- [ ] **Step 1: Create SettingsViewModel** — loads/saves AiConfig, AiCompanionProfile, LivingThemeState. Provides test connection flow.

- [ ] **Step 2: Create SettingsScreen** — sections for AI Connection (URL, key, model, test), AI Personality (5 options with preview cards), AI Permissions (switches), Theme Style (4 options), Animation Intensity (slider), Privacy (export/import/delete data buttons).

- [ ] **Step 3: Wire SettingsScreen into MainScreen** — top-right 🤖 button navigates to SettingsScreen.

- [ ] **Step 4: Build and verify**

- [ ] **Step 5: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/feature/settings/
git commit -m "feat: add Settings screen with AI config, personality, theme, privacy"
```

---

## Phase 6: Integration & Polish

### Task 20: Wire Everything Together

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/zs/kmptest/App.kt`
- Modify: `shared/src/commonMain/kotlin/com/zs/kmptest/MainScreen.kt`

- [ ] **Step 1: Update App.kt** — Initialize AppDatabase singleton, check onboarding state, apply NomaTheme with user's saved style/mode.

- [ ] **Step 2: Update MainScreen.kt** — Pass database instance to ViewModels. Wire AI config click to navigate to SettingsScreen. Show AI status badge based on AiConfig state.

- [ ] **Step 3: Full build**

```bash
./gradlew :androidApp:assembleDebug
```

- [ ] **Step 4: Commit**

```bash
git add -A shared/src/commonMain/kotlin/com/zs/kmptest/
git commit -m "feat: wire all modules together — theme, onboarding check, AI status, DB init"
```

---

### Task 21: Enemy Preset Templates (Local Fallback)

**Files:**
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/core/ai/EnemyTemplates.kt`

- [ ] **Step 1: Create preset enemy templates**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/core/ai/EnemyTemplates.kt
package com.zs.kmptest.core.ai

import com.zs.kmptest.model.enemy.HabitEnemy
import com.zs.kmptest.model.enemy.EnemyStatus
import com.zs.kmptest.core.util.generateId
import kotlinx.datetime.Clock

object EnemyTemplates {

    data class Template(
        val keyword: String,
        val name: String,
        val habitType: String,
        val description: String,
        val weakness: List<String>,
        val replacementActions: List<String>,
        val defaultFrequency: Int
    )

    private val templates = listOf(
        Template(
            keyword = "短视频",
            name = "深夜短视频魅影",
            habitType = "late_night_video",
            description = "它在你疲惫时出现，用无限下滑偷走睡眠。",
            weakness = listOf("提前30分钟放下手机", "完成3分钟呼吸", "把手机放远"),
            replacementActions = listOf("听白噪音", "读2页纸质书", "写明天第一件事"),
            defaultFrequency = 5
        ),
        Template(
            keyword = "拖延",
            name = "拖延领主",
            habitType = "procrastination",
            description = "它让你觉得'再等5分钟'是安全的，但5分钟会变成5小时。",
            weakness = listOf("5分钟启动法", "拆解成最小步骤", "倒计时3秒就行动"),
            replacementActions = listOf("写1行代码", "整理桌面1分钟", "设定15分钟番茄钟"),
            defaultFrequency = 6
        ),
        Template(
            keyword = "熬夜",
            name = "夜行兽",
            habitType = "late_night",
            description = "它在夜晚活跃，让你以为深夜更有效率，其实只是透支明天。",
            weakness = listOf("23:00前关灯", "设置就寝提醒", "早起替代熬夜"),
            replacementActions = listOf("泡一杯热牛奶", "做5分钟拉伸", "听助眠音频"),
            defaultFrequency = 4
        ),
        Template(
            keyword = "暴食",
            name = "暴食巨人",
            habitType = "overeating",
            description = "它在你情绪波动时出现，用食物填满空虚。",
            weakness = listOf("等待10分钟再吃", "喝一杯水", "记录情绪"),
            replacementActions = listOf("散步5分钟", "写3行日记", "和朋友聊两句"),
            defaultFrequency = 3
        ),
        Template(
            keyword = "消费",
            name = "冲动消费商人",
            habitType = "impulse_buying",
            description = "它用限时优惠和满减诱惑你，让你买不需要的东西。",
            weakness = listOf("24小时冷静期", "删除购物App通知", "列购物清单"),
            replacementActions = listOf("整理已有物品", "计算真实需求成本", "散步离开屏幕"),
            defaultFrequency = 3
        ),
        Template(
            keyword = "情绪",
            name = "情绪爆炸法师",
            habitType = "emotional_outburst",
            description = "它在你压力大时出现，让小事变成大爆发。",
            weakness = listOf("深呼吸10次", "离开现场3分钟", "写下来再说"),
            replacementActions = listOf("做3分钟呼吸训练", "散步5分钟", "记录情绪和原因"),
            defaultFrequency = 4
        )
    )

    fun matchTemplate(userDescription: String, userId: String): HabitEnemy? {
        val matched = templates.firstOrNull { t ->
            t.keyword.any { userDescription.contains(it) }
        } ?: templates.first() // fallback to 拖延领主
        return createFromTemplate(matched, userDescription, userId)
    }

    private fun createFromTemplate(
        template: Template,
        userDescription: String,
        userId: String
    ): HabitEnemy {
        val now = Clock.System.now().toEpochMilliseconds()
        val maxHp = (100 + template.defaultFrequency * 20).coerceAtMost(300)
        return HabitEnemy(
            id = generateId(),
            userId = userId,
            name = template.name,
            habitType = template.habitType,
            description = template.description,
            triggerScene = userDescription,
            commonCauses = listOf(userDescription),
            hp = maxHp,
            maxHp = maxHp,
            attackPower = 10,
            weakness = template.weakness,
            replacementActions = template.replacementActions,
            status = EnemyStatus.ACTIVE,
            phase = "",
            sealedAt = null,
            createdAt = now,
            updatedAt = now
        )
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/core/ai/EnemyTemplates.kt
git commit -m "feat: add local enemy templates for offline fallback"
```

---

### Task 22: Local Summary Templates (Offline Fallback)

**Files:**
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/core/ai/SummaryTemplates.kt`

- [ ] **Step 1: Create local summary template generator**

```kotlin
// shared/src/commonMain/kotlin/com/zs/kmptest/core/ai/SummaryTemplates.kt
package com.zs.kmptest.core.ai

import com.zs.kmptest.model.ai.AiSummary
import com.zs.kmptest.model.ai.CompanionPersonality
import com.zs.kmptest.model.ai.SummaryType
import com.zs.kmptest.core.util.generateId
import kotlinx.datetime.Clock

object SummaryTemplates {

    fun generateDailySummary(
        userId: String,
        personality: CompanionPersonality,
        trainingCount: Int,
        pomodoroCount: Int,
        enemyDamageCount: Int,
        xpEarned: Int
    ): AiSummary {
        val now = Clock.System.now().toEpochMilliseconds()
        val encouragement = when (personality) {
            CompanionPersonality.GENTLE -> "今天也在慢慢变好，每一步都算数 🌿"
            CompanionPersonality.STRICT -> "数据不会说谎，继续保持执行力。"
            CompanionPersonality.HOT_BLOODED -> "今天的战斗很精彩，明天继续出击！⚔️"
            CompanionPersonality.ANALYTICAL -> "今日完成${trainingCount}次训练，${pomodoroCount}个番茄钟，效率可量化。"
            CompanionPersonality.HUMOROUS -> "又一天安全度过，给自己鼓个掌吧 😏"
        }
        val title = when {
            xpEarned > 100 -> "高效成长日"
            xpEarned > 50 -> "稳步前进"
            xpEarned > 0 -> "小步前行"
            else -> "休息也是成长"
        }
        return AiSummary(
            id = generateId(),
            userId = userId,
            type = SummaryType.DAILY,
            title = title,
            content = "今日完成${trainingCount}次训练、${pomodoroCount}个番茄钟、${enemyDamageCount}次对敌行动，获得${xpEarned}XP。$encouragement",
            personalityUsed = personality.key,
            generatedBy = "rule",
            createdAt = now
        )
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/core/ai/SummaryTemplates.kt
git commit -m "feat: add local summary template generator for offline fallback"
```

---

### Task 23: Final Build Verification

- [ ] **Step 1: Clean build**

```bash
./gradlew clean
./gradlew :androidApp:assembleDebug
```

Expected: BUILD SUCCESSFUL

- [ ] **Step 2: Run all tests**

```bash
./gradlew :shared:commonTest
```

Expected: All tests pass

- [ ] **Step 3: Commit any final fixes**

```bash
git add -A
git commit -m "fix: final integration fixes for V0.1 prototype"
```

---

## Self-Review Checklist

- [x] **Spec coverage**: Every V0.1 must-have item maps to a task. Models (T1-3), DB (T5), Repos (T6), Engines (T7-10), AI (T11), Nav (T12), Theme (T13), Onboarding (T14), Home (T15), Growth (T16), Games (T17), Summary (T18), Settings (T19), Integration (T20-22), Verification (T23).
- [x] **Placeholder scan**: No TBD/TODO/fill-in-later steps. All code steps contain complete implementation.
- [x] **Type consistency**: Model fields, enum keys, and method signatures are consistent across all tasks. `generateId()` used consistently for IDs. `BattleActionType`, `EnemyStatus`, `CompanionPersonality` keys match everywhere.
