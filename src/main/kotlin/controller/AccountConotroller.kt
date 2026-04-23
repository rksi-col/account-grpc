package org.example.controller

import io.grpc.Status
import io.grpc.StatusException
import org.example.proto.AccountServiceGrpcKt
import org.example.proto.LoginReq
import org.example.proto.LoginResp
import org.example.proto.RegisterReq
import org.example.proto.RegisterResp
import org.example.service.AccountService
import org.mindrot.jbcrypt.BCrypt


class AccountController(
    private val service: AccountService
) : AccountServiceGrpcKt.AccountServiceCoroutineImplBase() {

    override suspend fun register(request: RegisterReq): RegisterResp {
        return try {
            if (request.username.isBlank() || request.password.isBlank()) {
                throw StatusException(Status.INVALID_ARGUMENT.withDescription("Username and password required"))
            }

            val passwordHash = BCrypt.hashpw(request.password, BCrypt.gensalt())
            val accountId = service.register(request.username, passwordHash)

            RegisterResp.newBuilder()
                .setAccountId(accountId)
                .build()

        } catch (e: IllegalStateException) {
            throw StatusException(Status.ALREADY_EXISTS.withDescription(e.message))
        }
    }

    override suspend fun login(request: LoginReq): LoginResp {
        return try {
            val account = service.findAccountByUsername(request.username)
                ?: throw StatusException(Status.NOT_FOUND.withDescription("Account not found"))

            if (!BCrypt.checkpw(request.password, account.password)) {
                throw StatusException(Status.UNAUTHENTICATED.withDescription("Invalid password"))
            }

            LoginResp.newBuilder()
                .setAccountId(account.id)
                .build()

        } catch (e: StatusException) {
            throw e
        }
    }
}