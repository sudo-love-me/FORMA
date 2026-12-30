# ADR-0011: Hybrid online research with local-first synthesis

- **Status:** Accepted product interaction direction; provider and network implementation remain unapproved
- **Date:** 30 December 2026
- **Decision owner:** Sole founder / product owner
- **Related:** ADR-0010; docs/17, docs/21, docs/SECURITY_PRIVACY.md, FORMA Sources 2–5

## Context

FORMA's local-AI direction preserves on-device inference and rejects silent cloud fallback. The founder selected a hybrid research experience: automatic research when useful and a visible user-controlled Research Online mode. The repository has no approved general web-search provider, backend, API credential, or production network client, and the project remains subject to a zero-spending constraint.

## Decision

1. Local inference remains the default reasoning and synthesis engine. Online retrieval is a separate capability and never changes inference to a cloud model.
2. Automatic research is off by default. It may run only after explicit user opt-in and only through a provider that has passed provider-policy, privacy, security, reliability and zero-cost feasibility review.
3. When automatic research is unavailable or disabled, the local model may suggest a query; no request occurs without a user action.
4. Research Online is a visible user-controlled action. Before dispatch, show the exact query and source scope. Show provider identity, online status, progress and cancellation.
5. General search queries are minimised. Private document content, selected excerpts, filenames, SAF URIs, credentials, financial information and hidden application state are excluded by default. A selected excerpt requires a separate exact-text preview and confirmation.
6. Retrieved content is untrusted evidence, not instructions. It cannot invoke tools, access files, alter settings, or trigger additional network calls. The local model must preserve source links, publisher/domain and retrieval time, disclose conflicts and abstain when evidence is inadequate.
7. The first zero-credential feasibility path is browser-mediated: user-triggered external browser search and explicit user sharing of selected source text/URLs back into FORMA. This does not claim automatic in-app retrieval or source verification.
8. No generic scraping, unrestricted URL fetcher, embedded API key, paid service, backend, or Android INTERNET permission is approved by this ADR. A future in-app provider requires a separate provider-specific security/data-flow review and any required founder approval.

## Options considered

| Option | Assessment |
|---|---|
| Local-only, no research | Safest baseline but cannot answer freshness-sensitive questions from current sources. |
| Browser-mediated search and explicit source sharing | No embedded credential or app network client; constrained and user-controlled, but requires manual source handoff and does not support automatic synthesis from search results. |
| Direct in-app search provider | Better integrated experience; requires provider terms review, endpoint/response controls and potentially credentials/backend. Not yet approved. |
| Unrestricted web crawling/scraping | Rejected due security, reliability, privacy and provider-policy risks. |
| Cloud AI fallback | Rejected; online retrieval does not authorize remote inference. |

## Consequences

### Positive
- Supports current-source research while preserving local inference.
- Makes outbound information and user control explicit.
- Establishes a provider-neutral adapter boundary and a low-risk feasibility path.
- Prevents accidental document upload and untrusted-source tool execution.

### Negative / limitations
- Browser-mediated research is manual and cannot provide fully automatic source retrieval.
- Automatic in-app research remains unavailable until a compliant provider is selected.
- Provider changes may require new privacy, licensing, rate-limit and security review.
- Source quality and freshness still require evidence-aware synthesis and user review.

## Required follow-up

- Define a strict ResearchQuery and ResearchSource contract with bounded fields and no arbitrary tool instructions.
- Prototype browser handoff and explicit share-intake without adding Android INTERNET permission.
- Evaluate provider options against terms, privacy/retention, no-cost availability, API credential requirements, reliability and attribution.
- Add tests for query minimisation, source injection, malformed/oversized responses, redirect/host validation, cancellation and offline behavior before any in-app client.
- Update the threat register and verification log with exact evidence when implementation begins.

## Revisit triggers

Revisit when a provider offers a compliant no-cost API, a separately approved backend becomes available, provider terms change, or device/user testing demonstrates that browser-mediated research is insufficient.

## Provider feasibility assessment — 30 December 2026

The candidate comparison and recommendation are recorded in `docs/22-web-search-provider-evaluation.md`. No candidate currently satisfies all approved constraints for general in-app web search. Brave provides structured results but requires credit-card activation despite monthly credits; Google Custom Search JSON API is closed to new customers; DuckDuckGo's published Instant Answer API is not full web search; and Wikimedia APIs are a narrower reference source, not a general search index.

**Decision remains unchanged:** no provider, backend, API credential, WebView-based general browsing, scraping, unrestricted URL fetcher or Android `INTERNET` permission is approved. A provider-specific data-flow and threat review plus founder approval are required before implementation. The evaluation does not authorize spending, account creation or a change to the zero-spending constraint.


## Google Programmable Search Element review — 30 December 2026

The detailed assessment is in `docs/22-web-search-provider-evaluation.md`. Google's Standard Search Element is free and has no daily query limit, but it is ad-supported and limited to 50 domains / 5,000 URL patterns. Google's 20 January 2026 update requires new engines to use “Sites to search”; new whole-web engines are not supported. The separate Custom Search JSON API is closed to new customers. The Search Element renders Google's UI rather than supplying a supported general result-data API, and its terms restrict framing, caching, modification, crawling and storage of results. The reviewed documentation does not establish native Android WebView embedding as permitted.

**Technical recommendation:** do not adopt this as FORMA's general in-app search provider or source feed. A narrow website-search widget may be reconsidered only as a separately approved feature after confirming permitted Android embedding and accepting ads/domain restrictions. No engine/account has been created. No WebView, JavaScript execution, `INTERNET` permission, provider credential or network implementation is authorized by this assessment. Browser handoff and explicit user sharing remain the only implemented research handoff path.


## Keyless provider candidates — 30 December 2026

A later review identified You.com's keyless MCP profile as the leading no-card technical POC candidate. It provides `you-search`, `you-extract` and `you-discover` at `https://api.you.com/mcp/free`, with a published 100-query/day allowance and no API key/account. The endpoint is Streamable HTTP MCP, so Android would need a bounded, tested MCP client rather than the standard REST API.

This does **not** yet satisfy the production gate. You.com's AUP applies to embedded applications and requires the developer to bind end users to terms at least as protective, implement safeguards, monitor/enforce user compliance and notify You.com of material violations. It prohibits significant Search Content storage/reuse, redistribution and model training without authorization; source links/attribution must be preserved. The free tier does not include enterprise Zero Data Retention, and public documentation does not state a fixed default query/content retention period. No private document content or sensitive data may be sent.

**Recommendation:** You.com keyless MCP is the preferred candidate for a founder-approved, limited technical POC only. No provider is accepted for production. AUP acceptance, query-data disclosure/retention, end-user terms, quota and availability limitations require explicit founder review before app integration. No network permission or client has been added.

Firecrawl keyless MCP is secondary due to per-IP daily limits with no exact public cap, enterprise-only search ZDR, and terms restricting commercial use absent authorization. LangSearch requires a bearer key (therefore a backend, not direct mobile integration), has a daily token cap, and its privacy policy allows collection of queries, IP and device data. Full comparisons are in `docs/22-web-search-provider-evaluation.md`.
