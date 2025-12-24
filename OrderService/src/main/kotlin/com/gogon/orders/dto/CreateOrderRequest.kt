package com.gogon.orders.dto

import java.math.BigDecimal

data class CreateOrderRequest(
    val userId: Long,
    val amount: BigDecimal,
    val description: String
)