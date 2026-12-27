# ADR-0001: Evaluate GridCraft as a replaceable spreadsheet engine

- **Status:** Proposed — evaluation only; production adoption not approved
- **Date:** 2026-12-27
- **Scope:** FORMA Sheets on Android

## Context

FORMA Sheets needs a substantially more capable spreadsheet calculation and workbook engine while retaining FORMA's native product experience. The current implementation is a Kotlin/Compose editor with a deliberately bounded XLSX codec and a limited formula evaluator. PR #69 merged this Kotlin/Compose baseline with bounded formula evaluation, XLSX import/export, encrypted recovery and explicit rejection of unsupported content rather than silent data loss.

GridCraft provides a Rust spreadsheet engine with a Kotlin/Compose Android application. Public documentation advertises a broad formula library, dynamic arrays, XLSX support, charts, data features and PivotTable commands. The upstream engine explicitly identifies itself as alpha and estimates approximately 50% readiness for real-world work. The Android app README does not, by itself, prove full PivotTable create/edit/refresh parity.

FORMA's current Android baseline is compileSdk 36 and minSdk 26. GridCraft Android's documented build setup requires Android SDK API 37, JDK 17+, NDK 29.0.14206865, pinned Rust and cargo-ndk; its Android Gradle configuration was reviewed as minSdk 29. This is a compatibility and product-support issue, not a detail to silently change.

## Decision

Create an isolated evaluation of GridCraft as a replaceable engine behind a FORMA-owned Kotlin adapter.

Do not:
- Fork or adopt GridCraft's complete Android application as FORMA's UI.
- Add GridCraft's Rust/native dependencies to the production application yet.
- Raise FORMA's minimum Android version without an explicit product decision.
- Remove the current Sheets engine or change PR #69's merged baseline based only on README claims.

FORMA continues to own Workbook Home, navigation, accessibility, SAF file access, lifecycle, encrypted recovery, save/export semantics and user-facing capability states.

## Alternatives considered

1. **Continue extending the current Kotlin engine only.** Lowest integration risk, but the existing limited parser, formula evaluator and OOXML implementation create a large long-term compatibility burden.
2. **Adopt the full GridCraft Android app.** Offers an existing mobile UI and broad feature set, but would replace FORMA's product UX, complicate branding/navigation and tie FORMA to a young app-level implementation.
3. **Use GridCraft Rust engine behind a FORMA adapter.** Preferred evaluation path because it isolates the calculation and workbook engine while preserving FORMA's UI and app lifecycle. It still carries native build, FFI, security, compatibility and maintenance risks.
4. **Use a different spreadsheet engine.** Remains an option if GridCraft fails the POC gates.

## Consequences

### Positive
- Avoids rebuilding a large formula and workbook model from scratch if the engine passes validation.
- Preserves FORMA's native mobile UI and existing app architecture.
- Makes engine replacement possible through a narrow adapter.
- Establishes measurable gates for XLSX fidelity, PivotTables, performance and security.

### Negative
- Adds Rust, NDK, cargo-ndk, native ABI and Kotlin binding complexity if adopted.
- May require a compileSdk update and a decision about minSdk 29 versus FORMA's minSdk 26.
- Requires ongoing upstream security and compatibility maintenance.
- Alpha readiness means additional engineering and user-visible limitations are likely.

## Security, privacy and accessibility impact

Imported workbooks are untrusted. Before adoption, the engine and adapter must be tested for ZIP bombs, XML entity/DTD attacks, path traversal, malicious relationships, macros/OLE/DDE, external connections, formula resource exhaustion, parser panics, FFI ownership errors and native crashes. A source review of the Android wrapper found unbounded plaintext workbook staging in app cache and direct writes to provider URIs; FORMA must not inherit those behaviours. Workbook data must remain local unless the user explicitly invokes a disclosed cloud feature. Temporary/recovery data must be bounded, encrypted using Android Keystore-backed keys, and cleaned up on all terminal paths. Saves must preserve the original until a complete replacement is verified; where SAF cannot provide atomic replacement, the UI must use a safe new-document workflow. No workbook content may enter logs.

The engine does not own UI accessibility. FORMA must retain accessible Compose controls, scalable text, touch targets, screen-reader labels, keyboard support and adaptive layouts.

## Verification required before acceptance

Follow the staged gates in [GridCraft evaluation](../sheets/GRIDCRAFT_EVALUATION.md):
1. Pin and audit source, licenses, assets and transitive dependencies.
2. Build the Android app and isolated engine reproducibly.
3. Prove the Kotlin/native adapter's lifecycle and error handling.
4. Run a real-world XLSX round-trip corpus.
5. Verify formulas, charts, tables, data validation, slicers and PivotTable workflows.
6. Benchmark and resilience-test on Galaxy A33 and A07.
7. Compare against the current FORMA implementation and record a final go/no-go decision.

No adoption is approved until the POC passes all evaluation gates and the sole founder and maintainer, `sudo-love-me`, approves the trade-offs.
