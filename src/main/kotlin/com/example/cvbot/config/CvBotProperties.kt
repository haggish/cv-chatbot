package com.example.cvbot.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.core.io.Resource

@ConfigurationProperties(prefix = "cv-bot")
data class CvBotProperties(
    val candidateName: String,
    val cvResource: Resource,
    val rag: Rag,
) {
    data class Rag(
        val topK: Int = 4,
        val similarityThreshold: Double = 0.6,
    )
}
