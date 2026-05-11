package com.example.chatbot.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val conversationId: Int,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFromUser: Boolean
)
