
package com.gogon.payments.service
import com.gogon.payments.domain.InboxEvent
import com.gogon.payments.repository.InboxRepository
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class PaymentKafkaListener(private val inboxRepo: InboxRepository) {

    @KafkaListener(topics = ["order-created"], groupId = "payment-service")
    @Transactional
    fun listen(record: ConsumerRecord<String, String>) {
        val messageId = record.key()

        if (inboxRepo.existsById(messageId)) return

        inboxRepo.save(InboxEvent(messageId = messageId, payload = record.value()))
    }
}