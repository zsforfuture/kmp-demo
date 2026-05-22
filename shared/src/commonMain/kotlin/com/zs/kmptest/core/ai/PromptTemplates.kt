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
