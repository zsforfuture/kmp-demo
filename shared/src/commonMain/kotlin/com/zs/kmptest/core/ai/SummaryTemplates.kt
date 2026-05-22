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
