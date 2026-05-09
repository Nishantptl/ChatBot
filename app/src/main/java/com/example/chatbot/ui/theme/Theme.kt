package com.example.chatbot.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ChatDarkColorScheme = darkColorScheme(
    primary = UserBubbleLightPurple,
    secondary = InputBackgroundDark,
    background = ChatBackgroundDark,
    surface = ChatBackgroundDark,
    onPrimary = Color.Black,
    onSecondary = TextPrimaryWhite,
    onBackground = TextPrimaryWhite,
    onSurface = TextPrimaryWhite,
    surfaceVariant = InputBackgroundDark,
    onSurfaceVariant = TextSecondaryGray
)

@Composable
fun ChatBotTheme(
    // Force dark theme to match the reference image
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = ChatDarkColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}