import { bootDevfix } from "./runtime.js";

const status = document.querySelector("#runtime-status");
const root = document.querySelector("#agent-app");
const error = document.querySelector("#runtime-error");

try {
  const runtime = await bootDevfix({
    baseUrl: new URL("./", import.meta.url),
    messages: document.querySelector("#chat-messages"),
    form: document.querySelector("#chat-form"),
    input: document.querySelector("#chat-input"),
    sendButton: document.querySelector("#send-button"),
  });
  root.hidden = false;
  status.textContent = runtime.ready
    ? "Browser agent network ready. Your messages go to the provider selected in AI model settings."
    : "Add a provider key in AI model settings to start a conversation.";
} catch (cause) {
  console.error("Could not start the DevFix browser agent network.", cause);
  status.textContent = "The agent network could not start. You can still inspect its public manifest and network.";
  error.textContent = cause instanceof Error ? cause.message : "The agent network failed to start.";
  error.hidden = false;
}

for (const button of document.querySelectorAll(".sample-button")) {
  button.addEventListener("click", () => {
    const input = document.querySelector("#chat-input");
    input.value = button.dataset.sample;
    input.focus();
  });
}
