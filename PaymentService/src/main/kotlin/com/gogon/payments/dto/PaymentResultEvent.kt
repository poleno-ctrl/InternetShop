package com.gogon.payments.dto

data class PaymentResultEvent(val orderId: Long, val success: Boolean)