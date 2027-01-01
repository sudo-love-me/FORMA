# FORMA research source contracts

**Status:** Bounded Kotlin domain types and the initial user-facing external-search handoff/source inbox are implemented. No in-app retrieval provider, persistent source store, or AI synthesis integration is included.
**Scope:** User-visible query text and user-shared source metadata/content boundaries.
**Related:** PR #91 / ADR-0011 (draft architecture record), docs/SECURITY_PRIVACY.md, docs/TRACEABILITY.md.

## Contract

- `ResearchQuery` preserves the exact trimmed query text and rejects blank, oversized, or control-character input. The current maximum is 512 characters.
- `ResearchSource` represents only content explicitly shared or pasted by the user. It carries a canonical UUID, origin, optional HTTPS URL, bounded title and publisher labels, a bounded plain-text excerpt, and the local receipt timestamp.
- URLs are metadata only. Constructing or validating a source never fetches a URL, opens a browser, or dispatches a request.
- Source content is untrusted data, not model instructions. The model/runtime must not gain tools or file/network access from these records.
- URL validation rejects non-HTTPS schemes, missing hosts, embedded credentials, non-standard ports, whitespace/control characters, and oversized values.
- Source fields are bounded: URL 2,048 characters; title 200; publisher 120; excerpt 20,000.
- Android cross-app `CharSequence` text and title lengths are checked before conversion to `String`, avoiding an unnecessary unbounded copy of oversized extras; the resulting strings still undergo the full Unicode and control-character validation.
- A source must contain either a valid URL or nonblank excerpt. This permits URL-only shares and text-only pastes without assuming metadata that Android share intents may not provide.

## Security boundary

These types do not establish that a query is free of private information. The current UI displays the exact normalized query and requires confirmation before handing it to an external Android search app. It previews shared text before adding it to the session inbox. No whole-document or hidden-state transfer is supported.

No `INTERNET` permission, provider, credential, WebView, arbitrary URL fetcher, background import, persistent source store, or AI inference integration is added. Android Sharesheet intake is limited to `ACTION_SEND` with `text/plain`; it does not open or fetch shared URLs.

## Verification

`ResearchContractsTest` covers query bounds and control characters, source identifier/timestamp validation, URL-only and text-only sources, URL scheme/authority/credential/port validation, and oversized/malformed fields.

## Browser handoff and source inbox

- Home > Quick tools includes **Research Online** and opens a dedicated screen.
- A query is validated and shown verbatim in a confirmation dialog before Android's search-app chooser receives it through `ACTION_WEB_SEARCH`. FORMA does not fetch search results or page contents.
- Android `ACTION_SEND` with `text/plain` is accepted only as an explicit user share. The incoming text is shown in a preview dialog and is added only after the user confirms.
- Users may also paste selected text or an HTTPS URL. Pasted sources are distinguished from Android Sharesheet sources. No clipboard is read automatically.
- HTTPS URLs are metadata only. Non-HTTPS strings are retained as untrusted text, never opened or fetched.
- The source inbox is session-only and is cleared when the screen/activity is recreated. Each item can be explicitly removed. This avoids introducing unreviewed persistence of user-shared source content.
- The screen does not pass sources to the local model yet. Source-to-model integration requires a separate prompt-injection and context-boundary review.

## Verification

`ResearchContractsTest` covers query and source bounds, explicit HTTPS shares, non-HTTPS text treatment, paste origin, invalid timestamps and malformed fields. `ResearchShareIntentResolutionTest` verifies that FORMA is an Android Sharesheet target for `text/plain` and does not accept PDF attachments through the research share filter. Chooser and cross-app behavior still require physical-device acceptance.

## Canonical Android Sharesheet payload boundary

The sole exported research receiver is `MainActivity`, restricted to `ACTION_SEND` with MIME type `text/plain`. It accepts bounded `EXTRA_TEXT` or text carried by `ClipData` (one to four items). When both text representations are present, their text must match exactly. Browser Sharesheets may include URI metadata alongside selected text; URI-only ClipData items are ignored, and a bounded `EXTRA_TEXT` fallback is accepted when ClipData contains only URI metadata. FORMA never opens, reads, or resolves those URIs. Nested intents, `EXTRA_STREAM`, top-level data URIs, malformed Unicode, unsupported control characters, blank text, and payloads above 16,000 UTF-16 code units or 40 KiB UTF-8 remain rejected before the source preview is shown. Title metadata is bounded to 160 characters.

A valid HTTPS URL line may be retained as source metadata. A URL-only share remains metadata-only; FORMA does not open or fetch it. All accepted text is shown in the existing Research Online preview and enters the session inbox only after the user explicitly confirms. No source content is persisted or sent to an inference runtime.
