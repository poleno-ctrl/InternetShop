package com.gogon.payments.repository

import com.gogon.payments.domain.InboxEvent
import org.springframework.data.jpa.repository.JpaRepository

interface InboxRepository : JpaRepository<InboxEvent, String> {
    fun findTop50ByProcessedFalse(): List<InboxEvent>
}