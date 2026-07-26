package com.example.data.model

data class Game(
    val id: String = "",
    val title: String = "",
    val categoryId: String = "mobile_games",
    val categoryName: String = "Mobile Games",
    val iconUrl: String = "",
    val bannerUrl: String = "",
    val description: String = "",
    val requiresPlayerId: Boolean = true,
    val requiresServerId: Boolean = false,
    val serverIdLabel: String = "Server ID / Zone ID",
    val active: Boolean = true,
    val isFeatured: Boolean = true,
    val sortOrder: Int = 0
)
