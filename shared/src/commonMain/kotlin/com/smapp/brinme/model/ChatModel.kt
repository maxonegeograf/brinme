package com.smapp.brinme.model

import com.smapp.brinme.data.Message
import kotlinx.coroutines.flow.Flow

expect class ChatModel {
    fun getMessages(chatId: String): Flow<Result<List<Message>>>
    suspend fun sendMessage(chatId: String, message: Message): Result<Unit>
}