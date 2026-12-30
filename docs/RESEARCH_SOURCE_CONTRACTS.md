# FORMA research source contracts

**Status:** Implemented as bounded Kotlin domain types; no UI, persistence, provider, or network client is included.
**Scope:** User-visible query text and user-shared source metadata/content boundaries.
**Related:** PR #91 / ADR-0011 (draft architecture record), docs/SECURITY_PRIVACY.md, docs/TRACEABILITY.md.

## Contract

- `ResearchQuery` preserves the exact trimmed query text and rejects blank, oversized, or control-character input. The current maximum is 512 characters.
- `ResearchSource` represents only content explicitly shared or pasted by the user. It carries a canonical UUID, origin, optional HTTPS URL, bounded title and publisher labels, a bounded plain-text excerpt, and the local receipt timestamp.
- URLs are metadata only. Constructing or validating a source never fetches a URL, opens a browser, or dispatches a request.
- Source content is untrusted data, not model instructions. The model/runtime must not gain tools or file/network access from these records.
- URL validation rejects non-HTTPS schemes, missing hosts, embedded credentials, non-standard ports, whitespace/control characters, and oversized values.
- Source fields are bounded: URL 2,048 characters; title 200; publisher 120; excerpt 20,000.
- A source must contain either a valid URL or nonblank excerpt. This permits URL-only shares and text-only pastes without assuming metadata that Android share intents may not provide.

## Security boundary

These types do not establish that a query is free of private information. A future UI must display the exact query and obtain user confirmation before browser handoff. It must display the exact shared excerpt before saving or using it as model context. No whole-document or hidden-state transfer is supported by these contracts.

No `INTERNET` permission, provider, credential, WebView, arbitrary URL fetcher, background import, persistence layer, or AI inference integration is added. Browser handoff and share-intent intake remain a separate UI/lifecycle implementation batch.

## Verification

`ResearchContractsTest` covers query bounds and control characters, source identifier/timestamp validation, URL-only and text-only sources, URL scheme/authority/credential/port validation, and oversized/malformed fields.
