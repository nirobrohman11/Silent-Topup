package com.example.data.model

data class Banner(
    val id: String = "",
    val imageUrl: String = "",
    val title: String = "",
    val subTitle: String = "",
    val actionUrl: String = "",
    val active: Boolean = true
)

data class Notice(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val date: String = "",
    val isImportant: Boolean = true
)

data class Announcement(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class AppSettings(
    val appName: String = "Silent Topup",
    val adminUsername: String = "nirob11@#",
    val adminPasswordHash: String = "nirobtopup11@", // We will support secure hash and plaintext fallback comparison
    val supportWhatsapp: String = "+8801700000000",
    val supportTelegram: String = "@NirobTopupSupport",
    val noticeTicker: String = "⚡ Instant Top-Up Service Available 24/7! Fast delivery in 2-5 minutes."
)
