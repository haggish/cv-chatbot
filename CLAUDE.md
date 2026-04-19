# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
# Build
./gradlew build

# Run (requires env vars)
export ANTHROPIC_API_KEY=sk-ant-...
export OPENAI_API_KEY=sk-...
./gradlew bootRun

# Run tests
./gradlew test

# Run a single test class
./gradlew test --tests "com.example.cvbot.SomeTest"
```

Test the running API:
```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -H "X-Session-Id: test-1" \
  -d '{"message": "What is the most recent role?"}'
```

## Architecture

Spring Boot + Kotlin chatbot that answers questions about a candidate's CV using RAG (Retrieval-Augmented Generation).

**Startup flow — `CvIngestionService` (`@PostConstruct`)**
1. Reads `classpath:cv/my-cv.pdf` (configurable via `cv-bot.cv-resource`)
2. Splits into chunks with `TokenTextSplitter`
3. Embeds locally via sentence-transformers (no API cost)
4. Loads into in-memory `SimpleVectorStore`

**Request flow — `POST /api/chat`**
1. `ChatController` receives `{ message }` + `X-Session-Id` header
2. Delegates to the `assistantChatClient` Spring bean
3. Two advisors run: `MessageChatMemoryAdvisor` (10-message window per session) and `QuestionAnswerAdvisor` (RAG: top-k=4, similarity=0.6)
4. **Anthropic Claude Sonnet 4.5** generates the final answer
5. Returns `{ answer }`

**OpenAI (gpt-4o-mini) is wired in but unused** — reserved for a future cheap input-guard classifier layer.

## Key Files

| File | Purpose |
|------|---------|
| `src/main/resources/prompts/system-prompt.st` | StringTemplate system prompt — controls scope, grounding, anti-injection |
| `src/main/resources/cv/my-cv.pdf` | The CV to chat about (must be text-based, not scanned) |
| `src/main/resources/application.yml` | Model names, RAG params, candidate name |
| `config/CvBotProperties.kt` | Typed config bound from `cv-bot.*` YAML keys |
| `config/ChatClientConfig.kt` | Wires advisors, system prompt, and model into the `ChatClient` |

## Configuration

```yaml
cv-bot:
  candidate-name: "Jane Doe"     # Used in system prompt
  cv-resource: "classpath:cv/my-cv.pdf"
  rag:
    top-k: 4
    similarity-threshold: 0.6
```

Required env vars: `ANTHROPIC_API_KEY`, `OPENAI_API_KEY`.

## Dependencies & Versioning

- Spring AI **2.0.0-M4** (milestone — APIs may shift; check [upgrade notes](https://docs.spring.io/spring-ai/reference/upgrade-notes.html))
- Spring Boot 4.0.5, Kotlin 2.2.21, JDK 21
- Embeddings run locally via `spring-ai-transformers` (no external embedding API)

## Planned but Not Yet Implemented

Per the README, these defense layers are scaffolded but missing:
- `InputGuard` — cheap LLM classifier before main model
- `EmptyContextAdvisor` — short-circuit when retrieval returns nothing
- `InputValidator` — regex/length checks
- `RateLimitFilter` — Bucket4j per-session rate limiting
- Adversarial YAML test suite
