package ai.devfix.troubleshooting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class TroubleshootingServiceTest {
    private final TroubleshootingService service = new TroubleshootingService();

    @Test
    void identifiesRelatedSpringAndDatabaseSpecialists() {
        TroubleshootResponse response = service.analyze(new TroubleshootRequest(
                "Spring Boot failed to configure a DataSource; JDBC connection refused.",
                "Linux"));

        assertThat(response.technologies())
                .contains("Spring Boot specialist", "Database specialist");
        assertThat(response.findings()).hasSize(2);
        assertThat(response.findings())
                .anySatisfy(finding -> assertThat(finding.evidence()).contains("`spring boot`"));
        assertThat(response.operatingSystem()).isEqualTo("Linux");
        assertThat(response.nextSteps()).isNotEmpty();
        assertThat(response.verification()).isNotEmpty();
    }

    @Test
    void returnsTriageGuidanceWhenNoSpecialistMatches() {
        TroubleshootResponse response = service.analyze(new TroubleshootRequest(
                "My editor window is unexpectedly small.",
                null));

        assertThat(response.findings()).singleElement()
                .extracting(AgentFinding::agent)
                .isEqualTo("Triage coordinator");
        assertThat(response.operatingSystem()).isEqualTo("Not specified");
    }

    @Test
    void doesNotMatchJavaSpecialistOnJavaScriptSubstring() {
        TroubleshootResponse response = service.analyze(new TroubleshootRequest(
                "My JavaScript dev server is returning an unexpected response.",
                null));

        assertThat(response.findings()).singleElement()
                .extracting(AgentFinding::agent)
                .isEqualTo("Triage coordinator");
    }

    @Test
    void publishesDiscoverableReadOnlySpecialists() {
        assertThat(service.agents())
                .hasSize(6)
                .allSatisfy(agent -> {
                    assertThat(agent.endpoint()).isEqualTo("/api/troubleshoot");
                    assertThat(agent.mode()).isEqualTo("read-only");
                });
    }

    @Test
    void rejectsBlankOrOversizedDescriptions() {
        assertThatThrownBy(() -> service.analyze(new TroubleshootRequest("  ", null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Describe the issue");
        assertThatThrownBy(() -> service.analyze(new TroubleshootRequest("x".repeat(10_001), null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("10,000");
    }
}
