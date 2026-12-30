# General web-search provider feasibility assessment

**Date:** 30 December 2026  
**Status:** Technical assessment for founder decision; no provider selected or approved  
**Decision owner:** Sole founder / product owner  
**Related:** ADR-0011, docs/21-local-ai-network-threat-model-and-implementation-plan.md, FORMA Sources 1–5

## 1. User problem

The current Research Online implementation hands a confirmed query to an external Android search app. Search results and page reading therefore happen outside FORMA. The user has requested an integrated experience with in-app results, page reading, source collection and eventual local-model synthesis.

That user experience requires an additional network boundary. It is not achieved safely by simply embedding an arbitrary search website in a WebView or scraping its HTML.

## 2. Constraints inherited from the approved baseline

- Project spending remains zero; no paid service or financial commitment is authorized.
- No general search provider, backend, API credential, generic crawler, unrestricted URL fetcher or Android `INTERNET` permission is approved.
- No API secret may be embedded in the APK. If a provider requires a confidential key, a separately approved and secured backend would be required.
- Every outbound query must be user-visible and confirmed; private document content, filenames, SAF URIs, credentials and hidden state are excluded by default.
- Retrieved pages and snippets are untrusted data. They cannot execute instructions, invoke tools, access files or trigger additional requests.
- A network implementation requires fixed endpoint allowlists, TLS, response/time/size bounds, strict parsing, redirect validation, cancellation, rate limiting/abuse controls and network-boundary tests.
- Provider terms, privacy/retention, attribution, reliability, licensing and ongoing zero-cost availability must be reviewed before adoption.

## 3. Candidate assessment

| Candidate | Current documented position | Fit for FORMA | Assessment |
|---|---|---|---|
| Brave Search API | Search is priced at $5 per 1,000 requests and includes $5 monthly credits. Activation requires a credit card; Brave states there is no standalone free plan. | Structured general web results and useful source metadata. | Technically strong, but credit-card activation and prepaid billing do not satisfy the current zero-spending/no-financial-commitment boundary without explicit founder approval. Not approved. |
| Google Custom Search JSON API | Official documentation says the API is closed to new customers. Existing customers are directed to transition by 1 January 2027. It requires an API key. | Structured search results, but new integration is unavailable. | Not viable for a new FORMA integration. Do not build against it. |
| Google Programmable Search Element | Official overview lists a free client-side JavaScript search element for configured search engines, with Google branding/ads depending on offering. | Could potentially render a configured search engine in a web surface. | Not yet validated for an Android app/WebView use case, app distribution terms, privacy behavior or source extraction. It would not itself establish a safe source-reading/retrieval adapter. Further legal/technical review and a configured engine would be required. |
| DuckDuckGo Instant Answer API | Published API description states it provides instant-answer/topic data, not full web search results; it does not provide syndicated full result links and disallows framing results as a substitute. | Limited factual/topic answers only. | Not suitable as FORMA's general web-search provider. Do not scrape its HTML endpoint or frame its results. |
| Wikimedia / MediaWiki APIs | Public API access is governed by Wikimedia terms, client identification and rate limits; 2026 rate-limit guidance is subject to change. | Useful for a clearly labelled encyclopedia/reference source, not broad web search. | Possible future specialist source adapter only after separate scope and policy review. It does not meet the general search requirement by itself. |

## 4. Technical recommendation

**Do not add a network client or WebView in this batch.** No reviewed candidate currently satisfies all approved constraints for a general, integrated search provider.

Keep PR #94's explicit browser handoff and user-controlled source sharing as the only implemented network-adjacent path. Do not describe it as in-app search or automatic retrieval.

If the founder wants to revisit the constraint, the next decision must explicitly identify one of:
1. A provider with genuinely no-cost access and no card/billing commitment, subject to its terms and privacy review.
2. Approval to evaluate a credit-card-backed free-credit plan, with an explicit financial ceiling and account owner; this changes the current zero-spending boundary and is not assumed.
3. A narrower, clearly labelled reference-source experience (for example, an encyclopedia source) instead of general web search.

A provider choice alone does not authorize implementation. Complete a provider-specific data-flow/threat review and accepted ADR amendment before adding `INTERNET`, WebView navigation or a retrieval dependency.

## 5. Required controls for a future in-app implementation

- Use a provider-specific adapter with fixed HTTPS hosts and paths; never accept arbitrary request destinations from model output or page content.
- Show provider identity, exact query, source scope and outbound-data notice before dispatch. Automatic research remains disabled until separately enabled by the user.
- Exclude private document text and metadata by default; selected excerpts require a separate exact-text preview and confirmation.
- Enforce connect/read deadlines, response byte caps, result-count caps, strict content types and schema validation.
- Disable automatic redirects or revalidate every redirect against the exact host allowlist; reject downgrade, user-info, non-default ports and unsupported schemes.
- Use bounded parsing off the main thread, cancellation propagation and lifecycle-safe cleanup.
- Do not enable JavaScript, file access, content access, mixed content or universal file URL access in a WebView unless a separately justified, tested requirement demands it. Never expose a JavaScript bridge to untrusted pages.
- Treat snippets and pages as untrusted evidence. Keep page content separate from trusted system instructions and app capabilities.
- Preserve canonical source URL, title, publisher/domain, retrieval timestamp and provider attribution. Disclose conflicts and abstain when evidence is insufficient.
- Never transmit document content to the provider or a cloud model by default; local synthesis remains the intended architecture.
- Test malformed/oversized responses, redirect attacks, hostile HTML, prompt injection, cancellation, offline mode, query minimisation and network destination allowlists.

## 6. Sources reviewed

- Brave Search API pricing: https://brave.com/search/api/
- Brave Search API account activation and free-credit FAQ: https://api-dashboard.search.brave.com/documentation/resources/help-feedback
- Brave Search API quickstart: https://api-dashboard.search.brave.com/documentation/quickstart
- Google Custom Search JSON API status: https://developers.google.com/custom-search/v1/overview
- Google Programmable Search Engine offerings: https://developers.google.com/custom-search/docs/overview
- DuckDuckGo Instant Answer API description: https://github.com/duckduckgo/duckduckgo-publisher/blob/master/share/site/duckduckgo/api.tx
- Wikimedia API access policy: https://www.mediawiki.org/wiki/Wikimedia_APIs/Access_policy
- Wikimedia API rate limits: https://www.mediawiki.org/wiki/Wikimedia_APIs/Rate_limits

## 7. Decision boundary

This document is an engineering assessment, not a product approval. The current ADR-0011 remains authoritative: no general provider, API credential, backend, scraping, unrestricted URL fetcher or Android `INTERNET` permission is approved. The founder must approve any change to those boundaries.


## Google Programmable Search Element — detailed review (30 December 2026)

### What is genuinely free

Google documents the Standard Programmable Search Element as a free client-side JavaScript widget with no daily query limit. The Standard offering displays ads and supports up to 50 distinct domains / 5,000 URL patterns. The ad-free offering is limited to eligible nonprofits; FORMA has no established nonprofit legal status, so that offering is not assumed to be available. Sources: [Programmable Search Engine versions](https://support.google.com/programmable-search/answer/9069107), [Programmable Search Element Control API](https://developers.google.com/custom-search/docs/element).

### Why it does not meet FORMA's general research requirement

1. **New engines are no longer general-web engines.** Google's 20 January 2026 product update states that new engines must use the “Sites to search” feature. The former “Search the entire web” configuration is not available for newly created engines. Existing engines may retain that mode only through 1 January 2027. A new FORMA engine created now would therefore be a restricted-domain search engine, not general web search. Source: [Google's 20 January 2026 product update](https://programmablesearchengine.googleblog.com/2026/01/updates-to-our-web-search-products.html).
2. **It is a rendered widget, not a supported result-data API.** The Search Element loads Google's JavaScript and renders Google's search box/results UI. The separate Custom Search JSON API is closed to new customers. The Search Element does not provide FORMA with a supported general JSON result feed for its own result cards or local-model context. Sources: [Element Control API](https://developers.google.com/custom-search/docs/element), [Custom Search JSON API status](https://developers.google.com/custom-search/v1/overview).
3. **The terms restrict result handling.** The current terms define the “Site” as the website where the code renders the search box. They prohibit framing, caching or modifying results except as expressly permitted, prohibit crawling/indexing/storing service results, require Google attribution and require display of advertising where present. The terms also restrict accessing/incorporating the service through means other than the defined Site, except as expressly permitted. A native Android WebView embedding is not established as an approved use by the reviewed documentation; it must not be assumed compliant. Source: [Programmable Search Engine Terms of Service](https://support.google.com/programmable-search/answer/1714300).
4. **It cannot safely feed FORMA's source pipeline.** Because results cannot be cached, transformed into FORMA-owned result cards, or used as a stored/local-model corpus under the reviewed terms, this widget does not meet the requirement to collect attributed sources and synthesize them locally. Search results may also contain ads that must remain displayed.
5. **The user query leaves the device.** The widget sends queries to Google's network. Any future use would need a visible Google provider notice, exact-query confirmation, privacy disclosure and a provider-specific data-flow review.

### Recommendation and decision

**Do not adopt Google Programmable Search Element as FORMA's general in-app search provider.** It is a free, ad-supported, domain-focused website widget, not a general-web search API or an extractable source feed. It could be reconsidered only for a separately approved, narrow website-search feature, after confirming that the intended Android embedding method is permitted by Google's current terms. No engine has been created and no Google account, project, billing profile or API key has been configured.

This assessment does not authorize a WebView, Android `INTERNET` permission, JavaScript execution, provider account creation, or network implementation. The current no-provider/no-network decision remains in force.

### What remains viable under the current zero-spending constraint

- Keep the explicit external-browser search handoff and manual user-controlled source sharing in PR #94. Be transparent that this is not in-app search.
- Continue evaluating a truly no-cost, no-card, terms-compliant general search API. No reviewed candidate currently qualifies.
- A self-hosted metasearch service such as SearXNG is an architectural alternative, not a zero-cost provider by itself: it requires maintained hosting, outbound network access, abuse controls, privacy policy and operational ownership. No hosting or third-party public instance is approved.
- A specialist reference adapter (for example, Wikimedia) could be evaluated separately, but it would not satisfy general web search.

A compliant provider and its data-flow controls are prerequisites for the integrated search-results/source-reader/local-synthesis experience. Do not substitute a website wrapper, scrape search HTML, or treat a public metasearch instance as trusted infrastructure.


## Additional no-card provider candidates — 30 December 2026

The Google review above is not the end of the provider search. A further official-documentation review identified keyless hosted search options. They improve feasibility but do not automatically satisfy FORMA's legal, privacy, availability or product approval gates.

### You.com keyless MCP profile — leading technical POC candidate

- Official endpoint: `https://api.you.com/mcp/free`, Streamable HTTP, no API key, account or OAuth.
- Published allowance: 100 queries per day. The free profile exposes `you-search`, `you-extract` and `you-discover`; keyless extraction accepts a URL only.
- Search returns structured web/news results, source URLs, titles, snippets, publication dates and metadata. The full paid REST API has richer extraction controls, but requires an API key; no API key may be packaged in the Android client.
- This is technically capable of supporting an in-app results view and bounded source extraction without a client secret, subject to rate limits and service availability.
- You.com's AUP explicitly applies to developers and applications that embed the services. The developer must implement safeguards, bind end users to terms at least as protective as the AUP, use commercially reasonable efforts to monitor/enforce those terms, and promptly notify You.com of material violations. The AUP prohibits sensitive personal data submission without appropriate consent/legal basis, significant Search Content reuse/storage, redistribution as a dataset/feed/index, and model training on Search Content without written authorization. Source links/attribution must be retained.
- The free tier does not include the enterprise Zero Data Retention agreement. The API documentation says ZDR is an enterprise add-on; the public privacy policy describes retaining user content for the period necessary to provide and secure services without a fixed default number of days. Therefore do not send private document text, filenames, SAF URIs, credentials, financial data or PII. Send only the user-confirmed query. Keep retrieved results ephemeral and use them only for the current user-requested grounded answer; do not build a local index or train/fine-tune on them.
- The free endpoint is MCP, not an unauthenticated REST JSON endpoint. Android integration would need a tested Streamable HTTP MCP client, bounded JSON-RPC/tool schema parsing, timeouts, cancellation, request limits and robust protocol error handling.
- No SLA or guaranteed production quota is established by the reviewed free-tier documentation. The 100/day limit is a service cap, not a per-user entitlement guarantee.

Sources: [You.com MCP server](https://you.com/docs/agents/mcp-server), [You.com pricing](https://you.com/pricing/web-search-apis), [You.com Search API docs](https://you.com/docs/guides/search), [You.com AUP](https://you.com/aup), [You.com privacy policy](https://you.com/privacy).

**Assessment:** best candidate for a limited, no-key technical proof of concept. Not approved for production or public distribution until the founder accepts the AUP obligations, query disclosure/retention posture and quota/availability limitations, and app terms/privacy disclosures are addressed.

### Firecrawl keyless MCP — secondary POC candidate

- Official hosted keyless MCP exposes Search, Scrape and Parse without a key; requests are free and limited per source IP by daily request and credit caps. Exact caps are not published in the reviewed rate-limit page. A free API-key plan offers 1,000 credits, but a key must never be embedded in the Android APK.
- Useful search output can include full page Markdown, which is technically suitable for a local synthesis pipeline. However, the keyless IP-based quota is unsuitable as a dependable app-wide entitlement and may be shared by users behind NAT.
- Firecrawl's terms prohibit commercial use unless expressly authorized, permit service changes/termination, and incorporate its privacy policy. FORMA's legal/commercial status is not established; future public distribution or monetization would require written clarification. ZDR search is an enterprise feature, not the keyless free plan.

Sources: [Firecrawl keyless rate limits](https://docs.firecrawl.dev/rate-limits), [Firecrawl Search](https://docs.firecrawl.dev/features/search), [Firecrawl terms](https://www.firecrawl.dev/terms-of-service), [Firecrawl privacy policy](https://www.firecrawl.dev/privacy-policy).

**Assessment:** useful for a private engineering evaluation only after terms clarification; not preferred for a public app integration.

### LangSearch free plan — not suitable for a direct mobile integration

- Published free plan includes search and full-page text with a daily token allowance and 5 RPS for new accounts, no per-request fees.
- The documented API flow requires a bearer API key. A key cannot be placed in the Android app. A backend/proxy would be required to keep it secret, which introduces hosting, operations and a new trust boundary not currently approved.
- Its privacy policy states it may collect queries, API usage, IP address and device/browser data. Its terms do not guarantee uninterrupted availability and allow service changes/suspension.

Sources: [LangSearch pricing](https://langsearch.com/pricing), [LangSearch terms](https://langsearch.com/terms-of-service), [LangSearch privacy policy](https://langsearch.com/privacy-policy).

**Assessment:** do not integrate directly into Android; reconsider only if an approved backend exists and provider terms/privacy review is completed.

### Updated technical recommendation

1. **Preferred POC candidate:** You.com keyless MCP, because it offers general web search and URL extraction, requires no client API key or payment card, and explicitly supports application integrations. Limit the POC to user-entered, user-confirmed queries; no private-document context; ephemeral source content; source links/attribution; hard local request ceilings; no automatic research; no caching/indexing/training; and no cloud inference.
2. **Secondary candidate:** Firecrawl keyless MCP for a private comparison only, not a public integration, until commercial-use and retention questions are answered.
3. **Do not use:** Google Programmable Search Element for general web research; LangSearch direct from the mobile client; public SearXNG instances as trusted infrastructure.
4. Before a You.com POC enters application code, the founder must explicitly approve the provider and its AUP/data-transfer conditions. Before public release, create user-facing terms/privacy disclosures at least as protective as the AUP, define enforcement/reporting ownership, review data retention with You.com, and test the 100-query daily cap/failure behavior. No document content is to be sent.

This remains a technical recommendation, not provider approval. No Android permission, MCP client, network dependency, account, API key or provider request has been added.
