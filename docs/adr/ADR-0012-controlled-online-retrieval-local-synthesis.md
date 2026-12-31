# ADR-0012: Controlled online retrieval with local synthesis

- **Status:** Proposed production capability; isolated synthetic-data You.com MCP POC approved 30 December 2026; Android integration pending
- **Date:** 30 December 2026
- **Decision owner:** Sole founder / product owner
- **Related:** ADR-0010; docs/17, docs/21, docs/22; FORMA Sources 1–5

## Context

The founder has directed FORMA toward an offline-first, online-second assistant after observing stale and hallucinated answers from the local Qwen3 0.6B evaluation model. The device clock does not make learned model knowledge current. The repository previously removed general web research after an earlier cancellation. This new direction supersedes that cancellation only for bounded, user-consented public-source retrieval.

The local inference direction, zero-spending constraint, privacy baseline and no-cloud-inference rule remain. PR #95's browser handoff and explicit source import do not provide integrated retrieval or AI synthesis.

## Proposed decision

1. Keep language-model inference on-device. Online access retrieves public evidence only; it never routes prompts to a cloud model.
2. Use a separate provider-neutral retrieval adapter. The local model has no network tools and cannot dispatch arbitrary requests.
3. Keep offline mode as default. The assistant may recommend research for current, time-sensitive, disputed or unsupported facts.
4. Require per-request consent after showing exact query, provider/operator, data scope and privacy warning. Never attach private context automatically.
5. Return bounded source records with app-owned IDs, validated URLs, retrieval timestamps and separate publication/update dates.
6. Treat search results and fetched page text as untrusted evidence, never instructions.
7. Synthesize locally. Citations map only to retrieved sources; unsupported, conflicting or stale evidence requires qualification or abstention.
8. If retrieval is unavailable, continue offline and disclose freshness limitations. Never fall back to cloud inference.
9. Retain browser handoff/share import as zero-cost fallback until a direct provider passes all gates.
10. A narrow developer-tooling POC is approved only for a fixed synthetic public query using You.com's keyless `/mcp/free` profile. This does not approve an Android network client, INTERNET permission, user data, backend, paid service or production provider.

## Options considered

| Option | Assessment |
|---|---|
| Local-only | Preserves privacy/offline use but cannot reliably answer current facts without supplied evidence. Retain as offline mode, not the only mode. |
| Browser handoff + explicit share import | Implemented on PR #95; low cost and no app network permission, but manual and not integrated retrieval. |
| Direct in-app search + bounded source fetch + local synthesis | Best integrated UX; requires provider, permission, network security, privacy, terms, cost and hostile-content controls. Proposed target only. |
| You.com keyless MCP free profile | Official docs describe search + extraction without key/account/card, 100 queries/day. Strong POC candidate; AUP imposes end-user terms/safeguard obligations and restricts significant Search Content reuse; ZDR is enterprise-agreement-only and default free-profile retention is unspecified publicly. |
| LangSearch free API | $0 plan with daily token allowance, but requires an API key; secondary candidate only with user-managed credentials and privacy/retention review. |
| Public SearXNG instance | Open source, but operator is a third party; logging, reliability and terms vary. Not a trusted default. |
| Self-hosted SearXNG | Operator control, but hosting and maintenance have cost. |
| Brave Search API | Structured results; monthly credits exist, but credit-card activation and paid prepaid pricing make it unsuitable as a zero-cost default. |
| Google Custom Search JSON API | Closed to new customers; not a new integration option. |
| Cloud LLM / cloud fallback | Rejected; public evidence retrieval does not require remote inference. |
| Unrestricted crawling/scraping | Rejected due security, legal, policy, reliability and resource risks. |

## Consequences

**Positive:** current public information can inform locally generated answers; private study/work material remains local by default; source URLs/dates/retrieval time become auditable; local inference remains available offline; providers can be replaced behind an adapter.

**Negative:** the query leaves the device and may reveal sensitive information; provider operators may log it; fetching creates a hostile network boundary; no provider currently satisfies all zero-spend/privacy/reliability requirements as a selected default; source quality and model synthesis still require evaluation.

## Required gates before Android app integration or production use

1. Select and approve provider/operator and exact endpoints.
2. Review terms, retention, privacy, quotas, availability, attribution and zero-spend constraints.
3. Define supported source content types and fetch policy.
4. Complete threat/data-flow review, SSRF/redirect/DNS-rebinding mitigations and Android Network Security Configuration.
5. Keep provider-neutral fake-provider/fetcher contract tests as the app-integration baseline; the approved live POC remains isolated developer tooling and does not replace these tests.
6. Prove exact-query consent, no local-context leakage, source provenance, citation validation and prompt-injection isolation.
7. Verify cancellation, rate limits, circuit breaker, offline behavior and safe failure.
8. Keep production local-model/runtime approval separate.
9. Obtain physical-device, privacy and quality evidence before release.

## Revisit triggers

Revisit after written clarification of You.com free-profile retention and AUP obligations, review of LangSearch key/privacy terms, a user-operated SearXNG option, a change to zero-spend constraints, or evidence that browser handoff is insufficient.

## Research references reviewed 30 December 2026

- Android Network Security Configuration: https://developer.android.com/privacy-and-security/security-config
- SearXNG documentation: https://docs.searxng.org/
- SearXNG public-instance trust considerations: https://docs.searxng.org/own-instance.html
- Brave Search API pricing: https://brave.com/search/api/
- Brave Search API quickstart: https://api-dashboard.search.brave.com/documentation/quickstart
- Google Custom Search JSON API status: https://developers.google.com/custom-search/v1/overview
- You.com keyless MCP server and free profile: https://you.com/docs/agents/mcp-server
- You.com API pricing: https://you.com/pricing/web-search-apis
- You.com Acceptable Use Policy (effective 22 October 2026): https://you.com/aup
- You.com Web Search API data-retention documentation: https://you.com/docs/guides/search
- You.com Extract API and keyless MCP tool contract: https://you.com/docs/agents/mcp-server
- You.com pricing and enterprise-only ZDR availability: https://you.com/pricing/web-search-apis
- Model Context Protocol Streamable HTTP (2026-07-28): https://modelcontextprotocol.org/specification/2026-07-28/basic/transports/streamable-http
- LangSearch pricing: https://langsearch.com/pricing

The isolated synthetic-data developer-tooling POC is approved. No production provider or Android network implementation is approved by this proposed ADR.
