# ADR-0008: FORMA Sheets workbook architecture and Rust evaluation

- **Status:** Proposed implementation direction; native dependency not yet approved
- **Date:** 2026-12-27
- **Decision owner:** Sole founder and maintainer (sudo-love-me)
- **Related:** ADR-0007 selective Rust processing engines; docs/FORMA_SHEETS_SPEC.md

## Context

The initial Sheets Quick Tool change (PR #48) reuses a CSV editor and creates a blank CSV-backed grid. That is useful as a navigation stub, but it is not a spreadsheet workbook editor and cannot satisfy the Excel compatibility target. FORMA needs a workbook domain model, OOXML package handling, formula evaluation, worksheet management, and an Excel-familiar mobile interaction model.

The existing ADR-0007 does not approve a Rust runtime. Any Rust adoption for Sheets must therefore be a measured, separately reviewed decision and must not bypass the existing dependency, reproducibility, ABI, security, and CI requirements.

## Decision direction

1. Kotlin and Jetpack Compose remain responsible for the Android application, UI, lifecycle, SAF, file permissions, accessibility, autosave, and user-facing workflows.
2. The spreadsheet UI will be built around a FORMA-owned typed workbook model rather than CSV rows.
3. Evaluate Rust for the computational workbook core, specifically OOXML parsing/serialization, formula parsing/evaluation, dependency tracking, and large-range operations.
4. Do not choose a library based on a feature list alone. The candidate must pass license and maintenance review, Android target compilation, dependency audit, malformed-document testing, XLSX round-trip tests, and representative performance benchmarks.
5. Keep the file-format compatibility layer separate from the formula calculation engine. An XLSX library that can preserve formula text is not necessarily capable of calculating formulas.
6. No production native dependency is approved by this ADR. The first Rust milestone is a reproducible Android NDK feasibility spike with a tiny versioned FFI and tests, not a broad unreviewed dependency addition.

## Candidate assessment

- calamine is a pure-Rust spreadsheet reader. It is useful as a read-side candidate, but it is not by itself an editing/writing solution.
- rust_xlsxwriter is a capable writer for new workbooks, but it does not edit existing workbooks and does not calculate formulas itself.
- The Rust excel crate advertises reading, writing, and limited in-place editing of existing workbooks. Its public overview does not establish full Excel formula calculation or complete OOXML round-trip fidelity. It is a candidate for a controlled spike, not an approved production dependency.
- Any additional formula engine must be evaluated independently for Excel function coverage, semantics, cycle handling, locale/date behavior, and Android compatibility.

## FFI and safety requirements

- Use a small, versioned, FORMA-owned C ABI or generated binding layer after comparing JNI and UniFFI on ergonomics, stability, binary size, and testability.
- Pass byte buffers and explicit lengths; validate all lengths before allocation or copying.
- Return structured error codes and bounded output buffers. No panic may unwind across FFI.
- No network access, telemetry, filesystem enumeration, or Android API access in the Rust core.
- Apply limits to ZIP expansion, XML parsing, worksheet dimensions, cell count, formula length, dependency count, execution time, and memory.
- Support cancellation or cooperative interruption for long operations.
- Build and test all shipped Android ABIs in CI with pinned Rust and NDK toolchains; preserve reproducible builds and dependency lockfiles.

## Consequences

The work is larger than a CSV editor enhancement and must ship in reviewable phases. The UI can progress independently from the native engine, but no user-visible XLSX compatibility claim is permitted until import/edit/export round trips and formula behavior are verified against a fixture corpus and physical devices.
