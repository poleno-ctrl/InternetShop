package com.gogon.payments.repository

import com.gogon.payments.domain.PaymentOutboxEvent
import org.springframework.data.jpa.repository.JpaRepository

interface PaymentOutboxRepository : JpaRepository<PaymentOutboxEvent, Long> {
    fun findTop50ByProcessedFalseOrderByIdAsc(): List<PaymentOutboxEvent>
}