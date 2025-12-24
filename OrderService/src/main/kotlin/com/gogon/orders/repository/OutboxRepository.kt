package com.gogon.orders.repository

import com.gogon.orders.domain.OutboxEvent
import org.springframework.data.jpa.repository.JpaRepository

interface OutboxRepository : JpaRepository<OutboxEvent, Long> {
    fun findTop50ByProcessedFalseOrderByIdAsc(): List<OutboxEvent>
}