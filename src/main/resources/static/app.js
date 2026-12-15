const form = document.querySelector("#troubleshoot-form");
const descriptionInput = document.querySelector("#description");
const operatingSystemInput = document.querySelector("#operating-system");
const submitButton = document.querySelector("#submit-button");
const formError = document.querySelector("#form-error");
const results = document.querySelector("#results");
const agentStatus = document.querySelector("#agent-status");
const agentList = document.querySelector("#agent-list");
let latestDiagnosis = null;

document.querySelector("#year").textContent = new Date().getFullYear();

for (const sampleButton of document.querySelectorAll(".sample-button")) {
  sampleButton.addEventListener("click", () => {
    descriptionInput.value = sampleButton.dataset.sample;
    descriptionInput.focus();
  });
}

async function loadAgents() {
  try {
    const response = await fetch("/api/agents");
    if (!response.ok) {
      throw new Error(`Agent directory returned ${response.status}.`);
    }
    const agents = await response.json();
    agentList.replaceChildren();
    for (const agent of agents) {
      const badge = document.createElement("span");
      badge.className = "agent-pill";
      badge.textContent = agent.name.replace(" specialist", "");
      agentList.append(badge);
    }
    agentStatus.textContent = `${agents.length} specialists ready`;
  } catch (error) {
    agentStatus.textContent = "Agent directory unavailable";
    console.error("Could not load the troubleshooting agent directory.", error);
  }
}

function appendListItems(list, items) {
  list.replaceChildren();
  for (const item of items) {
    const element = document.createElement("li");
    element.textContent = item;
    list.append(element);
  }
}

function renderDiagnosis(diagnosis) {
  document.querySelector("#result-summary").textContent = diagnosis.summary;
  document.querySelector("#result-environment").textContent = diagnosis.operatingSystem;

  const findings = document.querySelector("#findings");
  findings.replaceChildren();
  for (const finding of diagnosis.findings) {
    const card = document.createElement("article");
    card.className = "finding";
    const title = document.createElement("h3");
    title.textContent = finding.agent;
    const evidence = document.createElement("p");
    evidence.className = "evidence";
    evidence.textContent = finding.evidence;
    const cause = document.createElement("p");
    cause.textContent = finding.likelyCause;
    card.append(title, evidence, cause);
    findings.append(card);
  }

  appendListItems(document.querySelector("#next-steps"), diagnosis.nextSteps);
  appendListItems(document.querySelector("#verification"), diagnosis.verification);
  results.hidden = false;
  results.setAttribute("aria-busy", "false");
  results.scrollIntoView({ behavior: "smooth", block: "start" });
}

function formatDiagnosis(diagnosis) {
  const sections = [
    diagnosis.summary,
    `Environment: ${diagnosis.operatingSystem}`,
    "",
    ...diagnosis.findings.flatMap((finding) => [
      finding.agent,
      finding.evidence,
      `Likely cause: ${finding.likelyCause}`,
      ...finding.suggestedChecks.map((check) => `- ${check}`),
      "",
    ]),
    "Next steps:",
    ...diagnosis.nextSteps.map((step, index) => `${index + 1}. ${step}`),
    "",
    "Verify:",
    ...diagnosis.verification.map((step, index) => `${index + 1}. ${step}`),
  ];
  return sections.join("\n");
}

document.querySelector("#copy-button").addEventListener("click", async () => {
  const copyStatus = document.querySelector("#copy-status");
  const diagnosis = latestDiagnosis;
  if (!diagnosis) return;
  try {
    await navigator.clipboard.writeText(formatDiagnosis(diagnosis));
    copyStatus.textContent = "Diagnosis copied to clipboard.";
  } catch (error) {
    copyStatus.textContent = "Clipboard access is unavailable in this browser.";
    console.error("Could not copy the diagnosis.", error);
  }
  copyStatus.hidden = false;
});

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  formError.hidden = true;
  results.hidden = true;
  results.setAttribute("aria-busy", "true");
  submitButton.disabled = true;
  submitButton.firstElementChild.textContent = "Coordinating specialists…";

  try {
    const response = await fetch("/api/troubleshoot", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        description: descriptionInput.value,
        operatingSystem: operatingSystemInput.value,
      }),
    });
    const body = await response.json().catch(() => ({}));
    if (!response.ok) {
      throw new Error(body.error || "The issue could not be analyzed.");
    }
    latestDiagnosis = body;
    renderDiagnosis(body);
  } catch (error) {
    formError.textContent = error instanceof Error ? error.message : "Something went wrong. Please try again.";
    formError.hidden = false;
    results.setAttribute("aria-busy", "false");
  } finally {
    submitButton.disabled = false;
    submitButton.firstElementChild.textContent = "Analyze issue";
  }
});

loadAgents();
