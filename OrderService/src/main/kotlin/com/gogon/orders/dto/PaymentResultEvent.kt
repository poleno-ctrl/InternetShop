package com.gogon.orders.dto

data class PaymentResultEvent(
    val orderId: Long,
    val success: Boolean
)