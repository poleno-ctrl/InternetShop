
package com.gogon.payments.service
import com.fasterxml.jackson.databind.ObjectMapper
import com.gogon.payments.domain.PaymentOutboxEvent
import com.gogon.payments.dto.OrderCreatedEvent
import com.gogon.payments.dto.PaymentResultEvent
import com.gogon.payments.repository.*
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class InboxProcessor(
    private val inboxRepo: InboxRepository,
    private val accountRepo: AccountRepository,
    private val outboxRepo: PaymentOutboxRepository,
    private val objectMapper: ObjectMapper
) {

    @Scheduled(fixedDelay = 500)
    @Transactional
    fun processInbox() {
        val events = inboxRepo.findTop50ByProcessedFalse()
        events.forEach { event ->
            val order = objectMapper.readValue(event.payload, OrderCreatedEvent::class.java)
            val account = accountRepo.findByUserId(order.userId)

            var success = false
            if (account != null && account.balance >= order.amount) {
                account.balance = account.balance.subtract(order.amount)
                accountRepo.save(account)
                success = true
            }

            val resPayload = objectMapper.writeValueAsString(PaymentResultEvent(order.orderId, success))
            outboxRepo.save(PaymentOutboxEvent(type = "PAYMENT_RESULT", payload = resPayload))

            event.processed = true
            inboxRepo.save(event)
        }
    }
}