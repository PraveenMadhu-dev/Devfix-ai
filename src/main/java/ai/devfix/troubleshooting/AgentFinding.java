package ai.devfix.troubleshooting;

import java.util.List;

public record AgentFinding(
        String agent,
        String evidence,
        String likelyCause,
        List<String> suggestedChecks) {
}
