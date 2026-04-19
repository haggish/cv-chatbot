# CV Chatbot

A Spring Boot 4 + Kotlin + Spring AI 2.0 chatbot that answers questions about
a candidate's CV. Uses RAG over a PDF CV with an in-memory vector store,
Anthropic Claude as the main assistant, and a locally-run embedding model.

## Stack

- Spring Boot 4.0.5
- Kotlin 2.2.x (JVM target 21)
- Spring AI 2.0.0-M4 (milestone — see caveat below)
- Anthropic Claude (main assistant) + OpenAI (reserved for guard layer)
- Local sentence-transformers embeddings (no API cost)
- `SimpleVectorStore` (in-memory, swap for PGVector/Chroma in prod)

## Prerequisites

- JDK 21+
- An Anthropic API key
- An OpenAI API key (wired in config; used once you add the guard layer)
- Your CV as a text-based PDF

## Setup

1. Drop your CV at `src/main/resources/cv/my-cv.pdf`.
2. Edit `cv-bot.candidate-name` in `src/main/resources/application.yml`.
3. Export API keys:

   ```bash
   export ANTHROPIC_API_KEY=sk-ant-...
   export OPENAI_API_KEY=sk-...
   ```

4. Run it:

   ```bash
   ./gradlew bootRun
   ```

   (You'll need to add the Gradle wrapper first: `gradle wrapper` with a
   local Gradle install, or generate one via `gradle init`.)

## Try it

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -H "X-Session-Id: test-1" \
  -d '{"message": "What is the most recent role?"}'
```

## What's NOT included yet

This is the happy-path scaffold. The following defense layers were designed
but not yet implemented — add them incrementally:

- `InputGuard` — cheap LLM classifier that runs before the main call
- `EmptyContextAdvisor` — short-circuits when RAG retrieval returns nothing
- `InputValidator` — regex/length checks for obvious injection patterns
- `RateLimitFilter` — Bucket4j-based per-session rate limiting
- Adversarial test suite — YAML-driven attack cases + assertion harness

## Caveat on versions

Spring AI 2.0 is at **M4** (milestone, not GA) as of April 2026. The API
can shift between milestones — expect occasional builder or advisor rename.
Check `https://docs.spring.io/spring-ai/reference/upgrade-notes.html` when
you bump versions. For production use, either pin to a specific milestone
and wait for GA, or stay on Spring Boot 3.5 + Spring AI 1.1.

If Gradle can't resolve the Spring AI starters, verify the current artifact
IDs against the Spring AI Getting Started docs — they've been renamed a
few times across milestones.

## Layout

```
src/main/kotlin/com/example/cvbot/
├── CvBotApplication.kt
├── config/
│   ├── CvBotProperties.kt
│   ├── VectorStoreConfig.kt
│   └── ChatClientConfig.kt
├── chat/
│   └── ChatController.kt
└── rag/
    └── CvIngestionService.kt

src/main/resources/
├── application.yml
├── prompts/
│   └── system-prompt.st
└── cv/
    └── my-cv.pdf  (you provide)
```
