
package com.gogon.payments.domain
import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "accounts")
data class Account(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val userId: Long,
    var balance: BigDecimal,

    @Version
    val version: Long = 0
)

@Entity
@Table(name = "inbox_events")
data class InboxEvent(
    @Id
    val messageId: String,
    var processed: Boolean = false,
    @Column(columnDefinition = "TEXT")
    val payload: String
)

@Entity
@Table(name = "payment_outbox")
data class PaymentOutboxEvent(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val type: String,
    val payload: String,
    var processed: Boolean = false
)