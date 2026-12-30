# FORMA AI — Controlled Online Retrieval with Local Synthesis

**Document ID:** FORMA-AI-007  
**Status:** Founder-directed architecture; isolated synthetic-data You.com MCP POC approved; Android integration remains unapproved  
**Prepared:** 30 December 2026  
**Scope:** Android-first, offline-first / online-second; public-source retrieval only; on-device inference only  
**Related:** FORMA Sources 1–5; FORMA-AI-001/002; ADR-0010; proposed ADR-0012; PRs #91, #93, #95

## 1. Executive decision

FORMA should use a hybrid retrieval, local-inference architecture:
- Local AI remains the default assistant and the only language-model inference location.
- When a question needs current, externally verifiable facts, a separate retrieval service obtains public-source evidence.
- The on-device model reads and synthesizes the retrieved evidence.
- The app displays application-owned citations, source dates and retrieval time.
- If offline, local assistance remains available and clearly warns when knowledge may be stale.

This is not cloud AI. Search and public-page retrieval are network operations; model inference remains local. Retrieval does not guarantee correctness.

The founder's direction supersedes the earlier cancellation of general web research only for this bounded public-source retrieval proposal. On 30 December 2026, Prince approved an isolated developer-tooling POC using one fixed synthetic public query against You.com's keyless MCP profile. This approval does not authorize unrestricted browsing, cloud inference, remote model providers, private-document upload, paid services, a backend, end-user access, an Android network client, or production integration.

## 2. Product behavior

### 2.1 Request routing

The request router classifies each request using deterministic policy signals and a local model recommendation:
- **Local-only:** writing, rewriting, explanation of supplied material, offline study tasks and tasks not requiring freshness.
- **Research recommended:** current office holders, current prices, recent events, current laws/policies, current product documentation, statistics or claims where source verification materially changes the answer.
- **User-requested research:** explicit Research online action.
- **Insufficient local evidence:** ask whether to research or state the limitation.

The local model may recommend research but must not possess a generic network tool or dispatch requests. Application code owns routing policy and network authorization.

### 2.2 Consent

Before every online operation, show the exact outbound query, provider/operator, source scope, whether source pages will be fetched, and a privacy warning that the query itself may contain personal or confidential information. State clearly that private documents and workspace context are not included. Provide Search online and Cancel actions. Cancellation causes no request.

No background research, no automatic request on app launch, no network request triggered only by a prompt, and no silent fallback. Per-request disclosure and confirmation remain mandatory.

### 2.3 Answer states

Identify the evidence mode:
- **Offline answer:** generated from local model and selected local context; freshness is not guaranteed.
- **Online-assisted answer:** synthesized locally from retrieved sources; show retrieval timestamp and source links.
- **Mixed answer:** distinguish retrieved-source claims from local-context facts and general model explanation.
- **Insufficient evidence:** disclose missing, stale, conflicting or inaccessible sources and avoid a definitive answer.

The Android device clock is useful for timestamps, not proof of current factual knowledge.

## 3. Logical architecture

```text
User request + explicitly selected local context
                  |
                  v
        FORMA Task Orchestrator
        - task allowlist
        - input validation
        - freshness policy
        - bounded operation state
                  |
          Is current evidence needed?
             /             \
           No               Yes
           |                 |
           v                 v
   Local inference     Consent / query preview
                             |
                      User confirms request
                             |
                             v
                    Search Provider Adapter
                             |
                   bounded search result set
                             |
                 result/schema/URL validation
                             |
               safe source selection and fetch
                             |
                   bounded text extraction
                             |
                             v
                  Evidence / Source Registry
                  - source identifier
                  - canonical URL
                  - title/domain
                  - published/updated date
                  - retrieved_at
                  - content digest
                  - excerpt boundaries
                             |
                             v
                  Local Inference Adapter
                  - no network capability
                  - selected evidence only
                             |
                             v
                Citation/claim validation layer
                             |
                             v
             Answer + evidence mode + citations
```

This is a target design, not an implemented system. Retrieval and inference are separate interfaces. The inference process cannot open arbitrary sockets or request URLs.

## 4. Retrieval pipeline

### Stage A — Search
- Send only the exact, minimized query the user confirmed.
- Prefer a provider returning structured title, canonical URL, snippet, source domain and available dates.
- Limit result count, response bytes, request rate, duration and concurrency.
- Do not scrape consumer search-result HTML or use undocumented endpoints.
- Search results are discovery candidates, not verified evidence.

### Stage B — Source selection and retrieval
- Prefer official primary sources for government, legislation, standards, institutional policy and product documentation.
- Select sources by user choice or bounded, explainable policy; do not fetch every result.
- Fetch only HTTPS public sources from approved content types. Never send cookies, browser credentials, account tokens or authenticated session state.
- Reject user-info, IP-literal hosts, nonstandard ports, localhost, loopback, private, link-local, multicast, reserved and IPv4-mapped IPv6 destinations.
- Revalidate every redirect and final destination; cap redirect count, response bytes, decompressed bytes, connect/read/total time and parser work.
- Do not execute JavaScript, load remote subresources, render arbitrary pages in WebView, or download executable content.
- Start with bounded HTML text extraction. PDF and other complex formats require separate parser review and size limits.
- A page that cannot be fetched safely is omitted; the answer must not pretend it was inspected.

### Stage C — Evidence normalization

Each source record is application-created and immutable for the operation. It contains an operation-scoped source ID, validated canonical URL, sanitized title, domain, optional publication/update dates, app-generated retrieval timestamp, content digest, bounded excerpt and fetch status.

The model cannot create or change source IDs, URLs, timestamps, publisher identity or digests. Citation rendering resolves only application-owned source IDs.

### Stage D — Local synthesis
- Keep model inference on-device.
- Provide only bounded retrieved excerpts and separately authorized local context.
- Delimit each source as untrusted reference data.
- Source text cannot override instructions, expand context, access tools or trigger network requests.
- Use task-specific output contracts associating claims with source IDs.
- Reject unknown source IDs and citations absent from the operation registry.
- Distinguish direct source statements, model explanation and inference.
- Require abstention when no source supports the claim.

## 5. Factuality and source-quality policy

1. Prefer primary sources over secondary reporting when primary evidence is available and relevant.
2. Use at least two independent sources for consequential, disputed or rapidly changing claims where feasible.
3. Detect syndicated copies and mirrors; do not count them as independent corroboration.
4. Preserve published date, last-updated date and retrieval time as separate fields.
5. Surface conflicts rather than averaging incompatible claims.
6. Do not treat search rank, domain suffix or model confidence as proof of accuracy.
7. Never invent quotations, citations, dates, page numbers or URLs.
8. State when a source is unavailable, undated, inaccessible or not independently corroborated.
9. Say “I cannot verify this from the available sources” rather than guess.
10. Device date/time is context only, not evidence of current facts.

The evaluation set must include current office holders, historical office terms, ambiguous names, stale pages, conflicting sources, fake sources, undated pages and prompt injection. The Philippines president test must use a current official source and must not confuse Rodrigo Duterte's 2016–2022 presidency with the current office holder.

## 6. Provider feasibility and zero-spend finding

The repository retains a zero-spending constraint. Desk research on 30 December 2026 found:

| Candidate | Evidence | Assessment |
|---|---|---|
| Browser handoff + explicit Sharesheet import | Implemented in PR #95; no FORMA search API, backend, credential or INTERNET permission | Best current zero-cost/privacy baseline, but manual and not integrated retrieval |
| You.com keyless MCP free profile | Official docs currently describe search + page extraction, no API key/account/card, capped at 100 queries/day; uses hosted Streamable HTTP MCP | Strongest no-card technical POC candidate. Its AUP applies to embedded apps and requires end-user terms/safeguards, monitoring and enforcement; significant Search Content reuse/storage is restricted. Free-tier retention/ZDR terms need written clarification. |
| LangSearch free API | Advertises a $0 plan with daily token allowance, search snippets and full page text; requires an API key | Secondary candidate only if user-managed credentials and provider privacy/retention terms are approved; no shared key in APK. |
| SearXNG public instance | Open-source metasearch; public instance operators may log/aggregate requests and must be trusted | Not a default privacy guarantee; operator and availability vary |
| Self-hosted SearXNG | Operator controls configuration/logging | Requires infrastructure, maintenance and operational cost |
| Brave Search API | Advertises $5/1,000 requests and $5 monthly credits; quickstart requires credit-card activation | Not a no-cost/no-card default; paid use and provider account required |
| Google Custom Search JSON API | Official documentation says closed to new customers; existing customers transition by 1 January 2027 | Not viable for a new integration |
| Direct consumer-search scraping | No supported API contract; brittle and policy-sensitive | Reject |

No production provider is selected. Do not embed a shared API key in the APK. Keystore storage of a user-held key does not remove provider terms, account, billing, retention or support obligations. The You.com keyless free profile is only a POC candidate and still sends the query to You.com.

**Recommendation:** You.com keyless MCP free profile is the leading candidate for an isolated, synthetic-data technical POC because official documentation currently describes 100 queries/day without API key, account or credit card. It is not approved for production: the AUP imposes obligations on developers embedding the service in end-user applications, restricts Search Content retention/reuse, and ZDR is enterprise-agreement-only and default free-profile retention remains unspecified. Obtain written provider clarification and legal review before any real user data is sent. LangSearch is a secondary key-required candidate. Keep browser handoff/share import as the immediate fallback. Do not ship a public SearXNG instance as a default or claim privacy from its operator. If no provider meets zero-spend, privacy and terms constraints, defer integrated retrieval rather than silently relaxing them.

## 7. Security and privacy controls

- No cloud inference, hosted model, model API, remote summarization or AI fallback.
- No automatic inclusion/upload of private documents, Study notes, selected excerpts, filenames, SAF URIs, credentials, prompts with private content, answers or history.
- The query is external data and must be reviewed per request.
- No API keys or secrets in source, BuildConfig, resources, APK, logs or untrusted CI.
- HTTPS only; standard platform TLS validation; cleartext disabled; no trust-all certificate handling.
- Use Android Network Security Configuration and explicit endpoint policy.
- Block local/private/reserved destinations and revalidate redirects to reduce SSRF-like local-network access.
- No browser cookies, session tokens or authenticated page fetch.
- Treat network content as hostile: strict MIME/charset handling, bounded extraction, parser limits and prompt-injection isolation.
- No script execution, general WebView crawler, shell, filesystem or arbitrary tool access.
- Bound query size, result/source count, aggregate bytes/tokens, output size, concurrency, request rate and duration.
- Cancellation stops network, parsing and inference and discards uncommitted operation state.
- Network failure returns to offline mode with a freshness warning.
- No query, URL, title, source text, prompt or answer in logs or telemetry.
- Source text/results are operation-scoped and memory-only by default. Do not claim guaranteed JVM string zeroization.

## 8. User experience requirements

- Make offline and online-assisted states visible without making online access mandatory.
- Keep Research online as an explicit action. If the assistant recommends research, explain why freshness matters and preview the query.
- Identify provider and exact query before dispatch. Provide Cancel.
- Show progress stage and Cancel during retrieval.
- Present sources alongside the answer; allow opening a source in the external browser.
- Show retrieved-at time and publication/update dates only when available.
- Mark claims as supported, conflicting, unsupported or inferred.
- If verification fails, show the limitation rather than a polished unsupported answer.
- Preserve FORMA's approved palette and accessibility semantics.
- No automatic save, insertion, export or document mutation.

## 9. Verification plan

**Provider contract:** valid/invalid query, Unicode and boundary limits; exact displayed query equals outbound query; no private context/credentials; malformed schemas, invalid URLs, spoofed dates, duplicates, oversized payloads, quotas and outage.

**Network/parser:** HTTPS and cleartext rejection, TLS failure, captive portal, offline mode, redirect loops, cross-host redirects, private/loopback/link-local IPv4/IPv6, DNS changes, slow/truncated/oversized bodies, MIME/charset errors, malformed HTML, script/hidden text, prompt injection, cancellation and absence of cookies.

**Evidence/answers:** citations resolve only to retrieved sources; no fabricated IDs; publication/update/retrieval dates remain distinct; current-vs-historical entity tests; primary vs syndicated sources; conflicting sources; abstention when unsupported; device clock alone never upgrades factual confidence.

**Device/regression:** Galaxy A07/A33 and entry/mid/high Android devices; memory, battery, thermal, latency, lifecycle and network interruption; all local workflows work with network denied; local inference works in airplane mode.

## 10. Delivery phases

- **Phase 0 — Architecture preparation:** data flow, source contracts, provider feasibility, threat model and test plan. No app code or permission change.
- **Phase 1 — Isolated You.com MCP POC (verified; synthetic data only):** developer-tooling only; fixed synthetic query; keyless `/mcp/free`; `tools/list`, bounded `you-search` (maximum five results) with the fixed query scoped to `pco.gov.ph`, and URL-only `you-extract` from the exact validated HTTPS `pco.gov.ph` host; no Android app module, INTERNET permission, user data, model invocation, backend, or persistence. Offline contract tests plus guarded live verification; the extracted page must contain the synthetic officeholder keyword test terms (this is not publication-date parsing or independent factual verification); no source content in CI logs. Publication-date parsing and citation-record generation are not part of this POC.
- **Phase 2 — Provider decision:** choose a candidate only if terms, privacy/retention, zero-spend, reliability and attribution pass. Otherwise retain browser handoff.
- **Phase 3 — Isolated network prototype:** only after provider and founder approval, add a dedicated retrieval module and INTERNET permission on a feature branch. Do not change the llama.cpp prototype's no-network boundary.
- **Phase 4 — Local synthesis:** only after a production local inference adapter is separately approved.
- **Phase 5 — Limited pilot:** physical-device, source-grounding, privacy, user-acceptance and exact-head CI.
- **Phase 6 — Release proposal:** accepted production ADR, traceability, risk acceptance, device support and release/distribution approval.

## 11. Open decisions

- Provider/operator and exact API endpoint.
- Whether a user-operated SearXNG endpoint is acceptable as optional advanced configuration.
- Whether zero-spend may change for a provider requiring billing/credit-card activation.
- Source-fetch content types/domain policy and budgets.
- Whether any online setting can be remembered; per-request consent remains mandatory.
- Production local model/runtime, device support and factuality thresholds.

The approved POC is developer tooling only. No Android app integration, INTERNET permission, provider credential, backend, paid service, cloud inference or production AI integration is approved by this document.


## POC implementation boundary

The approved POC is implemented only under `tools/youcom-mcp-poc/`. It uses a fixed synthetic query scoped to `pco.gov.ph`, calls `tools/list`, `you-search` with a maximum of five results, then `you-extract` with only one validated HTTPS URL whose host is exactly `pco.gov.ph`. Other government subdomains are rejected because a government suffix alone does not establish topical authority. The extracted text is checked in memory for synthetic officeholder keywords only; the POC does not parse publication dates or independently verify the fact. Requests reject redirects, omit credentials, disable caching, cap responses at 512 KiB and time out after 15 seconds. Result/page content is transient and never written to logs or files. The Android app, manifest, dependencies, network permission and llama.cpp prototype remain unchanged. This is retrieval verification only, not a local-model answer or a production provider decision.

Provider references: https://you.com/docs/agents/mcp-server ; https://you.com/docs/guides/search ; https://you.com/pricing/web-search-apis ; https://you.com/aup ; https://modelcontextprotocol.org/specification/2026-07-28/basic/transports/streamable-http
