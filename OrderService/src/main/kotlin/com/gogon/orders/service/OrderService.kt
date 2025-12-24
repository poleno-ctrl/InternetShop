package com.gogon.orders.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.gogon.orders.domain.Order
import com.gogon.orders.domain.OrderStatus
import com.gogon.orders.domain.OutboxEvent
import com.gogon.orders.dto.OrderRequest
import com.gogon.orders.repository.OrderRepository
import com.gogon.orders.repository.OutboxRepository
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.Optional

@Service
class OrderService(
    private val orderRepo: OrderRepository,
    private val outboxRepo: OutboxRepository,
    private val objectMapper: ObjectMapper,
    private val kafkaTemplate: KafkaTemplate<String, String>
) {

    @Transactional
    fun createOrder(req: OrderRequest): Order {
        val order = Order(
            userId = req.userId,
            amount = req.amount,
            description = req.description,
            status = OrderStatus.NEW
        )
        val savedOrder = orderRepo.save(order)

        val event = OutboxEvent(
            aggregateId = savedOrder.id.toString(),
            type = "ORDER_CREATED",
            payload = objectMapper.writeValueAsString(savedOrder)
        )
        outboxRepo.save(event)

        return savedOrder
    }

    fun getAllOrders(): List<Order> = orderRepo.findAll()

    fun getOrderById(id: Long): Optional<Order> = orderRepo.findById(id)

    @Transactional
    fun processPaymentResult(orderId: Long, success: Boolean) {
        val orderOptional = orderRepo.findById(orderId)

        if (orderOptional.isPresent) {
            val order = orderOptional.get()
            val newStatus = if (success) OrderStatus.FINISHED else OrderStatus.CANCELLED

            if (order.status != newStatus) {
                order.status = newStatus
                orderRepo.save(order)

                val orderJson = objectMapper.writeValueAsString(order)
                kafkaTemplate.send("orders-ws-broadcast", orderJson)
            }
        } else {
            println("WARN: Received payment result for missing Order ID: $orderId. Skipping to avoid loop.")
        }
    }
}