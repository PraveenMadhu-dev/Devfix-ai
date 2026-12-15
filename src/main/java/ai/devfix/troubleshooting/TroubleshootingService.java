package ai.devfix.troubleshooting;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

@Service
public class TroubleshootingService {
    private static final int MAX_DESCRIPTION_LENGTH = 10_000;

    private final List<Specialist> specialists = List.of(
            new Specialist(
                    "java",
                    "Java specialist",
                    "Diagnoses JDK selection, runtime/compiler mismatches, and Java compatibility errors.",
                    List.of("JDK", "JAVA_HOME", "runtime compatibility"),
                    List.of("java", "jdk", "jre", "java_home", "unsupportedclassversionerror",
                            "class file version", "classfile"),
                    "The selected JDK may not match the Java version required by the project, or JAVA_HOME may point to a different installation.",
                    List.of(
                            "Run `java -version` and `javac -version` to compare the active runtime and compiler.",
                            "Check the project's required Java version in its build configuration.",
                            "Confirm JAVA_HOME points to the intended JDK and that its bin directory is on PATH.")),
            new Specialist(
                    "maven",
                    "Maven specialist",
                    "Investigates Maven dependency resolution, build failures, and repository configuration.",
                    List.of("dependency resolution", "Maven builds", "repositories"),
                    List.of("maven", "mvn", "pom.xml", "could not resolve", "dependencyresolution",
                            "dependency resolution", "artifact"),
                    "A dependency may be unavailable, cached with a failed resolution, or incompatible with another declared version.",
                    List.of(
                            "Run `mvn -U dependency:tree` to inspect versions and retry resolution.",
                            "Check the artifact coordinates and repository configuration in pom.xml and settings.xml.",
                            "Review the first 'Could not resolve' line for the repository or artifact that failed.")),
            new Specialist(
                    "spring-boot",
                    "Spring Boot specialist",
                    "Triages Spring Boot startup, bean wiring, profiles, and application configuration.",
                    List.of("startup failures", "bean creation", "application configuration"),
                    List.of("spring boot", "springboot", "applicationcontext", "beancreation",
                            "failed to configure", "springapplication", "port 8080"),
                    "Application startup may be blocked by a bean configuration, missing property, port conflict, or a downstream service that is unavailable.",
                    List.of(
                            "Read the first 'Caused by' section in the startup log; later exceptions are often consequences.",
                            "Check active Spring profiles and required values in application configuration.",
                            "If the port is occupied, identify the process using it before changing the server port.")),
            new Specialist(
                    "docker",
                    "Docker specialist",
                    "Checks container lifecycle, image configuration, and Docker networking symptoms.",
                    List.of("containers", "images", "container networking"),
                    List.of("docker", "container", "dockerfile", "compose", "image pull",
                            "cannot connect to the docker daemon"),
                    "The container engine may be stopped, or the container may be using the wrong port, network, or image configuration.",
                    List.of(
                            "Run `docker ps` and `docker compose ps` to check engine and container state.",
                            "Inspect `docker compose logs <service>` for the earliest service error.",
                            "For service-to-service traffic, use the Compose service name and container port rather than localhost.")),
            new Specialist(
                    "database",
                    "Database specialist",
                    "Investigates database connectivity, JDBC configuration, and authentication symptoms.",
                    List.of("JDBC", "connectivity", "database configuration"),
                    List.of("jdbc", "datasource", "sqlstate", "postgres", "postgresql", "mysql",
                            "database", "connection refused", "authentication failed"),
                    "The database endpoint, credentials, availability, or network path may not match the application's configuration.",
                    List.of(
                            "Verify the configured host, port, database name, and active profile.",
                            "Check that the database is running and reachable from the application's runtime environment.",
                            "Confirm credentials are valid without sharing them in logs or support requests.")),
            new Specialist(
                    "environment",
                    "Environment specialist",
                    "Checks tool availability, PATH configuration, permissions, and environment variables.",
                    List.of("PATH", "environment variables", "permissions"),
                    List.of("path", "command not found", "not recognized as", "permission denied",
                            "no such file", "environment variable", "exec format error"),
                    "A required tool may be missing from PATH, an environment variable may be unset, or the current user may lack access.",
                    List.of(
                            "Check the command with `which <tool>` on macOS/Linux or `where <tool>` on Windows.",
                            "Print only the name and presence of required environment variables; avoid exposing secret values.",
                            "Confirm the current user has permission to access the file or executable.")));

    public List<AgentDescriptor> agents() {
        return specialists.stream().map(Specialist::descriptor).toList();
    }

    public TroubleshootResponse analyze(TroubleshootRequest request) {
        String description = request.description() == null ? "" : request.description().trim();
        if (description.isEmpty()) {
            throw new IllegalArgumentException("Describe the issue before requesting a diagnosis.");
        }
        if (description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException("Description must be 10,000 characters or fewer.");
        }

        String normalized = description.toLowerCase(Locale.ROOT);
        List<AgentFinding> findings = specialists.stream()
                .filter(specialist -> specialist.matches(normalized))
                .map(specialist -> specialist.toFinding(description))
                .toList();

        if (findings.isEmpty()) {
            findings = List.of(new AgentFinding(
                    "Triage coordinator",
                    "No known Java, build, framework, container, database, or environment pattern was detected.",
                    "There is not enough context to identify a likely technical domain yet.",
                    List.of(
                            "Include the exact command or action that failed and the first complete error message.",
                            "Mention your operating system and relevant runtime or tool versions.",
                            "Remove tokens, passwords, and private URLs before sharing logs.")));
        }

        List<String> technologies = findings.stream().map(AgentFinding::agent).toList();
        List<String> nextSteps = findings.stream()
                .flatMap(finding -> finding.suggestedChecks().stream())
                .distinct()
                .limit(6)
                .toList();
        List<String> verification = List.of(
                "Repeat the original command or action after each change, one change at a time.",
                "Confirm the original error is gone and the application or build reaches its expected healthy state.",
                "If it still fails, capture the new first error and the relevant tool versions.");

        String summary = findings.size() == 1
                ? "A likely " + findings.getFirst().agent().replace(" specialist", "") + " issue was identified."
                : "Potentially related issues were found across " + findings.size() + " troubleshooting areas.";

        return new TroubleshootResponse(
                summary,
                normalizeOperatingSystem(request.operatingSystem()),
                technologies,
                findings,
                nextSteps,
                verification);
    }

    private String normalizeOperatingSystem(String operatingSystem) {
        if (operatingSystem == null || operatingSystem.isBlank()) {
            return "Not specified";
        }
        return operatingSystem.trim();
    }

    private record Specialist(
            String id,
            String name,
            String description,
            List<String> expertise,
            List<String> keywords,
            String likelyCause,
            List<String> checks) {
        private boolean matches(String description) {
            return keywords.stream().anyMatch(keyword -> containsTerm(description, keyword));
        }

        private AgentFinding toFinding(String description) {
            String evidence = keywords.stream()
                    .filter(keyword -> containsTerm(description, keyword))
                    .limit(4)
                    .map(keyword -> "`" + keyword + "`")
                    .reduce((first, second) -> first + ", " + second)
                    .orElse("related error context");
            return new AgentFinding(name, "Matched signals: " + evidence, likelyCause, checks);
        }

        private AgentDescriptor descriptor() {
            return new AgentDescriptor(id, name, description, expertise, "/api/troubleshoot", "read-only");
        }

        private boolean containsTerm(String description, String keyword) {
            String expression = "(?<![\\p{L}\\p{N}])" + Pattern.quote(keyword.toLowerCase(Locale.ROOT))
                    + "(?![\\p{L}\\p{N}])";
            return Pattern.compile(expression).matcher(description.toLowerCase(Locale.ROOT)).find();
        }
    }
}
