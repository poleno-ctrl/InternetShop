
package com.gogon.orders.domain
import jakarta.persistence.*
import java.math.BigDecimal

enum class OrderStatus { NEW, FINISHED, CANCELLED }

@Entity
@Table(name = "orders")
data class Order(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val userId: Long,
    val amount: BigDecimal,
    val description: String,
    @Enumerated(EnumType.STRING)
    var status: OrderStatus = OrderStatus.NEW
)