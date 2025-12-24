package com.gogon.orders.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Service

@Service
class PaymentResultListener(
    private val orderService: OrderService,
    private val objectMapper: ObjectMapper
) {

    @KafkaListener(topics = ["payment-result"], groupId = "order-service-db-worker")
    fun handleResult(message: String) {
        try {
            val event = objectMapper.readValue(message, PaymentResultEvent::class.java)
            orderService.processPaymentResult(event.orderId, event.success)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

data class PaymentResultEvent(val orderId: Long, val success: Boolean)