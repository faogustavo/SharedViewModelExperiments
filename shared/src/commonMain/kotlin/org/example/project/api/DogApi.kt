package org.example.project.api

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.http.encodedPath
import io.ktor.http.takeFrom
import io.ktor.serialization.kotlinx.json.json
import org.example.project.api.response.ListAllBreedsResponse
import co.touchlab.kermit.Logger as KermitLogger
import io.ktor.client.plugins.logging.Logger as KtorLogger

class DogApi(
    private val log: KermitLogger,
) {
    private val client =
        HttpClient {
            expectSuccess = true
            install(ContentNegotiation) {
                json()
            }
            install(Logging) {
                logger =
                    object : KtorLogger {
                        override fun log(message: String) {
                            log.v { message }
                        }
                    }

                level = LogLevel.INFO
            }
            install(HttpTimeout) {
                val timeout = 30000L
                connectTimeoutMillis = timeout
                requestTimeoutMillis = timeout
                socketTimeoutMillis = timeout
            }
        }

    suspend fun listAll(): ListAllBreedsResponse {
        log.d { "Fetching Breeds from network" }
        return client
            .get {
                dogs("api/breeds/list/all")
            }.body()
    }

    private fun HttpRequestBuilder.dogs(path: String) {
        url {
            takeFrom("https://dog.ceo/")
            encodedPath = path
        }
    }
}
