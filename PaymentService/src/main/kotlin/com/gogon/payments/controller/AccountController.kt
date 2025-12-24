package com.gogon.payments.controller

import com.gogon.payments.domain.Account
import com.gogon.payments.service.AccountService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal

data class CreateAccountRequest(val userId: Long)
data class DepositRequest(val amount: BigDecimal)

@RestController
@RequestMapping("/api/payments/accounts")
class AccountController(private val service: AccountService) {

    @PostMapping
    fun create(@RequestBody req: CreateAccountRequest): ResponseEntity<Any> {
        return try {
            val account = service.createAccount(req.userId)
            ResponseEntity.ok(account)
        } catch (e: IllegalArgumentException) {
            ResponseEntity.status(409).body(e.message)
        }
    }

    @PostMapping("/{userId}/deposit")
    fun deposit(@PathVariable userId: Long, @RequestBody req: DepositRequest): ResponseEntity<Account> {
        return try {
            ResponseEntity.ok(service.deposit(userId, req.amount))
        } catch (e: RuntimeException) {
            ResponseEntity.notFound().build()
        }
    }

    @GetMapping("/{userId}")
    fun getBalance(@PathVariable userId: Long): ResponseEntity<Account> {
        return try {
            ResponseEntity.ok(service.getBalance(userId))
        } catch (e: RuntimeException) {
            ResponseEntity.notFound().build()
        }
    }
}