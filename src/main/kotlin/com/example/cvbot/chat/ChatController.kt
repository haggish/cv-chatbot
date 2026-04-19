package com.example.cvbot.chat

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.chat.memory.ChatMemory
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/chat")
class ChatController(
    private val assistant: ChatClient,
) {

    @PostMapping
    fun chat(
        @RequestBody @Valid request: ChatRequest,
        @RequestHeader("X-Session-Id") sessionId: String,
    ): ChatResponse {
        val answer = assistant.prompt()
            .user(request.message)
            .advisors { it.param(ChatMemory.CONVERSATION_ID, sessionId) }
            .call()
            .content()
            ?: "I couldn't generate a response."
        return ChatResponse(answer)
    }
}

data class ChatRequest(
    @field:NotBlank
    @field:Size(max = 2000)
    val message: String,
)

data class ChatResponse(
    val message: String,
)
