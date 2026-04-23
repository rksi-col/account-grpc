package org.example

import io.grpc.ServerBuilder
import org.example.controller.AccountController
import org.example.migrations.MigrationService
import org.example.repository.AccountRepository
import org.example.service.AccountService
import org.postgresql.ds.PGSimpleDataSource
import javax.sql.DataSource

fun main() {
    val dataSource = createDataSource()
    val migrationService = MigrationService(dataSource)
    migrationService.migrate()

    val repository = AccountRepository(dataSource)
    val service = AccountService(repository)
    val controller = AccountController(service)

    val server = ServerBuilder.forPort(50052)
        .addService(controller)
        .build()

    server.start()
    println("Account Service started on port 50052")

    Runtime.getRuntime().addShutdownHook(Thread {
        server.shutdown()
        server.awaitTermination()
    })

    server.awaitTermination()
}

fun createDataSource(): DataSource {
    return PGSimpleDataSource().apply {
        setURL("jdbc:postgresql://localhost:5433/postgres")
        user = "postgres"
        password = "postgres"
    }
}

