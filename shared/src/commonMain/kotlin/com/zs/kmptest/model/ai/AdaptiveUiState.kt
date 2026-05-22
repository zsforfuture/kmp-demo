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