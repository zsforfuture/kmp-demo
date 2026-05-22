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

    fun matchTemplate(userDescription: String, userId: String): HabitEnemy {
        val matched = templates.firstOrNull { t ->
            t.keyword.any { userDescription.contains(it) }
        } ?: templates[1] // fallback to 拖延领主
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
