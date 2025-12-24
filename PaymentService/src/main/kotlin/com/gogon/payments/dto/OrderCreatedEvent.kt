package com.gogon.payments.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import java.math.BigDecimal

@JsonIgnoreProperties(ignoreUnknown = true)
data class OrderCreatedEvent(
    @JsonProperty("id")
    val orderId: Long,

    val userId: Long,
    val amount: BigDecimal
)