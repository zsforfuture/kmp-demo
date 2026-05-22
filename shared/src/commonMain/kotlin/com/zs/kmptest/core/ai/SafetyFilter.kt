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
