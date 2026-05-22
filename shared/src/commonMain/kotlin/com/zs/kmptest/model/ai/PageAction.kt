package com.zs.kmptest.model.ai

import kotlinx.serialization.Serializable

@Serializable
data class PageAction(
    val type: String,
    val label: String,
    val payload: Map<String, String> = emptyMap()
)