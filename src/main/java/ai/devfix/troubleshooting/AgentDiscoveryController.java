package ai.devfix.troubleshooting;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/.well-known")
public class AgentDiscoveryController {
    private final TroubleshootingService troubleshootingService;

    public AgentDiscoveryController(TroubleshootingService troubleshootingService) {
        this.troubleshootingService = troubleshootingService;
    }

    @GetMapping("/devfix-agent.json")
    public AgentManifest manifest() {
        List<String> capabilities = List.of(
                "issue-triage",
                "specialist-routing",
                "diagnostic-guidance",
                "verification-steps");
        return new AgentManifest(
                "DevFix AI",
                "A read-only troubleshooting coordinator for common developer environment issues.",
                "0.1.0",
                "1",
                "/",
                "devfix-agent-manifest/v1",
                capabilities,
                troubleshootingService.agents());
    }
}
