package com.gogon.orders.dto

import java.math.BigDecimal

data class OrderRequest(
    val userId: Long,
    val amount: BigDecimal,
    val description: String
)