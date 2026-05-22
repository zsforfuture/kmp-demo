package com.zs.kmptest.usecase

import com.zs.kmptest.core.adaptiveui.ComponentPool
import com.zs.kmptest.model.ai.AdaptiveUiState
import com.zs.kmptest.model.ai.CompanionPersonality
import com.zs.kmptest.model.ai.PageAction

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
