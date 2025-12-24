package com.gogon.orders.dto

import java.math.BigDecimal

data class OrderCreatedEvent(
    val orderId: Long,
    val userId: Long,
    val amount: BigDecimal
)