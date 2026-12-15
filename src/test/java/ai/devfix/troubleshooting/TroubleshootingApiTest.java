package ai.devfix.troubleshooting;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TroubleshootingApiTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void publishesAgentManifestAndAgentDirectory() throws Exception {
        mockMvc.perform(get("/.well-known/devfix-agent.json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.protocol").value("devfix-agent-manifest/v1"))
                .andExpect(jsonPath("$.agents.length()").value(6));

        mockMvc.perform(get("/api/agents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].mode").value("read-only"));
    }

    @Test
    void servesStaticOpenAgentNetworkArtifacts() throws Exception {
        mockMvc.perform(get("/agent-manifest.json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.networks[0].name").value("devfix_ai"))
                .andExpect(jsonPath("$.networks[0].front_man").value("devfix_coordinator"));

        mockMvc.perform(get("/devfix.network.json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tools.length()").value(8))
                .andExpect(jsonPath("$.front_man").value("devfix_coordinator"));

        mockMvc.perform(get("/links.json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(1));

        mockMvc.perform(get("/.well-known/nsdeploy.json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.protocol").value("nsdeploy-link/v1"));
    }

    @Test
    void returnsStructuredDiagnosisAndClientErrorForBlankInput() throws Exception {
        mockMvc.perform(post("/api/troubleshoot")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Spring Boot DataSource JDBC connection refused","operatingSystem":"Linux"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.findings.length()").value(2))
                .andExpect(jsonPath("$.verification.length()").value(3));

        mockMvc.perform(post("/api/troubleshoot")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"   "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Describe the issue before requesting a diagnosis."));
    }
}
