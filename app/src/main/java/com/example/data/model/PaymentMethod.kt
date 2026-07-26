package com.example.data.model

enum class PaymentType {
    BKASH,
    NAGAD,
    ROCKET,
    BANK
}

data class PaymentMethod(
    val id: String = "",
    val name: String = "", // e.g., "bKash Personal", "Nagad Send Money"
    val type: PaymentType = PaymentType.BKASH,
    val accountName: String = "",
    val accountNumber: String = "",
    val instructions: String = "",
    val qrCodeUrl: String = "",
    val enabled: Boolean = true
)
