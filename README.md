# AI Code Review Assistant

Enterprise-grade AI-powered code review system built with Spring Boot 3.3, integrating GitHub Webhooks, OpenAI GPT-4, and SonarQube.

---

## Features

- **PR Analysis** — Trigger full AI analysis of any GitHub Pull Request
- **Code Smell Detection** — Duplication, god classes, poor naming, dead code
- **Security Analysis** — OWASP Top 10, SQL injection, XSS, hardcoded secrets
- **Optimization Suggestions** — Algorithm complexity, N+1 queries, caching opportunities
- **Architecture Review** — SOLID violations, layering issues, design pattern suggestions
- **GitHub Webhook** — Auto-trigger analysis on PR open/synchronize/reopen events
- **SonarQube Integration** — Combine static analysis with AI insights
- **Resilience** — Circuit breaker on OpenAI calls via Resilience4j

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| Framework | Spring Boot 3.3.4 |
| Language | Java 21 |
| Build | Gradle 8.x |
| Database | H2 (in-memory) |
| ORM | Spring Data JPA / Hibernate |
| Security | Spring Security |
| HTTP Client | WebFlux (WebClient) |
| AI | OpenAI GPT-4o |
| Static Analysis | SonarQube |
| Resilience | Resilience4j Circuit Breaker |
| API Docs | SpringDoc OpenAPI 3 / Swagger UI |

---

## Project Structure

```
src/main/java/com/aicodereviewer/
├── AiCodeReviewAssistantApplication.java   # Entry point
├── config/                                  # Spring configs
│   ├── SecurityConfig.java
│   ├── OpenApiConfig.java
│   ├── WebClientConfig.java
│   └── JacksonConfig.java
├── controller/                              # REST controllers (MVC layer)
│   ├── PullRequestController.java
│   ├── RepositoryController.java
│   └── HealthController.java
├── service/                                 # Business logic
│   ├── PullRequestService.java
│   └── RepositoryService.java
├── dao/                                     # Data access layer
│   ├── entity/
│   │   ├── PullRequest.java
│   │   ├── ReviewResult.java
│   │   ├── ReviewComment.java
│   │   └── Repository.java
│   └── repository/
│       ├── PullRequestRepository.java
│       ├── ReviewResultRepository.java
│       └── RepositoryRepository.java
├── dto/                                     # Request/Response objects
│   ├── request/
│   └── response/
├── integration/                             # External integrations
│   ├── github/GitHubApiClient.java
│   ├── openai/OpenAiClient.java
│   ├── openai/PromptBuilder.java
│   └── sonarqube/SonarQubeClient.java
├── webhook/                                 # GitHub webhook handler
│   └── GitHubWebhookController.java
├── exception/                               # Global error handling
│   ├── GlobalExceptionHandler.java
│   ├── ResourceNotFoundException.java
│   ├── IntegrationException.java
│   └── DuplicateResourceException.java
└── util/                                    # Utilities
    ├── ReviewResponseParser.java
    └── WebhookSignatureValidator.java
```

---

## Quick Start

### Prerequisites

- Java 21+
- Gradle 8+ (or use `./gradlew` wrapper)
- GitHub Personal Access Token (for API calls)
- OpenAI API Key

### 1. Clone & Configure

```bash
git clone https://github.com/your-org/ai-code-review-assistant.git
cd ai-code-review-assistant
```

Edit `src/main/resources/application.properties`:

```properties
github.token=ghp_your_github_token_here
github.webhook.secret=your_webhook_secret
openai.api.key=sk-your_openai_key_here
sonarqube.token=your_sonarqube_token     # optional
```

### 2. Build & Run

```bash
./gradlew bootRun
```

App starts at: `http://localhost:8080/api`

### 3. Access Swagger UI

```
http://localhost:8080/api/swagger-ui/index.html
```

### 4. Access H2 Console

```
http://localhost:8080/api/h2-console
JDBC URL: jdbc:h2:mem:aireviewer
Username: sa
Password: password
```

---

## API Endpoints

### Pull Request Analysis

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/v1/pull-requests/analyze` | Trigger synchronous PR analysis |
| `POST` | `/api/v1/pull-requests/analyze/async` | Trigger async PR analysis |
| `GET`  | `/api/v1/pull-requests/{id}` | Get analysis results by ID |
| `GET`  | `/api/v1/pull-requests` | List all analyzed PRs (paginated) |
| `GET`  | `/api/v1/pull-requests/repository/{owner}/{repo}` | PRs by repository |

### Repository Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST`   | `/api/v1/repositories` | Register repository + webhook |
| `GET`    | `/api/v1/repositories` | List registered repositories |
| `GET`    | `/api/v1/repositories/{id}` | Get repository by ID |
| `DELETE` | `/api/v1/repositories/{id}` | Remove repository |

### Webhooks

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/webhooks/github` | GitHub PR webhook receiver |

### System

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/v1/health` | Application health |
| `GET` | `/api/actuator/health` | Spring Boot Actuator |

---

## Example Request

```bash
curl -X POST http://localhost:8080/api/v1/pull-requests/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "owner": "octocat",
    "repo": "hello-world",
    "prNumber": 1,
    "analysisTypes": ["CODE_SMELL", "SECURITY", "OPTIMIZATION", "ARCHITECTURE"]
  }'
```

---

## GitHub Webhook Setup

1. Register your repo via API: `POST /api/v1/repositories`
2. Or manually in GitHub: Settings → Webhooks → Add webhook
   - Payload URL: `https://your-domain.com/api/webhooks/github`
   - Content type: `application/json`
   - Secret: value from `github.webhook.secret`
   - Events: `Pull requests`

---

## Running Tests

```bash
./gradlew test
./gradlew test --info        # verbose
./gradlew jacocoTestReport   # coverage report
```

---

## License

MIT License — see [LICENSE](LICENSE)
  
---
  

[http://localhost:8080/api/swagger-ui/index.html/](http://localhost:8080/api/swagger-ui/index.html/)
  
.  
<img width="1734" height="1005" alt="image" src="https://github.com/user-attachments/assets/f61fcd2f-da6f-41bd-aae5-4d49fec04d7e" />
  
<img width="1444" height="731" alt="image" src="https://github.com/user-attachments/assets/b6205aa2-3e37-4901-aa9b-c98adf5067b4" />
  
<img width="1462" height="861" alt="image" src="https://github.com/user-attachments/assets/7b472092-a74c-41f0-a438-e24d0bcaf017" />
  
<img width="1461" height="661" alt="image" src="https://github.com/user-attachments/assets/4cec8593-b5d0-48d2-a2da-b4570ca6de55" />
  
<img width="1459" height="637" alt="image" src="https://github.com/user-attachments/assets/a6e09d87-a33c-4871-970d-03c1cd968044" />
  
<img width="1476" height="879" alt="image" src="https://github.com/user-attachments/assets/7ad4a90c-12a0-418a-9fcf-c65a11e0d297" />


