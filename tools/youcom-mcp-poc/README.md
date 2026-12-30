# FORMA — You.com MCP synthetic-data proof of concept

**Status:** Founder-approved isolated technical POC only (30 December 2026). Not an Android feature and not approved for production or end-user distribution.

## Purpose

Verify that FORMA's proposed retrieval boundary can discover and call the keyless You.com MCP tools, search for a current public fact, select a Philippine government source, and extract that page for a future on-device synthesis step.

The fixed synthetic query searches Philippine government domains but only accepts the exact Presidential Communications Office host for extraction and asks who is the current President of the Philippines, with an official source publication or update date:

> site:gov.ph — Who is the current President of the Philippines? Prioritize the official Presidential Communications Office source and identify the current office holder.

The current offline/live test oracle checks for the synthetic officeholder keyword terms "Ferdinand" and "Marcos". This is a narrow keyword-presence check, not publication-date parsing, proof of current officeholder status, or independent factual verification. It does not ask a model to answer the question. It verifies retrieval and extraction only. It does not parse or validate publication/update dates, create user-facing citations, or call the local model. Local synthesis, citation-to-claim validation, consent UX, and broader factuality evaluation remain separate work.

## Scope and safeguards

- Fixed endpoint: https://api.you.com/mcp/free only.
- No API key, account, OAuth, credit card, cookie, browser session, or backend.
- Uses the documented Streamable HTTP MCP protocol version 2026-07-28.
- Calls tools/list, you-search (maximum five results, country PH, English, strict safe search), and you-extract (URL argument only).
- The query is hard-coded synthetic test data. There is no CLI option to pass a user query or document content.
- The extracted URL must use HTTPS and the exact `pco.gov.ph` host. Other government subdomains (including Philippine embassies) are rejected because a government suffix alone does not establish authority for this claim.
- Redirects are rejected. Requests have a 15-second deadline and response bodies are capped at 512 KiB.
- Credentials are omitted; caching is disabled; no retries or background requests occur.
- Search/extraction content is processed in memory only. The script prints only a compact status summary (counts, source domain, extracted character count, and a boolean evidence check), never the query, source text, titles, or full URLs. It writes no files and emits no telemetry.
- Mocked contract tests run offline. The live test is isolated in a separate GitHub Actions workflow and is guarded by the exact branch and a commit-message marker.
- Do not add this script to the Android application, add INTERNET permission, or modify the llama.cpp prototype's network boundary.

## Run

From the repository root, the live command makes three MCP requests (tool discovery, one search, one extraction) using the fixed synthetic query:

~~~sh
node tools/youcom-mcp-poc/youcom-mcp-poc.mjs
~~~

Offline contract tests:

~~~sh
node --test tools/youcom-mcp-poc/youcom-mcp-poc.test.mjs
~~~

The live command requires outbound HTTPS access to api.you.com. A network failure is reported as a bounded error code; raw provider response bodies and exception details are not printed.

## Provider and legal limitations

You.com's free MCP profile is documented as keyless and limited to 100 queries per day. Its Web Search documentation says Zero Data Retention is available through an enterprise agreement; default free-profile retention is not established by the public documentation. The Acceptable Use Policy also places safeguards, end-user terms, monitoring and enforcement obligations on developers who make the service available to end users, and restricts substantial Search Content retention/reuse.

Accordingly, this POC is limited to synthetic public queries and transient in-memory handling. It does not authorize real user queries, private or confidential information, production traffic, end-user access, significant Search Content storage/reuse, model training, cloud inference, paid usage, or a backend. Obtain written provider clarification and legal/privacy review before considering an end-user integration.

## Acceptance criteria

- MCP tool discovery returns you-search and you-extract with expected input schemas.
- Search uses a fixed synthetic query scoped to Philippine government sources. Extraction accepts only HTTPS URLs whose hostname is exactly `pco.gov.ph`; other government subdomains are rejected. Extracted text must contain the synthetic officeholder keyword test terms. This is not date parsing or independent factual verification.
- URL-only extraction returns non-empty Markdown or HTML within the response bound.
- JSON and SSE responses are parsed by matching JSON-RPC request IDs.
- Invalid URLs, non-government hosts, oversized bodies, malformed responses, unexpected content types, remote errors, and network failures fail closed.
- No user data, secrets, cookies, source text, or result content is persisted or written to CI logs.
- Android app manifest, dependencies, runtime, permissions, and production behavior remain unchanged.
