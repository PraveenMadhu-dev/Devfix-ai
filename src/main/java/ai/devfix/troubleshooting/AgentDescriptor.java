package ai.devfix.troubleshooting;

import java.util.List;

public record AgentDescriptor(
        String id,
        String name,
        String description,
        List<String> expertise,
        String endpoint,
        String mode) {
}
