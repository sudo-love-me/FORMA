# FORMA optional AI integration architecture

**Status:** Proposed architecture; no AI provider or model is approved or integrated  
**Priority:** Design boundaries now; implement after core workspace and file lifecycle are stable

## Product decision

AI is a useful optional capability for FORMA, but it must not be required for the application to function. FORMA remains local-first and useful without an account, network connection, AI provider, or model download.

AI is an assistant across the workspace, not a separate product identity and not an authority that silently edits user files.

## Intended capabilities

Potential capabilities, subject to module maturity and testing:
- Docs: drafting, rewriting, summarisation, translation, proofreading, and document Q&A.
- Sheets: formula explanations, formula suggestions, data summaries, and chart suggestions.
- Slides: outline creation, slide-content suggestions, and speaker-note drafts.
- PDF: summarisation, question answering over selected pages, and OCR-assisted extraction.
- Image Studio: contextual help, alt-text, and carefully scoped image operations where models and licences permit.
- Vector Studio: SVG assistance, design suggestions, and natural-language explanations of tools.
- Workspace: natural-language help and workflow discovery.

These are candidates, not shipped or committed features. Each requires its own quality, safety, privacy, and licence review.

## Architecture

Use a provider-independent AI service boundary. Feature modules should call typed task interfaces rather than depending directly on a vendor SDK.

Logical components:
1. **AI entry point:** user-invoked actions and contextual suggestions.
2. **Consent and policy layer:** explains provider, processing location, content scope, and data transfer.
3. **Task orchestration:** validates input, applies size limits, cancellation, timeout, and progress.
4. **Provider interface:** common request/response contract independent of a vendor.
5. **Cloud adapters:** optional adapters for user-configured providers; no embedded private API secrets.
6. **On-device adapter:** optional local model runtime selected only after device, model, licence, and performance evaluation.
7. **Result review:** preview, citations/source context where relevant, accept/reject, undo, and audit-friendly status.
8. **Secure settings:** user-controlled provider configuration and credential storage.

The AI service must not become a dependency of core document open, edit, save, export, or recovery flows.

## Cloud processing policy

- A cloud request occurs only after a user invokes an AI action.
- Show which provider will process the request and whether content leaves the device.
- Show or summarise the content scope before transfer; allow selection narrowing and cancellation.
- Do not upload the entire open document by default when a smaller selection or extracted context is sufficient.
- Do not silently use a different provider if the chosen provider fails.
- Do not send credentials, unrelated files, or hidden application state.
- Document provider retention, training, regional processing, and billing information when known; avoid promising terms FORMA cannot control.
- Provide a global AI disable control and per-provider configuration.

## On-device model policy

- Local inference is optional and capability-gated.
- Never assume every Android device has adequate RAM, storage, accelerator support, or thermal headroom.
- Model downloads are explicit, versioned, cancellable, and removable.
- Show model size and storage needs before download.
- Prefer quantised, task-specific models when quality and licence permit.
- Run inference off the UI thread and support cancellation.
- Respect battery saver, thermal throttling, memory pressure, and background execution limits.
- Fall back to non-AI workflows when the device cannot run a model.
- Evaluate model licences, training-data disclosures, redistribution terms, and safety properties before bundling or downloading.

## Data and security requirements

- Treat prompts, retrieved document text, model output, and tool instructions as untrusted data.
- Document content must never be interpreted as permission to invoke tools or disclose other files.
- Do not allow model output to execute code, access arbitrary paths, or perform destructive actions.
- Require explicit user confirmation before replacing content, overwriting files, sharing externally, or performing other consequential actions.
- Keep provider keys out of source code and distributed binaries.
- Store user credentials using Android Keystore-backed secure storage or platform-equivalent facilities.
- Minimise logging; never log full document content or secrets.
- Provide clear error handling for network loss, rate limits, provider outages, malformed output, and model refusal.
- Avoid making legal, medical, financial, or other high-stakes conclusions appear authoritative.

## Android impact and mitigations

AI does not inherently create an Android compatibility problem. Resource use depends on where inference runs.

| Concern | Cloud inference | On-device inference | Mitigation |
| --- | --- | --- | --- |
| RAM and storage | Usually modest client overhead | Can be high | Keep local models optional; publish model requirements |
| Battery and heat | Network/radio and UI overhead | Potentially significant compute load | Background-safe scheduling, cancellation, thermal checks |
| Offline use | Unavailable unless cached or local fallback exists | Can work offline | Keep non-AI feature path fully functional |
| Network cost | User data and provider charges may apply | Model download may use data | Explicit consent, download size, Wi-Fi preference |
| Privacy | Selected content leaves device | Processing can remain local | Clear disclosure and provider controls |
| Device support | Broad if network/provider supports it | Varies by hardware/runtime | Capability detection and graceful fallback |

## Phased delivery

**AI-0 — Architecture and policy:** provider interface, data-flow threat model, consent design, and provider evaluation. No model bundled.

**AI-1 — Small cloud-assisted pilot:** one user-invoked task in a mature module, preferably a selected-text action. Provider chosen by maintainers only after privacy, cost, API, and terms review. No auto-upload.

**AI-2 — Provider choice and shared task layer:** support more than one compatible provider without binding module code to a vendor.

**AI-3 — On-device feasibility prototype:** benchmark a small, appropriately licensed model on representative low-, mid-, and high-tier Android hardware. Prototype remains optional and separately installable until proven.

**AI-4 — Cross-module assistant:** add task-specific integrations only where measurable user value and safety requirements are met.

## Acceptance criteria for any AI release

- AI can be disabled globally and is not needed for core workflows.
- The user initiates each document-content request.
- Remote data transfer is disclosed before it occurs.
- Provider identity and configuration are visible.
- No provider secret is embedded in the app.
- Results are presented for review and never silently overwrite source content.
- Network, provider, and model failures leave the source document unchanged.
- Performance, privacy, security, accessibility, cost, and licence reviews are recorded.
- Android tests include at least one modest device and one higher-capability device.
