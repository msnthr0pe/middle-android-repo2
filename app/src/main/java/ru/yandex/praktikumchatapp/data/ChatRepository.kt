package ru.yandex.praktikumchatapp.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.retryWhen
import kotlin.math.pow
import kotlin.time.Duration.Companion.milliseconds

class ChatRepository(
    private val api: ChatApi = ChatApi()
) {

    fun getReplyMessage(): Flow<String> {
        val requestTimeout = 100L
        val timeoutMultiplier = 2
        return api.getReply()
            .retryWhen { cause, attempt ->
                if (cause is Exception) {
                    val currentMultiplier = timeoutMultiplier.toDouble()
                        .pow(attempt.toDouble())
                    val currentTimeout = requestTimeout * currentMultiplier
                    delay(currentTimeout.milliseconds)
                    true
                } else {
                    false
                }
            }
    }
}