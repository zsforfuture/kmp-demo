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