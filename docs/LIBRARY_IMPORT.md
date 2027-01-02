# Library import destination-copy workflow

**Status:** Draft implementation on PR #97 and integrated draft PR #100. Not merged to main.
**Architecture:** Local-first Android Kotlin + Jetpack Compose; Android Storage Access Framework (SAF).

## User flow

1. The user taps an Import action in Library/Files.
2. FORMA launches Android's document picker for the explicitly selected source document(s). The custom contract requests read-only, persistable document access and validates, deduplicates and bounds the returned document URIs.
3. FORMA opens a Create Document picker for each selected source, one at a time. The user chooses the destination and confirms the destination filename.
4. FORMA copies the source to that destination using bounded streaming.
5. FORMA reads the destination back and verifies both byte count and SHA-256 before adding the destination URI to encrypted recent-file metadata.
6. The original source is never moved, modified or deleted.

The picker is the permission boundary. FORMA does not request broad storage access or a runtime all-files permission. The source is not registered as the imported Library item; the verified destination copy is.

## Resource and integrity bounds

| Control | Limit / behavior |
|---|---|
| Selected documents | Maximum 10 per batch |
| Individual file | Maximum 250 MiB |
| Aggregate successful copies | Maximum 500 MiB |
| Provider metadata query | 30-second timeout, on Dispatchers.IO |
| Individual copy | Five-minute timeout, on Dispatchers.IO |
| Copy buffer | 8 KiB |
| Verification | Destination read-back byte count and SHA-256 equality |
| Library registration | Only after read-back verification; encrypted URI metadata |

A provider-reported size is an early rejection hint, not trusted proof of actual size. The stream itself enforces the limit. Unknown, negative or unavailable provider sizes do not bypass the stream bound.

## Failure and lifecycle behavior

- Invalid/tree source URIs, invalid destination URIs, source/destination equality, oversize data, provider errors, timeouts and read-back mismatch fail without reporting import success.
- Coroutine cancellation is rethrown. Provider metadata queries do not convert cancellation/interruption into a normal missing-name/MIME fallback.
- Cancelling a destination picker stops the remaining queue. A previously completed and verified destination remains registered.
- FORMA does not automatically delete a failed destination. Generic SAF providers do not expose a reliable, portable way to prove that a returned URI represents a newly created disposable file rather than an existing user document. A partial or complete-but-unindexed destination may remain; inspect it before retrying and remove only a known synthetic test artifact.
- If Activity recreation interrupts destination selection/copy, the queue is not automatically resumed. The UI reports interruption, the source remains unchanged, and the user can reselect the source and retry.
- A destination provider may leave an empty or partial file after cancellation or write failure. FORMA does not claim secure deletion or provider-wide cleanup.

## Privacy and storage

- Document bytes are copied only between the user-selected SAF source and destination providers. FORMA adds no app-owned upload or cloud-processing path.
- The destination URI and metadata are stored through the existing encrypted recent-document store using Android Keystore-backed key material.
- Only the destination's read grant is retained for the Library recent-file reference.
- Provider errors are converted into generic authored messages. Diagnostic logging may include a stable operation label and exception class only; never log document content, filenames, full URIs or provider exception messages.
- A user-selected cloud document provider remains an external provider; its own account, sync, network and retention behavior is outside FORMA's control and should be considered by the user.

## Verification

- JVM coverage: bounded stream copy, exact SHA-256, empty files, zero-length reads, oversize rejection, provider-query cancellation/interruption and import status recovery.
- Android instrumentation: custom SAF picker intent flags, URI parsing/deduplication, cancellation and destination picker contract.
- Combined PR #100 CI run #2084 passed emulator instrumentation and install/launch smoke tests, including real offline prototype inference.
- Physical acceptance: ATP-040 on Samsung Galaxy A07 and Galaxy A33. Emulator success is not provider/OEM acceptance.
