
package com.gogon.orders.controller
import com.gogon.orders.domain.Order
import com.gogon.orders.dto.OrderRequest
import com.gogon.orders.service.OrderService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/orders")
class OrderController(private val service: OrderService) {
    @PostMapping
    fun create(@RequestBody req: OrderRequest) = service.createOrder(req)

    @GetMapping
    fun getAll() = service.getAllOrders()

    @GetMapping("/{id}")
    fun getOrder(@PathVariable id: Long): ResponseEntity<Order> {
        return service.getOrderById(id)
            .map { ResponseEntity.ok(it) }
            .orElse(ResponseEntity.notFound().build())
    }
}