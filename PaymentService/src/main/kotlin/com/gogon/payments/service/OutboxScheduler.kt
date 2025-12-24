package com.gogon.payments.service

import com.gogon.payments.repository.PaymentOutboxRepository
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class OutboxScheduler(
    private val outboxRepo: PaymentOutboxRepository,
    private val kafkaTemplate: KafkaTemplate<String, String>
) {

    @Scheduled(fixedDelay = 500)
    @Transactional
    fun processOutbox() {
        val events = outboxRepo.findTop50ByProcessedFalseOrderByIdAsc()

        events.forEach { event ->
            kafkaTemplate.send("payment-result", event.payload)

            event.processed = true
            outboxRepo.save(event)
        }
    }
}