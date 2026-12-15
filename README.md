# DevFix AI

DevFix AI is a developer troubleshooting assistant for common Java, Maven, Spring Boot, Docker, database, and environment problems. A coordinator routes each report to the matching specialist playbooks, correlates their evidence, and returns likely causes, diagnostic checks, and verification steps. Recommendations are never executed automatically.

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
mvn verify
```

## Run with Docker

```bash
mvn --batch-mode package
docker build -t devfix-ai .
docker run --rm -p 8080:8080 devfix-ai
```

Build the JAR before building the image. The runtime image contains only the Java 21 runtime and application artifact, runs as a non-root user, and serves the app on port `8080`.

## API and discovery

| Endpoint | Description |
| --- | --- |
| `GET /api/health` | Service health |
| `GET /api/agents` | Specialist directory and their read-only capabilities |
| `GET /.well-known/devfix-agent.json` | DevFix agent manifest for discovery |
| `POST /api/troubleshoot` | Analyze a problem and return findings |

Example request:

```json
{
  "description": "Spring Boot failed to configure a DataSource: connection refused",
  "operatingSystem": "Linux"
}
```

The response contains the matched specialists, evidence signals, possible causes, recommended next steps, and verification guidance. The coordinator can route a report to multiple specialists; unmatched reports receive triage prompts to gather better evidence.

## How it works

1. The coordinator normalizes the report and evaluates it against six independent specialist playbooks.
2. Each matching specialist returns the signals it matched, a possible cause, and concrete diagnostic checks.
3. The coordinator combines findings, removes duplicate checks, and provides verification steps.

The manifest uses the versioned `devfix-agent-manifest/v1` format; it is a DevFix discovery contract, not a claim of compatibility with an unrelated agent protocol. Specialists currently use transparent, boundary-aware keyword matching—there is no LLM call and a suggested cause is not a confirmed root cause.

## Privacy and safety

- Reports are processed in memory and are not persisted.
- The app does not collect local environment data, call external model providers, or execute commands.
- Recommendations are read-only guidance. Review commands before running them.
- Do not submit passwords, access tokens, private keys, or other secrets in reports.
- Descriptions are limited to 10,000 characters.

LLM provider support, optional local diagnostics, and approval-based remediation are future work. Any environment-changing action must remain explicitly user-approved.
