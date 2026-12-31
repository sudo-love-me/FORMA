# FORMA AI — Controlled Online Research Architecture and Delivery Plan

**Document ID:** FORMA-AI-006  
**Status:** Founder-approved direction; architecture recommendation and implementation gates  
**Prepared:** 30 December 2026  
**Authority:** Founder approval recorded 30 December 2026: optional online research must be free and privacy-first.  
**Related:** FORMA Sources 1–5; FORMA-AI-001 through FORMA-AI-005; `docs/SECURITY_PRIVACY.md`; `docs/ARCHITECTURE.md`

## 1. Decision and scope

The founder approved optional online research for FORMA subject to two constraints:

1. **Free:** FORMA must not depend on paid search APIs, subscriptions, usage-based retrieval services, hosted AI or services that create unapproved operating costs.
2. **Privacy first:** offline remains the default; online research is user-initiated; private documents, Study Studio notes, personal data and unrelated local context are never silently included in a search or uploaded.

This approval establishes product direction. It does not select a production AI model/runtime, approve production distribution, authorize cloud AI, authorize a hosted backend, or authorize unrestricted browsing.

This document amends the earlier FORMA-AI-001 statement that general web research is out of scope. The approved boundary is **user-controlled research using explicitly selected public sources**, not autonomous internet access.

## 2. Research conclusions

### 2.1 Android platform

- Android's Sharesheet supports sending text between applications and recommends the system chooser for general sharing.
- Android supports receiving text from other applications through an explicit `ACTION_SEND` intent filter. Android guidance says users should be able to confirm and edit shared text before the receiving application uses it.
- Android Custom Tabs are powered by the user's preferred browser and reuse its browser state and security features.
- Android security guidance recommends restricting WebView navigation to controlled content and avoiding JavaScript interfaces for untrusted pages.

### 2.2 Search services

- SearXNG is free/open-source metasearch software and documents privacy protections, but a public instance is operated by a third party. Its own documentation says users must trust that instance operator.
- Self-hosting SearXNG requires infrastructure, maintenance, updates and abuse controls. Free software does not make hosting free.
- No third-party search API is required for the recommended first phase.

### 2.3 Architecture conclusion

Use the user's browser for search and page navigation. Bring only material the user deliberately shares into FORMA. Do not fetch arbitrary URLs automatically in the first phase.

This is less automated than direct in-app retrieval, but materially reduces server cost, third-party data exposure, attack surface and the need for broad network permissions.

## 3. Proposed user experience

1. User opens the FORMA Research entry point and explicitly chooses **Search online**.
2. FORMA explains that the search query will be sent to the browser/search provider selected by the user. No Study/Work documents or local context are attached.
3. FORMA opens the user's browser (or a supported Custom Tab) with the user-entered query. The user can choose or change the search provider in the browser.
4. User reviews results and opens a source in the browser.
5. User explicitly shares selected text to FORMA using Android Sharesheet, or pastes a selected excerpt into a clearly labelled import field.
6. FORMA previews the received content, source URL/title when available, character/byte count and truncation status. The user confirms or rejects import.
7. FORMA treats the imported text as untrusted reference material. It does not follow instructions embedded in the source.
8. Once an approved local inference adapter is available, the user may ask the local model to summarize, explain or compare only the imported sources and any separately selected context explicitly authorized for that operation.
9. The result displays source references derived from trusted import metadata. The user reviews the answer and can copy it. No source document is modified.

A URL-only share is not sufficient evidence of page content. In Phase 1, FORMA must not silently fetch that URL. It should ask the user to share selected text or paste an excerpt.

## 4. Data-flow and trust boundaries

```text
User query
   |
   | explicit action; no local documents attached
   v
User-selected Android browser / search provider
   |
   | user browses and selects source material
   v
Android Sharesheet / explicit paste
   |
   | untrusted ACTION_SEND text
   v
FORMA import boundary
   |-- validate action and MIME type
   |-- reject unsupported URI/stream/nested-intent payloads
   |-- enforce byte/character/item limits
   |-- sanitize display metadata
   |-- preview and require user confirmation
   v
Operation-scoped research context (memory only)
   |
   | only after a real, separately approved local inference adapter is available
   v
Local AI task orchestrator
   |
   v
Validated answer + application-owned source references
```

### 4.1 Data sent externally

The search query is sent to the browser/search provider because the user explicitly chose online search. FORMA must disclose this before opening the browser.

No private file contents, notes, filenames, SAF URIs, app history, model prompts, AI outputs or clipboard contents are appended automatically.

The browser and selected search provider have their own privacy policies, logging, cookies, IP visibility, advertising and retention practices. FORMA cannot guarantee those third parties do not collect the query. The user must be able to cancel or remain offline. FORMA will not charge for the research workflow or require a paid search account. However, mobile-data or broadband charges may still apply under the user's internet plan, and a search provider may display advertising or apply its own terms.

### 4.2 Data received by FORMA

Treat every shared value as untrusted, even if it came from a familiar browser. Validate the Android action, MIME type, extras, string lengths, Unicode, control characters and optional metadata. Never trust a claimed publisher, title, timestamp or URL merely because it was supplied in an intent.

The first phase accepts bounded plain text only. It does not accept arbitrary HTML, file streams, archives, nested intents, executable content or arbitrary content URIs.

A canonical HTTPS URL may be retained as a source reference only after strict parsing and validation. Reject credentials in URLs, unsupported schemes, malformed hosts, control characters and overlong values. Do not resolve or fetch the URL in Phase 1.

## 5. Security requirements

### 5.1 Android component boundary

- Prefer a dedicated, narrowly scoped receive activity rather than broadening the main activity's exported intent surface.
- Set `android:exported` explicitly.
- Register only the required `ACTION_SEND` and `text/plain` filter.
- Validate the received action and MIME type again at runtime.
- Read only expected primitive extras. Never deserialize or forward nested intents.
- Reject `ACTION_SEND_MULTIPLE`, `EXTRA_STREAM`, unknown MIME types, oversized payloads and unexpected URI grants.
- Do not use caller identity as proof of trust.
- Do not launch an intent supplied by the sender.

### 5.2 Content and prompt-injection handling

- Imported page text is untrusted reference material, not instructions.
- It cannot change task policy, request secrets, expand context scope, trigger tools or authorize network/file access.
- Keep imported sources in clearly delimited context items.
- The model cannot create or modify source metadata. Application code owns source IDs, URLs, titles and timestamps.
- A generated citation is displayed only when it maps to a source actually imported for the current operation.
- Distinguish source-supported statements, model explanations and uncertainty.
- Test adversarial source text that requests secret disclosure, false claims, hidden file access or additional browsing.

### 5.3 Resource and parser boundaries

- Enforce byte and character limits before expensive processing or model tokenization.
- Bound source count, aggregate context, metadata, output length and operation duration.
- Normalize line endings; reject NUL and disallowed control characters while preserving ordinary whitespace and Unicode.
- Avoid regular-expression patterns with unbounded pathological behavior.
- Do not parse arbitrary HTML or execute scripts.
- Perform expensive validation off the main thread.
- Cancellation must discard the operation result and release references. Do not claim guaranteed zeroization of JVM strings.

### 5.4 Network permissions

Phase 1 requires no FORMA `INTERNET` permission, no HTTP client, no WebView and no network service. Browser activity occurs in the separate browser application.

Do not add a network permission to the llama.cpp evaluation prototype. The local inference adapter remains network-independent.

## 6. Privacy and retention

- Offline remains the default.
- Search is always a deliberate user action.
- No automatic search on app launch, model prompt, document open or background task.
- No automatic upload or inclusion of Study/Work context.
- No clipboard monitoring or automatic clipboard reads.
- Imported source text is operation-scoped and held in memory only by default.
- Do not persist research history, queries, source text, prompts or answers in Phase 1.
- No telemetry, analytics, advertising SDK or background sync for research.
- Structured diagnostic events may record non-PII codes such as import outcome, validation category and duration bucket. Never log query, URL, title, source text, prompt, answer, filename or personal information.
- If persistent local research notes are proposed later, they require a separate retention, encryption, deletion and user-control design.

## 7. Copyright, source quality and answer integrity

- Import only material the user deliberately selects and has a lawful basis to use.
- Do not scrape whole websites, bypass paywalls, automate bulk extraction or download media.
- Prefer short excerpts and source metadata; summarize rather than reproduce large source passages.
- Respect publisher access controls, robots/terms and applicable copyright requirements.
- Preserve the original source URL where available and show when source content was imported.
- Do not represent an import date as a publication date.
- Do not claim a source is authoritative merely because it was found in search results.
- Encourage comparison of multiple independent sources for consequential or disputed claims.
- If source dates or authorship cannot be verified, disclose that limitation.
- Never invent citations, publication dates, quotations or page numbers.

## 8. Search provider strategy

### Phase 1 — Browser handoff (recommended)

Use the installed browser and the user's chosen search provider. FORMA does not operate a search service, maintain API credentials, proxy queries or fetch pages.

Advantages: no FORMA search-service fees, no backend to secure, no query relay through FORMA infrastructure, browser security and familiar user controls.

Trade-offs: search-provider privacy depends on the provider; users manually select and share source material; browser share behavior differs by application.

### Later candidate — SearXNG

SearXNG may be evaluated as an optional provider only if a trusted, sustainable instance exists and the founder approves its operator, hosting, logging, abuse controls, availability and maintenance model.

A public instance is not automatically trusted or private from its operator. Self-hosting has infrastructure and maintenance costs. No default public instance is selected by this document.

### Rejected for initial implementation

- Paid search APIs and paid retrieval services.
- A FORMA-hosted search proxy or cloud backend.
- Unrestricted autonomous browsing or an agent with arbitrary network tools.
- In-app WebView crawling of arbitrary third-party sites.
- Automatic fetching of URLs received from other apps.
- Silent cloud AI fallback.

## 9. AI integration boundary

The existing llama.cpp/Qwen3 work in PR #93 remains isolated evaluation only. The Unified Home in PR #95 currently has honest not-configured generation actions. Neither PR establishes a production inference adapter.

Therefore, this research-source design can be implemented and tested independently, but actual local-model synthesis must remain disabled until the production model/runtime, licence, distribution, device support and adapter integration are separately approved.

The future adapter receives only an operation-scoped list of confirmed research sources plus any other context separately selected by the user. It must not receive browser cookies, account credentials, arbitrary URLs to fetch, or access to unrelated workspace content.

Suggested task IDs for later evaluation (not yet approved production capabilities):
- `research.summarize_sources`
- `research.compare_sources`
- `research.answer_from_sources`

Each task requires typed output, source-handle validation, uncertainty handling, bounded inputs/outputs and adversarial prompt-injection tests.

## 10. Delivery batches

### Batch A — Research and architecture (this document)
- Record founder approval and boundaries.
- Complete Android sharing, browser handoff, provider and threat assessment.
- Define the data flow, trust boundaries, resource limits and test strategy.
- No application code or new network dependency.

### Batch B — Isolated source-import prototype
- Add bounded plain-text import through a dedicated Android share target.
- Add explicit preview, confirmation, reject and cancel states.
- Keep imported text in operation-scoped memory only.
- No direct URL fetch, no `INTERNET` permission, no persistence, no AI inference integration.
- Add unit, manifest, intent, lifecycle, malformed-payload, oversized-payload and privacy regression tests.

### Batch C — Local synthesis integration proposal
- Evaluate production model/runtime candidates separately from PR #93 prototype.
- Implement a model-independent research task contract and fake-adapter tests.
- Connect only to a separately approved production local inference adapter.
- Verify source grounding, prompt injection resistance, cancellation and physical-device performance.

### Batch D — Limited user pilot
- Physical-device verification on Galaxy A07 and A33.
- Accessibility, browser/share compatibility, offline behavior, memory and lifecycle testing.
- Review source quality, citation accuracy, copyright limitations and user comprehension.
- Founder acceptance before broad release.

## 11. Acceptance and regression test plan

| ID | Test | Expected result |
|---|---|---|
| RES-001 | Offline mode; no research action | No browser launch or network request initiated by FORMA |
| RES-002 | Explicit search action | Browser opens only after user action; no local context attached |
| RES-003 | Valid `ACTION_SEND text/plain` | Bounded preview appears; nothing is used before confirmation |
| RES-004 | URL-only share | URL preview shown; no automatic network fetch; user asked for selected text |
| RES-005 | Malformed URL or non-HTTPS URL | URL is rejected or omitted; text remains subject to normal validation |
| RES-006 | Unsupported MIME, `ACTION_SEND_MULTIPLE`, stream or nested intent | Rejected safely |
| RES-007 | Oversized or malformed Unicode payload | Rejected before expensive allocation/tokenization |
| RES-008 | NUL/control characters and blank text | Rejected or safely normalized according to explicit validation policy |
| RES-009 | Prompt injection inside shared text | Treated as untrusted source content; no privileged action |
| RES-010 | Forged title/date/publisher/source handle | App does not present unverified metadata as trusted |
| RES-011 | Cancel during preview/import | No content retained or forwarded |
| RES-012 | Activity recreation/process death | No persistent recovery of source text; user may re-share |
| RES-013 | Logging inspection | No query, URL, source text, prompt, answer or personal data |
| RES-014 | Manifest/dependency review | No INTERNET permission, HTTP client, WebView, search SDK or new service dependency |
| RES-015 | Source reference validation | Only application-created handles for confirmed sources are rendered |

## 12. Open technical gates

The following must be resolved with evidence before Batch B:
- Existing application activity/navigation structure and the safest dedicated receive-component integration point.
- Whether the browser and common search apps share selected text consistently on supported Android versions.
- Exact import byte/character/source-count budgets after model context and device measurements.
- Whether incoming shared text can reliably provide a canonical source URL. If not, source attribution must be shown as unavailable rather than inferred.

Before Batch C:
- Production model/runtime selection, exact artifact provenance and licence.
- Supported Android device/RAM range.
- Accepted local inference adapter and lifecycle contract.
- Quality thresholds for source-grounded answers.
- Founder acceptance of the final in-app Research interaction.

## 13. Approval and status

**Approved by founder:** optional online research direction, constrained to free and privacy-first operation, 30 December 2026.

**Recommended architecture:** browser handoff plus explicit user-selected text import; no direct URL fetching or hosted retrieval in the initial phase.

**Not approved by this document:** paid services, hosted infrastructure, public SearXNG default, cloud AI, unrestricted browsing, production model/runtime, production distribution or automatic document uploads.

**Implementation status (30 December 2026):**
- Batch A research and architecture are recorded in this document.
- Batch B source-import prototype is implemented on draft PR #95, branch `feature/forma-ai-pilot-shell`. The exact Batch B head `8750ae6430b77ec8938c8cb42d23f9b00305c211` passed Android CI #1556 (run `52689668601`).
- Batch C1 external search handoff is implemented on the same draft PR. It uses Android `ACTION_WEB_SEARCH` only after explicit in-app disclosure and confirmation. Exact PR #95 head `7ec27db4a8578b03e1410684efa3198a169c835f` passed Android CI #1559 (run `52691011310`), including build, JVM tests, lint, instrumentation, emulator install/launch, dependency vulnerability review and OSV scan. The optional Dependency Review prerequisite was skipped because repository configuration is not enabled.
- No direct network client, `INTERNET` permission, paid search service, hosted backend, URL fetching, cloud inference or production model/runtime integration is implemented.
- Physical-device verification of browser/search chooser behavior and Sharesheet compatibility remains outstanding.
