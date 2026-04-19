package com.example.cvbot.rag

import com.example.cvbot.config.CvBotProperties
import jakarta.annotation.PostConstruct
import org.slf4j.LoggerFactory
import org.springframework.ai.reader.pdf.PagePdfDocumentReader
import org.springframework.ai.transformer.splitter.TokenTextSplitter
import org.springframework.ai.vectorstore.VectorStore
import org.springframework.stereotype.Service

@Service
class CvIngestionService(
    private val vectorStore: VectorStore,
    private val properties: CvBotProperties,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @PostConstruct
    fun ingest() {
        log.info("Ingesting CV from {}", properties.cvResource.description)
        val reader = PagePdfDocumentReader(properties.cvResource)
        val splitter = TokenTextSplitter.builder().build()
        val chunks = splitter.apply(reader.get())
        vectorStore.add(chunks)
        log.info("Ingested {} chunks into vector store", chunks.size)
    }
}
