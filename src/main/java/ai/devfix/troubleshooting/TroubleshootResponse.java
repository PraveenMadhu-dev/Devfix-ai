package ai.devfix.troubleshooting;

import java.util.List;

public record TroubleshootResponse(
        String summary,
        String operatingSystem,
        List<String> technologies,
        List<AgentFinding> findings,
        List<String> nextSteps,
        List<String> verification) {
}
