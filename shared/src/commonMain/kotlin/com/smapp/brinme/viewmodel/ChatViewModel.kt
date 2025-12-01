package com.smapp.brinme.viewmodel

import com.smapp.brinme.data.Message
import com.smapp.brinme.data.User
import com.smapp.brinme.model.ChatModel
import com.smapp.brinme.model.UserModel
import com.smapp.brinme.utils.handleException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.update

@OptIn(kotlin.time.ExperimentalTime::class)
class ChatViewModel(
    private val chatModel: ChatModel,
    private val userModel: UserModel,
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Main)
) {
    private val _chatState = MutableStateFlow(ChatState())
    val chatState: StateFlow<ChatState> = _chatState.asStateFlow()

    private lateinit var chatId: String

    fun initChat(counterparty: User) {
        val userId = getUserId()
        val newChatId = if (userId < counterparty.userId) "${userId}_${counterparty.userId}"
        else "${counterparty.userId}_${userId}"

        if (::chatId.isInitialized && chatId == newChatId) {
            return
        }

        this.chatId = newChatId
        _chatState.update { currentState -> currentState.copy(counterparty = counterparty) }
        collectMessages()
    }

    private fun collectMessages() {
        coroutineScope.launch {
            _chatState.update { it.copy(isLoading = true, error = null) }

            chatModel.getMessages(chatId)
                .catch { e ->
                    _chatState.update {
                        it.copy(error = handleException(e), isLoading = false)
                    }
                }
                .collect { result ->
                    result.fold(
                        onSuccess = { messageList ->
                            _chatState.update {
                                it.copy(
                                    messages = messageList,
                                    isLoading = false,
                                    error = null
                                )
                            }
                        },
                        onFailure = { e ->
                            _chatState.update {
                                it.copy(error = handleException(e), isLoading = false)
                            }
                        }
                    )
                }
        }
    }

    fun sendMessage() {
        val messageText = _chatState.value.currentInput.trim()
        if (messageText.isEmpty()) return

        val message = Message(
            senderId = getUserId(),
            text = messageText,
            timestamp = System.currentTimeMillis()
        )

        _chatState.update { it.copy(currentInput = "") }

        coroutineScope.launch {
            val result = chatModel.sendMessage(chatId, message)

            result.onFailure { e ->
                _chatState.update {
                    it.copy(
                        currentInput = messageText,
                        error = "${e.message}"
                    )
                }
            }
        }
    }

    fun updateInput(newText: String) {
        _chatState.update { it.copy(currentInput = newText) }
    }

    fun getUserId(): String {
        return userModel.getUserId()
    }
}

data class ChatState(
    val messages: List<Message> = emptyList(),
    val counterparty: User? = null,
    val currentInput: String = "",
    val isLoading: Boolean = true,
    val error: String? = null
)