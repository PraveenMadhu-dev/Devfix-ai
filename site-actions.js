const KNOWLEDGE_BASE = [
  {
    id: "java",
    name: "Java specialist",
    terms: ["java", "jdk", "jre", "java_home", "unsupportedclassversionerror", "class file version", "classfile"],
    cause: "The active JDK may not match the project’s required Java version, or JAVA_HOME may point to a different installation.",
    checks: [
      "Run `java -version` and `javac -version` to compare the active runtime and compiler.",
      "Check the required Java version in the project build configuration.",
      "Confirm JAVA_HOME points to the intended JDK and its bin directory is on PATH.",
    ],
  },
  {
    id: "maven",
    name: "Maven specialist",
    terms: ["maven", "mvn", "pom.xml", "could not resolve", "dependencyresolution", "dependency resolution", "artifact"],
    cause: "A dependency may be unavailable, cached with a failed resolution, or incompatible with another declared version.",
    checks: [
      "Run `mvn -U dependency:tree` to inspect versions and retry resolution.",
      "Check the artifact coordinates and repository configuration in pom.xml and settings.xml.",
      "Review the first 'Could not resolve' line for the repository or artifact that failed.",
    ],
  },
  {
    id: "spring_boot",
    name: "Spring Boot specialist",
    terms: ["spring boot", "springboot", "applicationcontext", "beancreation", "failed to configure", "springapplication"],
    cause: "Startup may be blocked by bean configuration, a missing property, a port conflict, or an unavailable downstream service.",
    checks: [
      "Read the first 'Caused by' section in the startup log; later exceptions are often consequences.",
      "Check active Spring profiles and required values in application configuration.",
      "If a port is occupied, identify the process before changing the server port.",
    ],
  },
  {
    id: "docker",
    name: "Docker specialist",
    terms: ["docker", "container", "dockerfile", "compose", "image pull", "cannot connect to the docker daemon"],
    cause: "The container engine may be stopped, or the container may use the wrong port, network, or image configuration.",
    checks: [
      "Run `docker ps` and `docker compose ps` to check engine and container state.",
      "Inspect `docker compose logs <service>` for the earliest service error.",
      "For service-to-service traffic, use the Compose service name and container port rather than localhost.",
    ],
  },
  {
    id: "database",
    name: "Database specialist",
    terms: ["jdbc", "datasource", "sqlstate", "postgres", "postgresql", "mysql", "database", "connection refused", "authentication failed"],
    cause: "The database endpoint, credentials, availability, or network path may not match the application configuration.",
    checks: [
      "Verify the configured host, port, database name, and active profile.",
      "Check the database is running and reachable from the application runtime.",
      "Confirm credentials without sharing their values in logs or support requests.",
    ],
  },
  {
    id: "environment",
    name: "Environment specialist",
    terms: ["path", "command not found", "not recognized as", "permission denied", "no such file", "environment variable", "exec format error"],
    cause: "A required tool may be missing from PATH, an environment variable may be unset, or the current user may lack access.",
    checks: [
      "Check the command with `which <tool>` on macOS/Linux or `where <tool>` on Windows.",
      "Check only whether required environment variables are set; avoid exposing secret values.",
      "Confirm the current user has permission to access the file or executable.",
    ],
  },
];

function matchesTerm(text, term) {
  const escaped = term.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
  return new RegExp(`(^|[^\\p{L}\\p{N}])${escaped}($|[^\\p{L}\\p{N}])`, "u").test(text);
}

export function analyzeIssue({ description, operatingSystem = "Not specified", domain }) {
  if (typeof description !== "string" || !description.trim()) {
    return { ok: false, reason: "Describe the issue before requesting a diagnosis." };
  }
  if (description.length > 10_000) {
    return { ok: false, reason: "Description must be 10,000 characters or fewer." };
  }
  const normalized = description.toLocaleLowerCase("en-US");
  if (domain === "coordinator") {
    return {
      ok: true,
      operatingSystem: String(operatingSystem || "Not specified").slice(0, 60),
      domains: KNOWLEDGE_BASE.filter((entry) => entry.terms.some((term) => matchesTerm(normalized, term)))
        .map((entry) => entry.id),
      note: "Domain matches are evidence signals, not a confirmed root cause.",
    };
  }
  const specialist = KNOWLEDGE_BASE.find((entry) => entry.id === domain);
  if (!specialist) {
    return { ok: false, reason: "Choose a supported troubleshooting domain." };
  }
  const evidence = specialist.terms.filter((term) => matchesTerm(normalized, term)).slice(0, 5);
  return {
    ok: true,
    agent: specialist.name,
    operatingSystem: String(operatingSystem || "Not specified").slice(0, 60),
    evidence: evidence.map((term) => `Matched: ${term}`),
    likelyCause: specialist.cause,
    suggestedChecks: specialist.checks,
    confidence: evidence.length ? "signals-found" : "no-domain-signal",
  };
}

export function registerActions(actions) {
  actions.register({
    name: "analyze_issue",
    description: "Read-only local diagnostic lookup. Returns domain matches or a specialist playbook using only the issue text and selected environment. Does not send data to another service or execute commands.",
    effect: "read",
    inputSchema: {
      type: "object",
      additionalProperties: false,
      required: ["description", "domain"],
      properties: {
        description: { type: "string", minLength: 1, maxLength: 10_000 },
        operatingSystem: { type: "string", maxLength: 60 },
        domain: {
          type: "string",
          enum: ["coordinator", "java", "maven", "spring_boot", "docker", "database", "environment"],
        },
      },
    },
    execute: analyzeIssue,
  });
}
