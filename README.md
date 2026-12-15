# DevFix AI

DevFix AI is a browser-based multi-agent troubleshooting website for Java, Maven, Spring Boot, Docker, databases, and developer environments. It publishes a declarative network in `devfix.network.json` and `agent-manifest.json`, runs the coordinator and six specialists in the browser, and provides visitor-owned provider/model/key settings.

## Open Agentic Web artifacts

The site publishes a data-only network, authored in `devfix.hocon`, as `devfix.network.json`. `agent-manifest.json` identifies the network and front agent; `links.json` is the peer link map. `.well-known/nsdeploy.json` and `.well-known/nsdeploy-agent.json` provide optional discovery metadata. The graph exposes a read-only local diagnostic action.

The manifest defaults to Otari’s OpenAI-compatible endpoint and `alibaba/qwen3.8-flash`; no publisher key is included. Visitors bring their own compatible provider URL, model, and key. The key stays in this origin’s browser storage and is sent only to the selected inference router. The coordinator can optionally contact Shutdown Clerk about public-repository vendor-change research after displaying the destination and request and getting the visitor’s approval. No provider key is sent to the peer; its response is untrusted evidence.

The project uses standard HTML, CSS, JavaScript modules, and JSON with a first-party browser runtime. It does not bundle the challenge reference runtime or claim to implement every optional protocol feature. Artifact conventions follow the published `nsdeploy` profile. See the [Open Agentic Web minimum specification](https://github.com/cognizant-ai-labs/agentic-web/blob/main/docs/worldwide_agentic_web_mvp_spec.md).

**Interoperability status:** the local network, manifest, BYOK flow, and user-approved peer-contact UI are implemented. The first-party runtime has not been verified against an independent spec-compliant peer network; cross-site network loading and cross-origin artifact CORS remain incomplete. Do not treat the current build as a verified conforming submission.

## Requirements

- Java 21+
- Maven 3.9+

## Run locally

```bash
mvn spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080).

Open **AI model settings** and enter a CORS-enabled OpenAI-compatible router URL, model name, and your own key. Do not use a production API key on a shared browser origin. Local HTTP is only for local development; public deployment must use HTTPS.

The site can also be hosted statically from the repository root. Serve the HTML, CSS, JavaScript modules, `agent-manifest.json`, network JSON, `links.json`, and `.well-known` files as public GET resources. Cross-origin agent sites require CORS on public artifacts.

GitHub Pages is not enabled for this repository yet; the setup request was denied by repository integration permissions. Enable Pages for the `develop` branch with the repository root as the source, then verify the public pages and CORS headers before submission.

The Spring Boot app still exposes `GET /api/health`, `GET /api/agents`, and `POST /api/troubleshoot`; these legacy endpoints are not the browser runtime.

## Tests

```bash
npm test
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

1. The browser runs `devfix_coordinator` using the provider selected by the visitor.
2. The coordinator calls the local `analyze_issue` action to obtain deterministic domain matches, then delegates to matching specialist agents.
3. Specialists return local playbook evidence, likely causes, checks, and verification guidance; the coordinator synthesizes an answer.

The website's own diagnostic action uses transparent, boundary-aware keyword matching. LLM-generated text is not evidence that a root cause has been confirmed.

## Privacy and safety

- Reports are sent to the visitor's selected LLM provider and are not persisted by DevFix.
- The diagnostic action processes report text in the browser; it does not collect environment data or execute commands.
- BYOK does not protect a key from other JavaScript executing on this origin. Use provider spending limits and clear saved credentials when done.
- Recommendations are read-only guidance. Review commands before running them.
- Do not submit passwords, access tokens, private keys, or other secrets in reports.
- Descriptions are limited to 10,000 characters.

## Significant update for submission

The first version was a server-side, keyword-only API prototype. This rework adds a public Agentic Web manifest and declarative multi-agent graph, a browser-executed coordinator and six domain specialists, a local read-only diagnostic action, BYOK settings, explicit peer-contact consent, static artifact hosting, and graph/runtime tests. The prototype was committed as `012d959`, the first UI/API expansion as `0a6c591`, and this rework is underway on `develop`, all dated 2026-12-15. Compare these dates with the official Submission Period before claiming eligibility.

Otari is an optional inference provider; Shutdown Clerk is an optional peer network. No provider SDK or third-party dataset is included. Use these services only under their current terms; the visitor controls their provider account.
