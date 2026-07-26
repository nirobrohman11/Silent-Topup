package com.example.data.model

enum class OrderStatus {
    PENDING,
    PROCESSING,
    COMPLETED,
    CANCELLED
}

enum class PaymentStatus {
    PENDING_VERIFICATION,
    VERIFIED,
    REJECTED
}

data class Order(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val gameId: String = "",
    val gameTitle: String = "",
    val packageId: String = "",
    val packageTitle: String = "",
    val amountBdt: Double = 0.0,
    val playerId: String = "",
    val serverId: String = "",
    val paymentMethodId: String = "",
    val paymentMethodName: String = "",
    val trxId: String = "",
    val screenshotUrl: String = "",
    val orderStatus: OrderStatus = OrderStatus.PENDING,
    val paymentStatus: PaymentStatus = PaymentStatus.PENDING_VERIFICATION,
    val isAvailable: Boolean = false,
    val isSold: Boolean = false,
    val rejectionReason: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
