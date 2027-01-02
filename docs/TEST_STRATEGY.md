# FORMA test and verification strategy

**Status:** Working baseline; acceptance criteria and coverage should be expanded alongside requirements.

## Verification principles

- Verification asks whether the implementation meets its requirements; validation asks whether it solves the users' actual task.
- A passing build is not equivalent to passing tests, emulator testing, physical-device testing, or user acceptance.
- Record commit SHA, app/build variant, workflow/test run, environment, exact result, defects, and limitations.
- Never use real private documents or personal data as test fixtures. Prefer synthetic or permission-cleared corpus files.

## Test levels

| Level | Purpose | Minimum evidence |
| --- | --- | --- |
| Static checks | Find source/configuration defects without running the app | Lint/static-analysis result |
| Unit | Verify isolated parsing, validation, calculations, and state transitions | Named test cases and result |
| Integration | Verify connected storage, document, and engine boundaries | Reproducible scenario and result |
| UI/system | Verify user workflows end-to-end | Steps, expected/actual result, screenshots where useful |
| Emulator | Verify installation, launch, lifecycle, and representative Android behavior | Emulator image/API, commit, workflow result |
| Physical device | Verify OEM, hardware, provider, keyboard, and performance behavior | Exact device model, Android build, test cases, evidence |
| User acceptance | Verify that the founder can complete intended tasks | Tester, scenario, outcome, issues |

## Required workflow coverage

1. Install, launch, navigate, and recover from activity recreation.
2. Select local files through SAF; test read-only and writable providers.
3. Reopen recent files after process restart and permission revocation.
4. Handle missing, moved, unsupported, malformed, and oversized files without destructive side effects.
5. Save/export, cancel, simulate provider write failure, retry, and confirm source preservation.
6. Exercise PDF rendering and page navigation with ordinary, large, tall, malformed, and encrypted samples where supported.
7. Exercise editor draft autosave, background flush, force-stop/restart, explicit discard, and successful save.
8. Verify clipboard, keyboard, accessibility, font scaling, contrast, touch targets, compact layouts, reduced motion, and light/dark themes.
9. For Scan Studio, verify camera permission gating, multi-page capture/review/delete, PDF bounds, cancellation, destination failure, SHA-256 read-back verification and retention of unsaved captures.
10. For Convert Studio and Page Editing Studio, verify selectable-text-only extraction, TXT/DOCX output validity, page separators, selected-page note placement, bounded input/output and source preservation on cancellation/failure.
11. For Study Studio, verify encrypted persistence/recovery, timer deadline pause/resume/expiry behavior, Leitner scheduling, accessibility semantics, reduced motion and process-restart boundaries.
12. Verify offline operation and ensure no document-content network transfer occurs without explicit user action and disclosure.

## Current physical test devices

- Samsung Galaxy A33.
- Samsung Galaxy A07.

Record exact model variant, Android version/build, app commit, provider app, and available storage state in each test report. These two devices do not establish coverage for every supported Android version or OEM.

## Exit criteria

A release candidate requires:
- All release-blocking requirements implemented or explicitly deferred by a recorded decision.
- Required CI checks passing on the exact candidate commit.
- No unresolved critical/high data-loss, privacy, or security defect without explicit risk acceptance.
- Physical-device coverage for the release's key workflows.
- Accessibility and compatibility review for the claimed support range.
- Known limitations, release notes, dependency/licence inventory, and recovery guidance.
- Recorded user acceptance for critical user workflows.

## Evidence record

Use the test report template in the master engineering standard and record results in `docs/VERIFICATION_LOG.md`. Requirement links and test identifiers belong in `docs/TRACEABILITY.md`.


## Current physical-device plan

See [PHYSICAL_DEVICE_TEST_PLAN.md](PHYSICAL_DEVICE_TEST_PLAN.md). All Galaxy A33 and A07 cases remain Not Run until physically executed; CI and emulator outcomes must be recorded separately.


## Default output directory coverage

- Unit-test output title sanitization, control-character removal, empty-name fallback and maximum title length.
- Instrument the custom create-document contract: correct action/category/MIME/title, no initial URI without a configured folder, cancellation parsing, result URI parsing and malformed MIME rejection.
- Verify SAF grant acquisition requires read and write flags, verifies the persisted grant, rolls back only newly acquired flags on failure, and preserves grants referenced by the in-app SAF browser or recent documents/collections.
- Verify settings replacement/clear, stale-reference handling, Android grant revocation, normal-picker fallback, write-grant downgrade when only read-only references remain, and cancellation-safe cleanup of temporary Backup Restore destination grants.
- Physical-device cases ATP-024–ATP-029 cover onboarding, save dialogs, settings, revocation and shared SAF grant lifecycle on Galaxy A07 and A33.

- Verify the first-export prompt defers exactly the initiating save action: selecting a folder resumes it with the selected initial directory; Not now, folder-picker cancellation and grant failure resume it with the normal picker; a still-loading preference falls back to the normal picker rather than dropping the action. The transient prompt and continuation share lifecycle so rotation cannot restore a dialog without its pending callback.


## Coroutine cancellation in file workflows

- Compose effects and launched file operations must rethrow `CancellationException`; do not convert cancellation into a normal file/provider error or continue UI-side completion work.
- Cover SAF state restoration, image preview loading, and asynchronous DOCX/XLSX export paths with cancellation-aware exception handling.
- Unit-test the shared cancellation guard: cancellation is rethrown unchanged, while an ordinary I/O failure remains eligible for safe user-facing error handling.


## Study Studio regression coverage — flashcard draft ownership

- Create two synthetic study sets with distinct IDs.
- Enter an unsaved question/answer draft in set A; switch to set B and assert both fields are empty.
- Switch back to set A and assert the abandoned draft is not carried over.
- Return to the set list and assert the draft is cleared.
- Save a card successfully and assert the draft clears only after persistence succeeds.
- Confirm drafts are not written to plaintext preferences, logs or saved-state bundles.
## Motion and reduced-motion integration coverage

- Verify the shared motion policy is used by Home, Study Studio and other integrated destinations; do not reintroduce screen-local observers.
- Unit-test motion preference mapping and reduced-motion policy. On device, test enabled/disabled transitions, Android system animation scale, TalkBack, font scaling and configuration changes.
- Combined PR #100 exact-head run #2044 passed build, JVM tests, lint and emulator instrumentation. Physical OEM acceptance remains outstanding.

## Research Online and FORMA AI Home combined navigation coverage

- The shared resolveFormaPrimaryDestination(isResearchOnlineOpen, isFormaAiOpen) policy is the single source for destination identity and rendering.
- Test the sequence: AI Home open → accepted Research Online share → Research Online foreground → Back/close → AI Home restored.
- Test both destinations active, Research Online alone, AI Home alone and neither open. Preserve Research Online → AI Home Back order.
- Verify Android Sharesheet exposes one canonical plain-text receiver; malformed/oversized payloads remain rejected and unreviewed source text is never passed to inference.
- Unit tests cover the combined resolver sequence; emulator integration passed in PR #100 run #2044. Chrome Sharesheet and external search chooser acceptance remain physical-device checks.

## Local inference prototype coverage

- Verify bounded staging, metadata limits, symlink/regular-file handling, atomic publication, cancellation before worker start, cancellation after reset, cancellation during native load/generation and cleanup.
- Confirm inference works with network disabled and that no cloud fallback, credentials, source text or model contents are logged.
- PR #93 run #2043 and combined PR #100 run #2044 passed real offline inference. Physical import, sustained operation, cancellation/reload, memory, thermal and stability tests remain outstanding.

## FORMA AI Home pilot coverage

- Verify bounded text import rejects malformed, oversized and unsupported content before retaining it.
- Confirm Study context remains local, transient note text is not persisted, and external search requires explicit user confirmation after disclosure.
- Verify Back navigation restores the prior destination and activity recreation does not resurrect stale transient content.
- Emulator and automated coverage passed in PR #100 run #2044; OEM lifecycle, chooser, accessibility and font-scaling checks remain physical-device work.
## Library import destination-copy coverage

- Verify the user-initiated SAF source picker requests only document read access, uses a bounded unique selection, and handles cancellation without creating a destination.
- Verify a separate Create Document destination picker is presented for each source and cancellation stops the remaining queue.
- Test empty, exact-limit and over-limit streams; zero-length reads; provider metadata unavailable/malformed; metadata-query timeout/cancellation; copy timeout/cancellation; source/destination URI equality; and destination read-back mismatch.
- Confirm the source remains byte-identical after success, cancellation, provider failure and Activity recreation.
- Confirm only a read-back-verified destination is added to encrypted recent-file metadata and that the read grant is retained only for the Library reference.
- Confirm failed destination files are not automatically deleted; inspect synthetic empty/partial/unindexed artifacts and remove only the known test artifact manually.
- JVM and Android instrumentation coverage is recorded in PR #97/PR #100. ATP-040 covers real SAF providers, process/lifecycle behavior, TalkBack and source preservation on Galaxy A07/A33.


## Provider cancellation and bounded document I/O regression coverage

- Exercise provider query cancellation before, during and after registration. Confirm the Android CancellationSignal is cancelled when the coroutine job is cancelled and that the completion handle is disposed after normal completion.
- Exercise bounded document reads with empty input, exact limit, first byte over limit, zero-length bulk reads, invalid/oversized limits and thread interruption. Confirm partial bytes are never returned after a limit violation.
- Verify SAF metadata, open/read, share and save operations are dispatched off the main thread. Test slow and failing document providers and confirm cancellation does not become a normal metadata fallback or false save success.
- Verify Activity recreation/backgrounding while a provider operation is active does not mutate the source or silently discard the draft. Any incomplete destination must be surfaced as an interrupted/failed operation.
- Combined PR #100 exact-head run #2095 passed bounded-read/provider-cancellation JVM tests, debug and unsigned release builds, debug/release lint, Android instrumentation, emulator install/launch and real offline prototype inference. Physical provider/OEM acceptance remains pending on Galaxy A07/A33.
