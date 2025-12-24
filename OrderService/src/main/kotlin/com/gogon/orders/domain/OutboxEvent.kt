
package com.gogon.orders.domain
import jakarta.persistence.*

@Entity
@Table(name = "outbox_events")
data class OutboxEvent(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val aggregateId: String,
    val type: String,
    val payload: String,
    var processed: Boolean = false
)