package com.gogon.payments.service

import com.gogon.payments.domain.Account
import com.gogon.payments.repository.AccountRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Service
class AccountService(private val repo: AccountRepository) {

    @Transactional
    fun createAccount(userId: Long): Account {
        if (repo.findByUserId(userId) != null) {
            throw IllegalArgumentException("Account already exists for this user")
        }
        return repo.save(Account(userId = userId, balance = BigDecimal.ZERO))
    }

    @Transactional
    fun deposit(userId: Long, amount: BigDecimal): Account {
        val account = repo.findByUserId(userId)
            ?: throw RuntimeException("Account not found")

        account.balance = account.balance.add(amount)
        return repo.save(account)
    }

    fun getBalance(userId: Long): Account {
        return repo.findByUserId(userId)
            ?: throw RuntimeException("Account not found")
    }
}