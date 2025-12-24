package com.gogon.orders.repository

import com.gogon.orders.domain.Order
import org.springframework.data.jpa.repository.JpaRepository

interface OrderRepository : JpaRepository<Order, Long>