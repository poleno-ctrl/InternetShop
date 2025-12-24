
package com.gogon.orders.service
import com.gogon.orders.repository.OutboxRepository
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class OutboxScheduler(
    private val outboxRepo: OutboxRepository,
    private val kafkaTemplate: KafkaTemplate<String, String>
) {
    @Scheduled(fixedDelay = 500)
    @Transactional
    fun processOutbox() {
        val events = outboxRepo.findTop50ByProcessedFalseOrderByIdAsc()
        events.forEach { event ->
            kafkaTemplate.send("order-created", event.aggregateId, event.payload)
            event.processed = true
            outboxRepo.save(event)
        }
    }
}