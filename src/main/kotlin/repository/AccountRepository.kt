package org.example.repository

import org.example.domain.Account
import org.flywaydb.core.internal.database.base.Database
import java.sql.ResultSet
import javax.sql.DataSource

interface Repository{
    fun createAccount(username: String, password: String): Long
    fun findAccountById(id: Long): Account?
    fun findAccountByUsername(username: String): Account?
}

class AccountRepository(private val dataSource: DataSource) : Repository {
    override fun createAccount(username: String, password: String): Long {
        dataSource.connection.use { conn ->
            val sql = """
                INSERT INTO accounts (username, password)
                 VALUES (?, ?)
                 RETURNING id
            """.trimIndent()

            return conn.prepareStatement(sql).use { stmt ->
                stmt.setString(1, username)
                stmt.setString(2, password)
                stmt.executeQuery().use { rs ->
                    if(rs.next()) rs.getLong(1)
                    else throw IllegalStateException("Failed to create a new account")
                }
            }
        }
    }

    override fun findAccountById(id: Long): Account? {
        dataSource.connection.use { conn ->
            val sql = """
                SELECT * FROM accounts WHERE id = ?;
            """.trimIndent()

            return conn.prepareStatement(sql).use { stmt ->
                stmt.setLong(1, id)
                stmt.executeQuery().use { rs ->
                    if(rs.next()) mapToAccount(rs)
                    else null
                }
            }
        }
    }

    override fun findAccountByUsername(username: String): Account? {
        dataSource.connection.use { conn ->
            val sql = """
                SELECT * FROM accounts WHERE username = ?;
            """.trimIndent()

            return conn.prepareStatement(sql).use { stmt ->
                stmt.setString(1, username)
                stmt.executeQuery().use { rs ->
                    if(rs.next()) mapToAccount(rs)
                    else null
                }
            }
        }
    }

    private fun mapToAccount(rs: ResultSet): Account? {
        return Account(
            id = rs.getLong("id"),
            username = rs.getString("username"),
            password = rs.getString("password")
        )
    }
}