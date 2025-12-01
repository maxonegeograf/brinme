package com.smapp.brinme.model

import com.smapp.brinme.data.Message

actual class ChatModel {
    actual suspend fun getMessages(chatId: String): Result<List<Message>> {
        TODO("Not yet implemented")
    }

    actual suspend fun sendMessage(message: Message): Result<Unit> {
        TODO("Not yet implemented")
    }
}