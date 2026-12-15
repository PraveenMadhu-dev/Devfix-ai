# DevFix AI

DevFix AI is a developer troubleshooting assistant for common Java, Maven, Spring Boot, Docker, database, and environment problems. This first MVP routes a problem to focused specialist playbooks and returns likely causes, diagnostic checks, and verification steps. Recommendations are not executed automatically.

## Requirements

- Java 21+
- Maven 3.9+

## Run locally

```bash
mvn spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080).

Run the tests:

```bash
mvn test
```

## API

`GET /api/health` returns the service status.

`POST /api/troubleshoot` accepts a problem description and optional operating system:

```json
{
  "description": "Spring Boot failed to configure a DataSource: connection refused",
  "operatingSystem": "Linux"
}
```

The response contains the selected specialists, evidence matches, likely causes, recommended next steps, and verification guidance. Descriptions are limited to 10,000 characters and are processed in memory; the app does not persist reports or execute commands.

## Current scope

The specialist coordinator uses transparent keyword-based playbooks as a dependable MVP baseline. It does not call an LLM or claim that a likely cause is confirmed. LLM provider configuration, local environment collection, and automated remediation are future work; any remediation should remain explicitly approval-based.
