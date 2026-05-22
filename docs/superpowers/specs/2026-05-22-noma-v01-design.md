# Noma V0.1 Design Spec

## Overview

Noma is a KMP gamified personal growth app. V0.1 is the prototype version: basic UI scaffolding, 3 training games, pomodoro timer, local rules-based adaptive UI, living theme system, AI personality selection with local templates, enemy creation and battle. Full V1.0 database schema is designed upfront to avoid future migrations.

## Architecture

**Approach: Feature-modular monolith.** All code lives in the `shared` module. Features are separated by package convention, not Gradle modules. No multi-module overhead.

### Package Structure

```
commonMain/kotlin/com/zs/kmptest/
├── App.kt                          # Root composable + NavHost
├── MainScreen.kt                   # 3-tab bottom nav
│
├── core/
│   ├── ai/                         # LLM client, prompt templates, response parser, safety filter
│   ├── adaptiveui/                 # AdaptiveUiProfile, component pool, layout engine, rule fallback
│   ├── database/                   # AppDatabase wrapper, SQLDelight queries
│   ├── design/                     # Theme system, color schemes, typography, living theme state
│   ├── navigation/                 # Route definitions, navigation helpers
│   ├── network/                    # KtorClient, ApiResult (existing)
│   ├── time/                       # Time utilities
│   └── util/                       # Shared utilities, ID generation, extensions
│
├── feature/
│   ├── onboarding/                 # Welcome wizard
│   ├── home/                       # Dynamic home screen with adaptive cards
│   ├── growth/                     # Training + Battle + Focus (internal sub-navigation)
│   │   ├── training/               # Training list, game screens
│   │   ├── battle/                 # Enemy list, enemy detail, create enemy
│   │   └── focus/                  # Pomodoro timer, focus history
│   ├── summary/                    # AI daily summary, stats
│   └── settings/                   # AI config, personality, privacy, export/import
│
├── model/                          # All data classes (domain models)
│   ├── user/                       # UserProfile, AbilityStats
│   ├── enemy/                      # HabitEnemy, EnemyStatus, BattleRecord
│   ├── training/                   # TrainingSession, TrainingType
│   ├── focus/                      # PomodoroSession
│   ├── ai/                         # AiSummary, AiCompanionProfile, AdaptiveUiState
│   └── theme/                      # LivingThemeState, GrowthMemoryArtifact
│
├── repository/                     # Data access layer (one per domain)
│   ├── UserRepository.kt
│   ├── EnemyRepository.kt
│   ├── TrainingRepository.kt
│   ├── FocusRepository.kt
│   ├── AiRepository.kt
│   └── ThemeRepository.kt
│
└── usecase/                        # Business logic (cross-repo orchestration)
    ├── GrowthEngine.kt             # XP calculation, leveling, ability updates
    ├── BattleEngine.kt             # Damage calc, enemy reactions, victory/relapse
    ├── AdaptiveLayoutEngine.kt     # Page strategy generation (local rules + optional AI)
    └── ThemeEngine.kt              # Living theme state transitions
```

### Layer Rules

- **model/**: Pure data, no Android or Compose dependencies
- **repository/**: Wraps SQLDelight DB access, exposes `Flow` for reactivity
- **usecase/**: Pure Kotlin logic, no Compose dependency
- **feature/**: ViewModel + Screen pairs, depends on core/ and usecase/
- Each feature follows: `XxxScreen.kt` + `XxxViewModel.kt`

## Navigation

### Bottom Navigation: 3 Tabs

| Tab | Icon | Content |
|-----|------|---------|
| Home | 🏠 | Dynamic home with adaptive cards, level/XP, today's status, recommended action, active enemy, AI insight, ability radar, streak calendar |
| Growth | ⚡ | Internal segmented control with 3 sub-tabs: Training / Battle / Focus. Swipe between sub-tabs. Each sub-tab has its own screen stack. |
| Summary | 📝 | AI daily summary, growth stats, trends, ability change chart, enemy battle summary, next stage plan |

### Top-Right AI Entry

Every page shows a top-right 🤖 button with AI status badge:
- **Green dot + "AI Connected"**: AI is configured and reachable
- **Orange dot + "Local Mode"**: AI not configured or unreachable

Tapping 🤖 opens AI Config screen containing:
- AI Connection: Base URL, API Key, Model Name, Timeout, Stream toggle, Test Connection
- AI Personality: 5 options with preview, tone intensity slider, proactive reminder level
- AI Permissions: Enable adaptive layout, enable training explanations
- App Settings: Theme style picker, animation intensity, privacy, export/import, delete data

### Growth Sub-Tab Navigation

Internal segmented control at top of Growth tab:
- **Training**: Game list → Game screen (detail)
- **Battle**: Enemy list → Enemy detail / Create enemy
- **Focus**: Pomodoro timer / Focus history

Sub-tab switching resets to list level. Back navigation stays within sub-tab.

## Onboarding Flow

6-step wizard, first launch only:

1. **Welcome**: App intro
2. **Goal Pick**: Select growth directions (focus, memory, agility, self-control, habits)
3. **Growth Space**: Pick base space (Garden, Study, Camp, Star Station, Mountain Hut, Future Lab)
4. **Personality**: Choose AI companion personality (always required — controls local template tone too)
5. **AI Config** *(skippable)*: Set up Base URL, API Key, Model. Skip to enter local-only mode.
6. **First Enemy**: Describe a bad habit → generate enemy (AI if configured, preset template if not)

## Database Schema

13 tables, all created in V0.1. UI uses tables incrementally per version.

### Core Tables

**user_profile**
| Column | Type | Notes |
|--------|------|-------|
| id | TEXT PK | UUID |
| nickname | TEXT | |
| created_at | INTEGER | epoch millis |
| level | INTEGER | |
| xp | INTEGER | |
| growth_points | INTEGER | |
| focus_coins | INTEGER | |
| battle_energy | INTEGER | |
| onboarding_completed | INTEGER | 0/1 |
| selected_goals | TEXT | JSON array |
| selected_space | TEXT | GrowthSpaceType enum value |

**ability_stats**
| Column | Type | Notes |
|--------|------|-------|
| id | TEXT PK | UUID |
| user_id | TEXT FK | → user_profile |
| agility | INTEGER | |
| memory | INTEGER | |
| focus | INTEGER | |
| self_control | INTEGER | |
| reflection | INTEGER | |
| updated_at | INTEGER | epoch millis |

**habit_enemy**
| Column | Type | Notes |
|--------|------|-------|
| id | TEXT PK | UUID |
| user_id | TEXT FK | → user_profile |
| name | TEXT | e.g. "深夜短视频魅影" |
| habit_type | TEXT | |
| description | TEXT | |
| trigger_scene | TEXT | |
| common_causes | TEXT | JSON array |
| hp | INTEGER | current |
| max_hp | INTEGER | |
| attack_power | INTEGER | |
| weakness | TEXT | JSON array |
| replacement_actions | TEXT | JSON array |
| status | TEXT | active/sealed/lurking |
| phase | TEXT | |
| sealed_at | INTEGER | nullable, epoch millis |
| created_at | INTEGER | epoch millis |
| updated_at | INTEGER | epoch millis |

### Activity Tables

**training_session**
| Column | Type | Notes |
|--------|------|-------|
| id | TEXT PK | UUID |
| user_id | TEXT FK | → user_profile |
| type | TEXT | quick_classify/number_echo/distraction_filter |
| difficulty | INTEGER | 1-3 |
| score | INTEGER | |
| accuracy | REAL | 0.0-1.0 |
| reaction_time_ms | INTEGER | |
| duration_seconds | INTEGER | |
| xp_earned | INTEGER | |
| created_at | INTEGER | epoch millis |

**pomodoro_session**
| Column | Type | Notes |
|--------|------|-------|
| id | TEXT PK | UUID |
| user_id | TEXT FK | → user_profile |
| task_title | TEXT | |
| planned_minutes | INTEGER | |
| actual_minutes | INTEGER | |
| status | TEXT | running/paused/completed/abandoned |
| linked_enemy_id | TEXT FK | nullable → habit_enemy |
| xp_earned | INTEGER | |
| created_at | INTEGER | epoch millis |
| completed_at | INTEGER | nullable, epoch millis |

**battle_record**
| Column | Type | Notes |
|--------|------|-------|
| id | TEXT PK | UUID |
| user_id | TEXT FK | → user_profile |
| enemy_id | TEXT FK | → habit_enemy |
| action_type | TEXT | replacement/resist/pomodoro/training/streak/relapse/ignore |
| damage | INTEGER | positive = user dealt, negative = enemy recovered |
| trigger_reason | TEXT | |
| xp_earned | INTEGER | |
| ai_feedback | TEXT | nullable |
| created_at | INTEGER | epoch millis |

### AI & Adaptive Tables

**ai_config**
| Column | Type | Notes |
|--------|------|-------|
| id | TEXT PK | UUID |
| user_id | TEXT FK | → user_profile |
| base_url | TEXT | |
| api_key | TEXT | stored in platform secure storage |
| model_name | TEXT | |
| temperature | REAL | default 0.7 |
| max_tokens | INTEGER | default 2048 |
| stream_enabled | INTEGER | 0/1 |
| proxy_url | TEXT | nullable |
| is_configured | INTEGER | 0/1 |
| created_at | INTEGER | epoch millis |
| updated_at | INTEGER | epoch millis |

**ai_companion_profile**
| Column | Type | Notes |
|--------|------|-------|
| id | TEXT PK | UUID |
| user_id | TEXT FK | → user_profile |
| personality | TEXT | gentle/strict/hot_blooded/analytical/humorous |
| tone_intensity | INTEGER | 1-5 |
| proactive_reminder_level | INTEGER | 1-5 |
| enable_adaptive_layout | INTEGER | 0/1 |
| enable_training_explanation | INTEGER | 0/1 |
| created_at | INTEGER | epoch millis |
| updated_at | INTEGER | epoch millis |

**ai_summary**
| Column | Type | Notes |
|--------|------|-------|
| id | TEXT PK | UUID |
| user_id | TEXT FK | → user_profile |
| type | TEXT | daily/monthly/yearly |
| title | TEXT | |
| content | TEXT | |
| structured_insights | TEXT | JSON |
| personality_used | TEXT | |
| generated_by | TEXT | ai/rule |
| created_at | INTEGER | epoch millis |

### UI & Theme Tables

**adaptive_ui_state**
| Column | Type | Notes |
|--------|------|-------|
| id | TEXT PK | UUID |
| page | TEXT | home/growth_training/growth_battle/growth_focus/summary |
| layout_style | TEXT | |
| component_order | TEXT | JSON array of component IDs |
| primary_message | TEXT | |
| primary_action | TEXT | JSON with type/label/payload |
| reason | TEXT | why this layout was chosen |
| generated_by | TEXT | ai/rule |
| created_at | INTEGER | epoch millis |

**page_interaction_event**
| Column | Type | Notes |
|--------|------|-------|
| id | TEXT PK | UUID |
| page | TEXT | |
| component_id | TEXT | |
| action | TEXT | click/skip/complete/dwell |
| duration_millis | INTEGER | nullable |
| created_at | INTEGER | epoch millis |

**living_theme_state**
| Column | Type | Notes |
|--------|------|-------|
| id | TEXT PK | UUID |
| user_id | TEXT FK | → user_profile |
| base_space | TEXT | garden/study/camp/star_station/mountain_hut/future_lab |
| growth_stage | INTEGER | derived from level |
| energy_state | TEXT | high/medium/low/critical |
| focus_rhythm | TEXT | stable/unstable/inactive |
| battle_mood | TEXT | active/calm/none |
| reflection_depth | INTEGER | 0-10 |
| active_style | TEXT | warm_organic/dark_cyber/soft_playful/minimal_clean |
| active_theme_mode | TEXT | calm_focus/battle_mode/growth_diary/quick_training/low_energy_repair/growth_memorial/focus_stable |
| animation_intensity | INTEGER | 0-3 (0=off, 3=full) |
| updated_at | INTEGER | epoch millis |

### Achievement & Memory Tables

**achievement**
| Column | Type | Notes |
|--------|------|-------|
| id | TEXT PK | UUID |
| user_id | TEXT FK | → user_profile |
| type | TEXT | streak/level/first_enemy/first_pomodoro/first_summary |
| title | TEXT | |
| description | TEXT | |
| unlocked_at | INTEGER | epoch millis |

**habit_reminder**
| Column | Type | Notes |
|--------|------|-------|
| id | TEXT PK | UUID |
| user_id | TEXT FK | → user_profile |
| enemy_id | TEXT FK | → habit_enemy |
| reminder_type | TEXT | fixed_time/scene/risk_prediction/user_request |
| trigger_time | TEXT | HH:mm format, nullable |
| trigger_scene | TEXT | nullable |
| message | TEXT | personality-matched |
| is_active | INTEGER | 0/1 |
| created_at | INTEGER | epoch millis |

**growth_memory_artifact**
| Column | Type | Notes |
|--------|------|-------|
| id | TEXT PK | UUID |
| user_id | TEXT FK | → user_profile |
| type | TEXT | enemy_seal/level_up/first_summary/streak_milestone/space_evolution |
| title | TEXT | |
| description | TEXT | |
| source_event_id | TEXT | nullable |
| visual_token | TEXT | maps to preset visual asset |
| created_at | INTEGER | epoch millis |

## Theme System

### 4 Base Styles

| Style | Key | Palette | Character |
|-------|-----|---------|-----------|
| Warm Organic | `warm_organic` | Earth tones, soft gradients | Nature metaphor, gentle shadows |
| Dark Cyber | `dark_cyber` | Dark backgrounds, neon accents | Game-like energy, glowing elements |
| Soft Playful | `soft_playful` | Pastels, rounded shapes | Friendly, approachable |
| Minimal Clean | `minimal_clean` | Black/white/gray + accent | Data-forward, Swiss design |

User picks base style in settings. AI can recommend style changes based on usage patterns but never auto-switches — user must confirm.

### 7 Living Theme Modes

Overlaid on base style. Affects color saturation, animation intensity, component density, and AI copy tone.

| Mode | Key | Trigger |
|------|-----|---------|
| Calm Focus | `calm_focus` | Default / no strong signal |
| Battle Mode | `battle_mode` | User actively fighting an enemy |
| Growth Diary | `growth_diary` | User completes daily summary |
| Quick Training | `quick_training` | Frequent short training sessions |
| Low Energy Repair | `low_energy_repair` | User skips 3+ tasks in 2 days, expresses fatigue |
| Growth Memorial | `growth_memorial` | Level up or seal enemy (temporary, ~1 day) |
| Focus Stable | `focus_stable` | 3+ completed pomodoros this week |

Mode transitions are gradual, never jarring. Low energy repair mode reduces saturation, slows animations, shows only one minimal action.

### Theme Decision Flow

1. Read user behavior data from DB
2. Local rules compute base theme mode
3. If AI available → AI can recommend mode + explain reasoning
4. Client maps result to preset theme tokens (colors, animations, component density)
5. Theme transitions animate over ~500ms

## Adaptive UI Engine

### Component Pools

Each page has a pool of card components that can be shown in any order:

**Home**: LevelHeader, TodayQuest, ActiveEnemy, PomodoroFocus, RecommendedTraining, AiInsight, GrowthRadar, StreakCalendar, RiskReminder

**Training**: RecommendedTraining, WeaknessFocus, QuickStartTraining, TrainingPrinciple, DifficultyAdjust, RecentTrainingResult

**Battle**: ActiveEnemy, EnemyRiskTimeline, ReplacementAction, BattleChallenge, VictoryProgress, RelapseReflection

**Focus**: SuggestedFocusTask, DurationRecommendation, FocusEnvironmentChecklist, BreakSuggestion, LinkedEnemyDamagePreview, FocusHistoryInsight

**Summary**: DailyInsight, MonthlyPattern, AbilityChange, EnemyBattleSummary, NextStagePlan, PersonalityMessage

### Layout Decision Flow

1. Read last saved AdaptiveUiState for this page from DB
2. Run local rules → compute component order, primary action, message
3. If AI available + adaptive layout enabled → send context, request AI page suggestion
4. Parse AI response → merge with local rules (AI overrides order/message, not safety constraints)
5. If AI fails or returns unparseable → use local rules result
6. Render components in determined order with personality-matched copy
7. Log interaction events (click, skip, complete, dwell) for next adaptation cycle

### Personality Copy Templates

5 personalities with unique templates for encouragement, reminders, and feedback:

| Personality | Key | Tone | Example |
|-------------|-----|------|---------|
| Gentle Companion | `gentle` | Soft, affirming small progress | "今天不用一下子做到完美，先完成3分钟专注 🌿" |
| Strict Coach | `strict` | Direct, goal-focused | "你已连续两天被拖延击中。现在开始15分钟番茄钟。" |
| Hot-blooded Comrade | `hot_blooded` | Energetic, battle-focused | "短视频魅影又在试探你！完成干扰过滤训练，打掉20HP！⚔️" |
| Calm Analyst | `analytical` | Data-driven, pattern-focused | "过去7天23:00后失败率最高，建议22:30提醒。" |
| Humorous Friend | `humorous` | Light, inviting | "拖延领主又探头了，5分钟把它请出去，开始就赢一半 😏" |

Personality affects copy tone only, never game balance (XP, damage, ability values are constant regardless of personality).

## Training Games (V0.1)

### Quick Classify (快速分类) — Agility

- Items appear on screen, user taps the correct category button
- Difficulty L1: 2 categories, 3s/item. L2: 3 categories, 2s/item, mixed types. L3: 4 categories, 1.5s, rule switches mid-game
- Metrics: reaction time, accuracy, streak count
- Duration: 30s–90s rounds
- Rewards: +10–30 XP, agility +1–3

### Number Echo (数字回声) — Memory

- Show digit sequence → hide → user types back in order
- Difficulty L1: 3–4 digits, 3s display. L2: 5–6 digits, 2s display. L3: 7–9 digits, 1.5s, reverse order option
- Metrics: max digits correct, accuracy
- Duration: 5–8 rounds per session
- Rewards: +10–30 XP, memory +1–3

### Distraction Filter (干扰过滤) — Focus

- Moving elements on screen, tap targets, avoid distractors
- Difficulty L1: few elements, slow, 2 types. L2: more, faster, 3 types. L3: dense, fast, similar-looking distractors
- Metrics: hits, false taps, reaction time
- Duration: 30s–60s rounds
- Rewards: +10–30 XP, focus +1–3

### Common Game Lifecycle

1. Pre-game: show principle explanation (personality-matched copy from template)
2. Countdown: 3-2-1
3. Gameplay: timed interaction loop
4. Result screen: score breakdown, XP earned, ability delta, enemy damage (if linked)
5. Post-game: AI or local feedback + next step suggestion

## Enemy & Battle System

### Enemy Creation

**AI path**: User describes habit → LLM generates structured JSON (name, description, weakness, replacements, HP) → safety filter → save to DB

**Local path**: Keyword match to preset template → fill with user input → save to DB

**HP formula**: `base_hp = 100 + (habit_frequency * 20)`, max 300. Sealed enemies return at 60% max_hp.

### Battle Damage

| Action | Damage to Enemy | XP Earned |
|--------|----------------|-----------|
| Complete replacement action | 15 HP | 30 XP |
| Resist habit once | 10 HP | 20 XP |
| Linked pomodoro | 20 HP | 25 XP |
| Recommended training | 12 HP | 10–40 XP |
| 3-day streak of reduced frequency | 25 HP | 50 XP |

### Enemy Counter-Attack

| Condition | Effect |
|-----------|--------|
| User relapses | Enemy recovers 20% max_hp |
| User ignores 3+ reminders | Enemy attack_power +10 |
| User inactive 3+ days | Enemy enters "lurking" status (half damage on return) |

### Victory & Relapse

- HP = 0 → Sealed state (visible but inactive)
- 3+ relapses in 14 days → enemy returns at 60% max_hp
- Sealing triggers `growth_memorial` theme mode (temporary)
- Battle record stores full history with trigger reasons

## Pomodoro Module

1. User creates focus task (title + optional enemy link)
2. Select duration: 15 / 25 / 45 / 60 min or custom
3. Countdown with ring animation + progress bar
4. Actions: pause / give up / complete
5. Complete → +25 XP, Focus Coins, focus ability +1, linked enemy -20 HP
6. Short break (5 min) after each, long break (15 min) after 4 completed
7. Session saved to pomodoro_session table
8. AI/local recommends: task to focus on, duration, best time of day

## AI Agent Architecture

6 local components, no backend dependency:

1. **Context Builder**: Reads from DB, assembles JSON context (profile, abilities, today's sessions, active enemies, recent summaries, interaction events, personality, theme state)

2. **Prompt Manager**: Code-based template strings with `{{placeholders}}` — enemy generation, daily summary, page suggestion, training explanation, personality system prompt

3. **LLM Client**: Uses existing KtorClient. POST to user's `base_url/chat/completions` (OpenAI-compatible format). System prompt = personality + task template. Supports stream and non-stream. The base_url should be the full API root (e.g. `https://api.openai.com/v1`) — the client appends `/chat/completions`.

4. **Response Parser**: Try JSON parse → fallback regex extract → validate required fields per task type → on failure use local rule fallback

5. **Safety Filter**: Block external URLs, medical/diagnostic claims, shaming language, instructions to modify settings/data. Violations stripped, warning logged.

6. **Memory Writer**: Write AI results to DB — enemy → habit_enemy, summary → ai_summary, page suggestion → adaptive_ui_state, feedback → battle_record.ai_feedback. All tagged `generated_by="ai"`.

### AI Request Flow

Trigger → Check AI available? → No → Local Rule Fallback
→ Yes → Build Context → Apply Prompt Template → Call LLM → Parse Response → Safety Filter → Write to DB

All AI calls are async (coroutine), never block UI. User can continue using the app while AI processes.

### Local Rule Fallback

When AI is unavailable, the app uses:
- Preset enemy templates for habit creation
- Fixed summary templates for daily summaries
- Rule-based component ordering (based on recent activity stats)
- Static training principle explanations
- Personality-matched copy from local template strings
- All XP, abilities, pomodoro, training, and battle mechanics run unchanged

## Growth Engine

### XP & Leveling

- Complete 1 mini-game: 10–40 XP
- Complete 1 pomodoro: 25 XP
- Complete 1 replacement action: 30 XP
- Complete daily summary: 20 XP
- 7-day streak bonus: 150 XP

**Level formula**: `nextLevelXp = 100 * level * 1.18`

### Ability Values

5 base abilities, each 0–100 starting at 0:
- Agility: +1–3 per training game (Quick Classify)
- Memory: +1–3 per training game (Number Echo)
- Focus: +1 per pomodoro, +1–3 per training game (Distraction Filter)
- Self-control: +1 per replacement action, +1 per resisted habit
- Reflection: +1 per daily summary, +1 per mood journal entry (future)

### Currency

- **XP**: Total experience for leveling
- **Growth Points**: Unlock themes, skills, enemy stories (future store)
- **Focus Coins**: Earned from pomodoro (future store)
- **Battle Energy**: Earned from training and tasks, spent to challenge enemies

## V0.1 Scope Summary

### Must Have
- KMP project base architecture
- Full database schema (13 tables)
- Onboarding wizard (6 steps)
- AI config screen (top-right entry, skippable)
- 5 AI personalities with local template copy
- 4 base theme styles + 7 living theme modes (local rules only)
- Adaptive UI for Home, Training, Battle, Focus, Summary pages (component ordering + personality copy)
- 3 training games: Quick Classify, Number Echo, Distraction Filter
- Enemy creation (AI + local template paths)
- Battle mechanics (damage, counter-attack, victory, relapse)
- Pomodoro timer with enemy linking
- Daily AI summary (AI + local template)
- Page interaction event recording
- Growth engine (XP, leveling, abilities, currencies)
- Local data storage and export

### Not in V0.1
- AI function calling / tool use
- Monthly/yearly summaries
- Achievement system UI
- Habit reminder notifications
- Growth memory artifact display
- Social features
- Store system
- Complex theme shop
