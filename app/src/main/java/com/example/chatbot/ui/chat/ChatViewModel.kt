package com.example.chatbot.ui.chat

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chatbot.data.local.Message
import com.example.chatbot.data.local.MessageDao
import com.google.ai.client.generativeai.GenerativeModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val messageDao: MessageDao,
    private val generativeModel: GenerativeModel
) : ViewModel() {

    // Expose messages from DB directly as a StateFlow
    val messages: StateFlow<List<Message>> = messageDao.getAllMessages()
        .map { it.toList() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _isTyping = MutableStateFlow(false)
    val isTyping: StateFlow<Boolean> = _isTyping.asStateFlow()

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        
        viewModelScope.launch {
            // Save user message
            val userMsg = Message(text = text, isFromUser = true)
            messageDao.insertMessage(userMsg)
            
            // Show typing indicator
            _isTyping.value = true
            
            try {
                // Insert placeholder AI message
                var aiMsgText = ""
                val placeholderMsg = Message(text = aiMsgText, isFromUser = false)
                val aiMsgId = messageDao.insertMessage(placeholderMsg).toInt()
                
                // Stream AI response
                val responseStream = generativeModel.generateContentStream(text)
                
                responseStream.collect { chunk ->
                    // Hide typing indicator once we receive the first chunk
                    _isTyping.value = false
                    
                    chunk.text?.let { textChunk ->
                        aiMsgText += textChunk
                        // Update the message in the DB
                        messageDao.insertMessage(Message(id = aiMsgId, text = aiMsgText, isFromUser = false))
                    }
                }
            } catch (e: Exception) {
                _isTyping.value = false
                val errorMsg = Message(text = "Error generating response. Please try again.", isFromUser = false)
                Log.e("ChatViewModel", "Error generating response", e   )
                messageDao.insertMessage(errorMsg)
            }
        }
    }
}
