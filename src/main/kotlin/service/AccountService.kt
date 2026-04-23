package org.example.service

import org.example.domain.Account
import org.example.repository.AccountRepository

interface Service{
    fun register(username: String, password: String): Long
    fun findAccountByUsername(username: String): Account?
}

class AccountService(
    private val repository: AccountRepository
): Service {
    override fun register(username: String, password: String): Long {
        val existing = repository.findAccountByUsername(username)
        if (existing != null) {
            throw IllegalStateException("Username already exists")
        }
        return repository.createAccount(username, password)
    }

    override fun findAccountByUsername(username: String): Account? {
        return repository.findAccountByUsername(username)
    }
}