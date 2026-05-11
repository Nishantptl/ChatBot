package com.example.chatbot.ui.chat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.chatbot.data.local.Message
import com.example.chatbot.ui.theme.ChatBotTheme
import com.halilibo.richtext.commonmark.Markdown
import com.halilibo.richtext.ui.material3.RichText

@Composable
fun MessageBubble(message: Message) {
    val configuration = LocalConfiguration.current
    val maxWidth = configuration.screenWidthDp.dp * 0.75f
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val isUser = message.isFromUser
    
    if (isUser) {
        // User Message: Light Purple Bubble, Right Aligned
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.End
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .widthIn(max = maxWidth)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.material3.LocalContentColor provides Color.Black
                ) {
                    RichText {
                        Markdown(message.text)
                    }
                }
            }
        }
    } else {
        // AI Message: Plain text, Left Aligned
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = maxWidth)
                    .padding(vertical = 5.dp)
            ) {
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.material3.LocalContentColor provides MaterialTheme.colorScheme.onBackground
                ) {
                    RichText {
                        Markdown(message.text)
                    }
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun MessageBubblePreview() {
    ChatBotTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            MessageBubble(
                message = Message(
                    conversationId = 0,
                    text = "Hello! I'm the user. How are you?",
                    isFromUser = true
                )
            )
            MessageBubble(
                message = Message(
                    conversationId = 0,
                    text = "Hello! I'm the AI. I'm doing great, thank you for asking! How can I help you today?",
                    isFromUser = false
                )
            )
        }
    }
}
