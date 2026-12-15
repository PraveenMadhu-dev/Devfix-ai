import assert from "node:assert/strict";
import { readFile } from "node:fs/promises";
import test from "node:test";

import { validateNetwork } from "../runtime.js";
import { analyzeIssue } from "../site-actions.js";

const manifest = JSON.parse(await readFile(new URL("../agent-manifest.json", import.meta.url), "utf8"));
const network = JSON.parse(await readFile(new URL("../devfix.network.json", import.meta.url), "utf8"));
const authoringNetwork = JSON.parse(await readFile(new URL("../devfix.hocon", import.meta.url), "utf8"));

test("publishes a conforming multi-agent network and BYOK manifest", () => {
  assert.deepEqual(network, authoringNetwork);
  const validated = validateNetwork(network, "devfix_ai");
  assert.equal(validated.frontAgent.name, "devfix_coordinator");
  assert.equal(validated.agents.size, 8);
  assert.equal(validated.maxSteps, 8);
  assert.deepEqual(validated.agents.get("website_analyze_issue").tools, []);
  assert.equal(manifest.networks[0].front_man, "devfix_coordinator");
  assert.equal(manifest.deployment.mode, "static");
  assert.equal(manifest.llm_router.mock, false);
  assert.equal(manifest.llm_router.base_url, manifest.llm_router.byok_router);
  assert.ok(manifest.actions.agentTools.includes("analyze_issue"));
});

test("coordinator lookup identifies related domains without matching substrings", () => {
  const result = analyzeIssue({
    description: "Spring Boot DataSource failed; JDBC connection refused by PostgreSQL.",
    operatingSystem: "Linux",
    domain: "coordinator",
  });
  assert.equal(result.ok, true);
  assert.deepEqual(result.domains, ["spring_boot", "database"]);

  const unrelated = analyzeIssue({
    description: "My JavaScript dev server is returning an unexpected response.",
    domain: "coordinator",
  });
  assert.deepEqual(unrelated.domains, []);
});

test("specialist returns grounded diagnostics and rejects unsupported categories", () => {
  const finding = analyzeIssue({
    description: "Maven could not resolve artifact from our repository.",
    domain: "maven",
  });
  assert.equal(finding.agent, "Maven specialist");
  assert.equal(finding.confidence, "signals-found");
  assert.ok(finding.evidence.length > 0);
  assert.ok(finding.suggestedChecks.some((check) => check.includes("dependency:tree")));

  assert.equal(analyzeIssue({ description: "test", domain: "unknown" }).ok, false);
  assert.equal(analyzeIssue({ description: " ", domain: "java" }).ok, false);
  assert.equal(analyzeIssue({ description: "x".repeat(10_001), domain: "java" }).ok, false);
});

test("rejects malformed or incomplete networks before model calls", () => {
  assert.throws(() => validateNetwork({ tools: [] }, "devfix_ai"), /metadata.description/);
  assert.throws(() => validateNetwork({ ...network, front_man: "missing" }, "devfix_ai"), /front agent/);
  assert.throws(() => validateNetwork({
    ...network,
    max_steps: 99,
  }, "devfix_ai"), /max_steps/);
  assert.throws(() => validateNetwork({
    ...network,
    tools: [...network.tools, network.tools[0]],
  }, "devfix_ai"), /Duplicate agent/);
});
