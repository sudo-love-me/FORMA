# ADR-0007: Selective Rust processing engines

- **Status:** Accepted as an evaluation direction; no Rust runtime or engine dependency approved
- **Date:** 2026-12-25
- **Decision owners:** FORMA maintainers
- **Related documents:** `docs/ARCHITECTURE.md`, `docs/PDF_MODULE_SPEC.md`, `docs/ROADMAP.md`

## Context

FORMA is an Android-first, offline-first application with privacy as a core requirement. Kotlin and Jetpack Compose provide the current Android application foundation. Some future workloads—especially complex PDF operations, raster image processing, and large-file transformations—may benefit from a native processing engine.

Rust is a candidate for those workloads, not a reason to rewrite the application. The Paperbat project is a useful architectural reference because it separates reusable Rust document-processing logic from its user interfaces. Its implementation, performance claims, and dependency choices are not automatically suitable for FORMA or Android.

Introducing Rust also adds Android NDK/toolchain, ABI packaging, native debugging, memory-management, FFI, dependency, and security-maintenance costs. Those costs must be justified by measured benefits on real target devices.

## Decision

1. **Keep Kotlin as the Android host.** Kotlin remains responsible for Compose UI, navigation, lifecycle, accessibility, settings, Android permissions, Storage Access Framework (SAF), document-provider interaction, and application workflows.
2. **Evaluate Rust selectively for specialist processing.** Rust may be used behind FORMA-owned engine interfaces when a representative benchmark demonstrates a meaningful improvement in performance, memory use, reliability, portability, or maintainability.
3. **Use PDF processing as the first feasibility study.** Evaluate a narrowly scoped PDF operation or processing pipeline against the current Android baseline and other credible candidates. This is an investigation, not approval to replace the current PDF viewer or add a production dependency.
4. **Do not adopt Paperbat wholesale.** Study its boundaries and candidate components, but evaluate any reused code and every transitive dependency independently. Preserve required notices and confirm compatibility with FORMA's Apache-2.0 distribution before reuse.
5. **Do not add Rust to the production Android build yet.** No NDK, Cargo, JNI, UniFFI, Rust engine, or native binary dependency is approved by this ADR.

## Responsibilities and boundaries

### Kotlin / Android host

- Own SAF URI permissions and all Android file-provider interactions.
- Validate input selection, document size limits, and operation permissions.
- Provide bounded input data to the engine through a reviewed interface.
- Own temporary-file creation, location, cleanup, and final save/export operations.
- Own user-visible progress, cancellation, errors, and recovery behaviour.
- Ensure source files remain intact until an output has been fully written and verified.

### Rust processing library, if approved later

- Expose a small, versioned, FORMA-owned interface.
- Process only explicitly supplied input data and destinations; do not independently enumerate or access user storage.
- Avoid network access and telemetry in core processing.
- Return structured errors and bounded results; never allow a panic to unwind across the FFI boundary.
- Support cancellation or cooperative interruption for long-running work.
- Define memory, CPU, input-size, recursion, and decompression limits for untrusted documents.
- Avoid holding large duplicate copies of document data where streaming or bounded temporary files are practical.

## Android integration requirements

Any later prototype must evaluate JNI directly against a higher-level binding option such as UniFFI before selecting the interface technology. The choice must consider Kotlin ergonomics, generated binding stability, error mapping, ownership/lifetimes, maintenance, and testability.

A production integration must document:
- Supported Android ABIs and the project's minimum Android version.
- Reproducible Rust and Android NDK toolchain versions.
- Native library packaging, signing, and size impact.
- Threading rules; CPU-intensive work must not block the UI thread.
- Cancellation, lifecycle changes, and process-death behaviour.
- Allocation ownership and prevention of leaks or use-after-free errors.
- Panic containment and safe error translation.
- Native crash reporting and debugging approach.
- Offline operation and absence of silent network behaviour.

## Evaluation gates

Before any production dependency is proposed, publish a short evaluation report containing:

1. **Representative corpus:** synthetic or permission-cleared files covering ordinary, large, malformed, and edge-case documents.
2. **Correctness and fidelity:** output validation, rendering comparisons where applicable, metadata preservation, and regression tests.
3. **Performance:** startup cost, throughput, latency, peak memory, CPU use, and battery impact on entry-level and mainstream Android devices.
4. **Reliability and security:** fuzzing or equivalent parser robustness work, resource limits, failure recovery, and vulnerability response process.
5. **Distribution:** APK size and ABI impact, reproducible builds, dependency inventory/SBOM, licences, notices, and update ownership.
6. **Maintainability:** project activity, maintainers, release cadence, Android support, documentation, and long-term ownership by FORMA.
7. **Baseline comparison:** compare against the existing Android implementation and other credible engines; do not infer Android results from desktop benchmarks.

A Rust candidate should proceed only when it provides a material, repeatable benefit without unacceptable cost to compatibility, privacy, security, binary size, or maintenance.

## Alternatives considered

### Kotlin-only processing

Advantages: simplest Android integration, fewer native build and debugging concerns, and direct access to Android APIs.

Disadvantages: some specialist processing workloads may require more optimization or reuse than is practical in Kotlin.

This remains the default unless measurements justify otherwise.

### Full Rust rewrite

Rejected. Replacing the Android host, UI, lifecycle, and platform integration would add risk without a demonstrated benefit and would weaken the app's direct use of Android facilities.

### Adopt Paperbat as the PDF engine immediately

Rejected. Paperbat is a useful reference and potential source of candidates, but its Android integration, PDF feature coverage, dependency tree, performance, security posture, and distribution obligations have not been validated for FORMA.

### C++ or another native engine

Not ruled out. Candidates must be compared on the same requirements and devices; Rust is a preferred candidate to investigate, not an unconditional language mandate.

## Consequences

- Kotlin remains the only application implementation language in the current production build.
- The first Rust work, if scheduled, is a small isolated PDF-processing feasibility prototype.
- No existing module is blocked on Rust.
- No Rust dependency is added merely to pursue language uniformity.
- Local AI runtime decisions remain separate and must continue to be benchmarked on target devices.

## Revisit conditions

Revisit this decision after the PDF feasibility report, or when a clearly bounded processing workload demonstrates a measurable need for native code. Any production integration requires a separate implementation review, dependency/licence approval, security review, and CI/device validation.
