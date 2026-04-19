package com.example.cvbot.config

import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor
import org.springframework.ai.chat.memory.ChatMemory
import org.springframework.ai.chat.memory.MessageWindowChatMemory
import org.springframework.ai.chat.model.ChatModel
import org.springframework.ai.vectorstore.SearchRequest
import org.springframework.ai.vectorstore.VectorStore
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.io.ClassPathResource

@Configuration
class ChatClientConfig {

    @Bean
    fun chatMemory(): ChatMemory =
        MessageWindowChatMemory.builder()
            .maxMessages(10)
            .build()

    @Bean
    fun assistantChatClient(
        @Qualifier("anthropicChatModel") model: ChatModel,
        vectorStore: VectorStore,
        chatMemory: ChatMemory,
        properties: CvBotProperties,
    ): ChatClient = ChatClient.builder(model)
        .defaultSystem { spec ->
            spec.text(ClassPathResource("prompts/system-prompt.st"))
                .param("candidate_name", properties.candidateName)
        }
        .defaultAdvisors(
            MessageChatMemoryAdvisor.builder(chatMemory).build(),
            QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(
                    SearchRequest.builder()
                        .topK(properties.rag.topK)
                        .similarityThreshold(properties.rag.similarityThreshold)
                        .build()
                )
                .build(),
        )
        .build()
}
