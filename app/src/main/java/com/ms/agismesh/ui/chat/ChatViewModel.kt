package com.ms.agismesh.ui.chat

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ms.agismesh.domain.model.Message
import com.ms.agismesh.domain.repository.MeshRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repository: MeshRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Retrieve the target contact ID passed via Jetpack Navigation arguments
    private val contactId: String = checkNotNull(savedStateHandle["contactId"])

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.getMessagesForContact(contactId).collect { messageList ->
                _messages.value = messageList
            }
        }
    }

    fun sendMessage(content: String) {
        if (content.isBlank()) return

        viewModelScope.launch(Dispatchers.IO) {
            val newMessage = Message(
                messageId = UUID.randomUUID().toString(),
                contactId = contactId,
                content = content.trim(),
                timestamp = System.currentTimeMillis(),
                isSender = true,
                status = 0 // Pending transmission
            )
            repository.saveMessage(newMessage)
        }
    }
}