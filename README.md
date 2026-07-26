# Spring AI + Vertex AI Gemini

Minimal Spring Boot app demonstrating [Spring AI](https://docs.spring.io/spring-ai/reference/)'s `ChatClient` wired to Google Cloud **Vertex AI Gemini**.

## Concepts

### ChatClient vs ChatModel
- `ChatModel` is the low-level abstraction talking to the provider (here, `VertexAiGeminiChatModel`). Auto-configured as a bean by the `spring-ai-starter-model-vertex-ai-gemini` starter based on `application.yaml`.
- `ChatClient` is the fluent, high-level API you actually call (`.prompt().user(...).call().content()`). Inject `ChatClient.Builder` and `.build()` it — see `SpringAiVertexApplication.java`.

### Configuration property tree
Spring AI binds config using two separate `@ConfigurationProperties` prefixes, which is why the YAML nesting matters:

| Prefix | Class | Covers |
|---|---|---|
| `spring.ai.vertex.ai.gemini` | `VertexAiGeminiConnectionProperties` | `project-id`, `location`, `credentials-uri`, `api-endpoint`, `scopes`, `transport` |
| `spring.ai.vertex.ai.gemini.chat` | `VertexAiGeminiChatProperties` | `chat.options.*` (model, temperature, etc.) |

`chat` **must** be nested *inside* `gemini` in the YAML (same indent level as `project-id`), not a sibling of it — otherwise the key resolves to the wrong prefix, gets silently ignored, and Spring AI falls back to its built-in default model instead of erroring.

### Valid model names (spring-ai 1.1.8 / `VertexAiGeminiChatModel.ChatModel`)
`gemini-1.5-pro`, `gemini-1.5-flash`, `gemini-2.0-flash`, `gemini-2.0-flash-light`, `gemini-2.5-pro`, `gemini-2.5-flash`.

## Configuration

`src/main/resources/application.yaml`:
```yaml
spring:
  ai:
    vertex:
      ai:
        gemini:
          project-id: ${VERTEX_AI_PROJECT_ID}
          location: us-central1
          chat:
            options:
              model: gemini-2.5-flash
```

`project-id` has no default here, so `VERTEX_AI_PROJECT_ID` **must** be set at runtime.

## Prerequisites: gcloud auth

Requires the [gcloud CLI](https://cloud.google.com/sdk/docs/install) installed, and Application Default Credentials with Vertex AI access on the target project:

```bash
gcloud config set project <PROJECT_ID>
gcloud auth application-default login <ACCOUNT>
```

This writes credentials that the app picks up automatically (equivalent to setting `GOOGLE_APPLICATION_CREDENTIALS`).

## Running

```bash
export VERTEX_AI_PROJECT_ID=<your-gcp-project-id>
./mvnw spring-boot:run
```

Or packaged:
```bash
./mvnw clean package -DskipTests
VERTEX_AI_PROJECT_ID=<your-gcp-project-id> java -jar target/spring-ai-vertex-0.0.1-SNAPSHOT.jar
```

## Troubleshooting

**`NOT_FOUND: Publisher model ... was not found or your project does not have access to it`**
- Confirm the YAML nesting above is correct (misconfigured `chat` block silently defaults the model).
- Confirm the model name is one of the valid ones listed above.
- If it still fails with a valid model/config: the GCP project needs the Vertex AI API enabled and Model Garden access/billing for Gemini — this is a project-permissions issue, not a Spring config issue.
