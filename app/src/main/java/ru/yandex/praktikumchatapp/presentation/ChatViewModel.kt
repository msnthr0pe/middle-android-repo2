package ru.yandex.praktikumchatapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.yandex.praktikumchatapp.data.ChatRepository

class ChatViewModel(
    val isWithReplies: Boolean = true
) : ViewModel() {

    private val repository = ChatRepository()

    private val _chatState = MutableStateFlow(
        ChatState(
            messages = emptyList(),
            shouldShowKeyboard = false,
        )
    )

    val chatState = _chatState.asStateFlow()

    init {
        viewModelScope.launch {
            while (isWithReplies) {
                repository.getReplyMessage().collect { response ->
                    _chatState.update { chatState ->
                        ChatState(
                            messages = chatState.messages + Message.OtherMessage(response),
                            shouldShowKeyboard = true,
                        )
                    }
                }
            }
        }
    }

    fun sendMyMessage(messageText: String) {
        _chatState.update { chatState ->
            chatState.copy(messages = chatState.messages + Message.MyMessage(messageText))
        }
    }
}