package com.gogon.orders.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.gogon.orders.domain.Order
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.messaging.simp.user.SimpUserRegistry
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class WebSocketBroadcastListener(
    private val messagingTemplate: SimpMessagingTemplate,
    private val objectMapper: ObjectMapper,
    private val userRegistry: SimpUserRegistry
) {

    @KafkaListener(topics = ["orders-ws-broadcast"], groupId = "#{T(java.util.UUID).randomUUID().toString()}")
    fun broadcastToLocalUsers(message: String) {
        try {
            val order = objectMapper.readValue(message, Order::class.java)
            val userId = order.userId.toString()
            val instanceId = System.getenv("HOSTNAME") ?: "unknown"

            val user = userRegistry.getUser(userId)

            if (user != null) {
                val destination = "/topic/orders/$userId"

                messagingTemplate.convertAndSend(destination, order)

                println("[$instanceId] User $userId is HERE. Pushed to $destination")
            } else {
                println("[$instanceId] User $userId is NOT here. Skipping.")
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}