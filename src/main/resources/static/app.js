const form = document.querySelector("#troubleshoot-form");
const descriptionInput = document.querySelector("#description");
const operatingSystemInput = document.querySelector("#operating-system");
const submitButton = document.querySelector("#submit-button");
const formError = document.querySelector("#form-error");
const results = document.querySelector("#results");

document.querySelector("#year").textContent = new Date().getFullYear();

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
  results.scrollIntoView({ behavior: "smooth", block: "start" });
}

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  formError.hidden = true;
  results.hidden = true;
  submitButton.disabled = true;
  submitButton.firstElementChild.textContent = "Analyzing…";

  try {
    const response = await fetch("/api/troubleshoot", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        description: descriptionInput.value,
        operatingSystem: operatingSystemInput.value,
      }),
    });
    const body = await response.json();
    if (!response.ok) {
      throw new Error(body.error || "The issue could not be analyzed.");
    }
    renderDiagnosis(body);
  } catch (error) {
    formError.textContent = error instanceof Error ? error.message : "Something went wrong. Please try again.";
    formError.hidden = false;
  } finally {
    submitButton.disabled = false;
    submitButton.firstElementChild.textContent = "Analyze issue";
  }
});
