package com.example.twitter.api



import com.aallam.openai.api.chat.ChatMessage
import com.aallam.openai.api.chat.ChatRole

/**
 * Helper to create ChatMessage objects from Java easily.
 */
fun chatMessage(role: String, content: String): ChatMessage {
    val chatRole = when (role.lowercase()) {
        "system" -> ChatRole.System
        "assistant" -> ChatRole.Assistant
        "user" -> ChatRole.User
        else -> ChatRole.User
    }
    return ChatMessage(role = chatRole, content = content)
}
