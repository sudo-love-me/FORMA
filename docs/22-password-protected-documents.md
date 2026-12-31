# Password-protected document handling

**Status:** Requirements and platform feasibility documented; password entry and decryption are not implemented.

## Product behaviour

FORMA must never treat a password-protected document as corrupt or silently fail. It should:
1. Detect a password/security failure where the underlying format engine exposes one.
2. Explain that the document is encrypted or protected and identify the format.
3. Offer a password prompt only when the installed reader/engine can actually use the password.
4. Keep password entry masked, avoid logging it, and avoid persisting it by default.
5. Keep the source document unchanged. Opening a protected file must not silently remove its protection.
6. Distinguish an incorrect password from an unsupported encryption/security scheme.
7. Offer opening with another installed compatible app when FORMA cannot handle that protection mode.

## Current capability

- **PDF:** FORMA currently uses the legacy Android PdfRenderer constructor that accepts only a file descriptor. That path does not accept a password. Android added password-aware PDF loading through LoadParams in API 35, including LoadParams.Builder.setPassword. This API is unavailable on devices below API 35, so it does not alone provide support across FORMA's Android API 26+ range. On API 35+, the platform renderer can be evaluated for password-protected PDFs; older versions require a separately reviewed PDF engine or a clear handoff to another app.
- **DOCX/XLSX/PPTX/ODF:** Full office document engines are not yet integrated. Password-protected office files are therefore not supported by FORMA's current native editors. Encrypted Office packages cannot be treated as ordinary unencrypted ZIP/XML documents.
- **Encrypted archives and other formats:** Not supported by the current app foundation.

## Implementation requirements

- Build a format-specific protection capability check; do not infer encryption only from filename extensions.
- Use a secure, transient password input and clear it from UI state after use or dismissal.
- Do not store passwords in preferences, recent-file metadata, crash reports, analytics, or draft recovery.
- Avoid repeated automatic retries. Provide a clear retry path after an incorrect password.
- Keep password processing offline for local document workflows.
- Review parser/library licence, maintenance, security history, native-code exposure, and Android API coverage before adding a third-party engine.
- Test correct and incorrect passwords, unsupported encryption modes, large files, provider-backed URIs, cancellation, process recreation, and source-file integrity.

## Acceptance criteria

A protected document is either opened after the user supplies a valid password using a supported engine, or FORMA clearly explains that the protection mode is unsupported and offers a safe external-app handoff. It must never claim success, corrupt the source, or silently remove protection.

## Platform reference

- [Android PdfRenderer](https://developer.android.com/reference/android/graphics/pdf/PdfRenderer)
- [Android LoadParams.Builder](https://developer.android.com/reference/android/graphics/pdf/LoadParams.Builder)
