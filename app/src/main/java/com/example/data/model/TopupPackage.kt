package com.example.data.model

data class TopupPackage(
    val id: String = "",
    val gameId: String = "",
    val title: String = "",
    val amount: String = "",
    val priceBdt: Double = 0.0,
    val originalPriceBdt: Double = 0.0,
    val description: String = "",
    val badgeTag: String = "", // e.g. "HOT", "POPULAR", "BEST VALUE", "DISCOUNT"
    val imageUrl: String = "",
    val active: Boolean = true
)
