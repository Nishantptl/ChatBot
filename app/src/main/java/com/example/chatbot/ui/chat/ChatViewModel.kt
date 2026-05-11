package com.example.chatbot.ui.chat

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chatbot.data.local.Message
import com.example.chatbot.data.local.MessageDao
import com.google.ai.client.generativeai.GenerativeModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val messageDao: MessageDao,
    private val generativeModel: GenerativeModel
) : ViewModel() {

    private val _currentConversationId = MutableStateFlow<Int?>(null)
    val currentConversationId = _currentConversationId.asStateFlow()

    val conversations: StateFlow<List<com.example.chatbot.data.local.Conversation>> = messageDao.getAllConversations()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val messages: StateFlow<List<Message>> = _currentConversationId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList())
        else messageDao.getMessagesForConversation(id)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _isTyping = MutableStateFlow(false)
    val isTyping: StateFlow<Boolean> = _isTyping.asStateFlow()

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        
        viewModelScope.launch {
            // Ensure we have a conversation
            var convoId = _currentConversationId.value
            if (convoId == null) {
                // Create new conversation with a temporary title
                val tempTitle = if (text.length > 20) text.take(20) + "..." else text
                val newConvo = com.example.chatbot.data.local.Conversation(title = tempTitle)
                convoId = messageDao.insertConversation(newConvo).toInt()
                _currentConversationId.value = convoId
                
                // Generate a proper summary title in the background
                launch {
                    try {
                        val prompt = "Generate a very short (max 5 words) descriptive title for a chat that starts with this message: \"$text\". Return only the title text, no quotes or extra words."
                        val response = generativeModel.generateContent(prompt)
                        val realTitle = response.text?.trim()?.removeSurrounding("\"")
                        if (!realTitle.isNullOrBlank()) {
                            messageDao.insertConversation(com.example.chatbot.data.local.Conversation(id = convoId, title = realTitle))
                        }
                    } catch (e: Exception) {
                        Log.e("ChatViewModel", "Failed to generate AI title", e)
                    }
                }
            }

            // Save user message
            val userMsg = Message(text = text, isFromUser = true, conversationId = convoId)
            messageDao.insertMessage(userMsg)
            
            // Show typing indicator
            _isTyping.value = true
            
            try {
                // Insert placeholder AI message
                var aiMsgText = ""
                val placeholderMsg = Message(text = aiMsgText, isFromUser = false, conversationId = convoId)
                val aiMsgId = messageDao.insertMessage(placeholderMsg).toInt()
                
                // Stream AI response
                val responseStream = generativeModel.generateContentStream(text)
                
                responseStream.collect { chunk ->
                    // Hide typing indicator once we receive the first chunk
                    _isTyping.value = false
                    
                    chunk.text?.let { textChunk ->
                        aiMsgText += textChunk
                        // Update the message in the DB
                        messageDao.insertMessage(Message(id = aiMsgId, text = aiMsgText, isFromUser = false, conversationId = convoId))
                    }
                }
            } catch (e: Exception) {
                _isTyping.value = false
                val errorMsg = Message(text = "Error generating response. Please try again.", isFromUser = false, conversationId = convoId)
                Log.e("ChatViewModel", "Error generating response", e   )
                messageDao.insertMessage(errorMsg)
            }
        }
    }

    fun createNewChat() {
        _currentConversationId.value = null
    }

    fun deleteCurrentChat() {
        val convoId = _currentConversationId.value ?: return
        viewModelScope.launch {
            messageDao.deleteMessagesForConversation(convoId)
            messageDao.deleteConversation(convoId)
            _currentConversationId.value = null
        }
    }

    fun selectConversation(id: Int) {
        _currentConversationId.value = id
    }
}
