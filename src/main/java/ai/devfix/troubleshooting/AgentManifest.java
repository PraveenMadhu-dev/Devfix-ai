package ai.devfix.troubleshooting;

import java.util.List;

public record AgentManifest(
        String name,
        String description,
        String version,
        String manifestVersion,
        String homepage,
        String protocol,
        List<String> capabilities,
        List<AgentDescriptor> agents) {
}
