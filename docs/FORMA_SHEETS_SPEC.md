# FORMA Sheets — Excel Compatibility and Product Specification

**Status:** Implementation baseline  
**Target:** Android-first, offline-first spreadsheet editor  
**Reference product:** Microsoft Excel mobile, with desktop Excel workbook compatibility as the file-format target

## Product objective

FORMA Sheets is a native spreadsheet application. It must not be presented as a CSV editor. Its primary document is a workbook containing multiple worksheets, typed cells, formulas, styles, dimensions, and workbook metadata. CSV remains an import/export format with explicitly documented loss of workbook features.

The UX should use familiar Excel interaction patterns while adapting the ribbon and grid to a phone-sized touch interface. This means recognizable commands and workflows, not a pixel-for-pixel copy of Microsoft's proprietary UI or branding.

## Core interaction model

- Workbook title and save state in the top app bar; explicit open, create, save, save-as, export, undo, and redo actions.
- Excel-like ribbon tabs: Home, Insert, Formulas, Data, Review, and View. Commands are grouped and exposed through compact, scrollable mobile toolbars.
- Name box for cell/range navigation and a formula bar that switches between display and edit modes.
- Spreadsheet grid with row/column headers, active-cell border, range selection handles, multi-cell selection, horizontal/vertical scrolling, and frozen panes.
- Formula entry from the formula bar and directly into the active cell; formula results displayed in cells and expressions retained in the formula bar.
- Worksheet tabs with add, rename, reorder, duplicate, hide, and delete operations, subject to workbook integrity checks.
- Context actions for cells, rows, columns, and ranges; long-press and keyboard navigation where supported.
- Accessibility semantics for grid coordinates, selected ranges, toolbar commands, and editor focus.

## Functional parity target

### Workbook and file compatibility
- Native OOXML .xlsx import, editing, and export.
- Multiple worksheets, sheet names/order/visibility, workbook properties, defined names, and supported workbook relationships.
- Preserve unsupported OOXML parts on round-trip where possible; never silently discard features. If a file contains unsupported or risky content, show a specific compatibility warning and preserve the original source.
- CSV import/export with explicit active-sheet and data-loss confirmation.
- File access through Android Storage Access Framework; no broad storage permission and no network upload.

### Grid and editing
- Sparse workbook model; do not allocate a full Excel-sized matrix.
- Cell values: blank, text, numeric, boolean, date/time serial, formula, and spreadsheet error.
- Editing, multi-cell paste, fill/copy, cut/copy/paste, clear, insert/delete rows and columns, resize, hide/unhide, merge/unmerge, find/replace, and selection navigation.
- Undo/redo must cover every mutating operation and be bounded by memory policy.
- Clipboard import is untrusted input: enforce row, column, cell, and payload limits; parse TSV/CSV safely; never interpret pasted text as a formula unless the user explicitly enters a formula.

### Formula engine
- Formula parser and evaluator with Excel-compatible cell/range references, absolute and relative references, cross-sheet references, operator precedence, and deterministic error values.
- Dependency graph with incremental recalculation and cycle detection.
- Initial function coverage: SUM, AVERAGE, MIN, MAX, COUNT, COUNTA, IF, AND, OR, NOT, ROUND, ABS, CONCAT/CONCATENATE, LEFT, RIGHT, MID, LEN, TODAY/NOW with explicit clock semantics, DATE, YEAR, MONTH, DAY, and common lookup functions.
- Formula compatibility must be tracked by function and syntax. Unsupported functions remain preserved in the workbook and are reported; they must not be replaced with guessed values.
- Calculation mode and precision behavior must be documented. Never evaluate formulas with scripting, reflection, dynamic code execution, or network access.

### Formatting and presentation
- Font family/size/bold/italic/underline/strike-through, text and fill colors, borders, horizontal/vertical alignment, wrapping, merge, row height, column width, and number/date/currency/percentage formats.
- Conditional formatting and data validation in later parity phases.
- Themes and style IDs must be deduplicated to avoid unbounded style-table growth.

### Data and analysis
- Sort and filter with stable row semantics and range validation.
- Tables with headers, totals, and structured references in a later phase.
- Charts (column, bar, line, pie, area, scatter) with editable data ranges and chart properties.
- Freeze panes, split view, zoom, page setup, print preview, and PDF export.
- Search/replace, comments/notes, hyperlinks, and sheet protection in later phases.

## Architecture

- Kotlin + Jetpack Compose owns UI, workbook session lifecycle, navigation, Android SAF, file permissions, autosave orchestration, accessibility, and user-facing error handling.
- A FORMA-owned workbook domain model separates cell values, formulas, styles, worksheet metadata, and workbook metadata from UI state.
- Rust is evaluated for OOXML parsing/serialization, formula parsing/evaluation, dependency tracking, and large-range operations. It is not used for Compose UI or Android platform APIs.
- Kotlin calls a small versioned native interface. No Rust panic may cross the FFI boundary. Inputs and outputs are bounded and structured.
- Do not adopt a Rust crate solely on feature claims. Verify license, maintenance, dependency tree, Android NDK targets, malformed-file behavior, round-trip fidelity, and benchmark results on target devices before production adoption.
- Keep a pure Kotlin fallback or fail-closed capability boundary for operations that cannot safely load the native engine.

## Security and reliability requirements

- Treat every workbook as untrusted input, including ZIP central directories, XML entities, relationships, formulas, shared strings, style tables, and embedded objects.
- Reject path traversal, external relationship resolution, XML external entities, ZIP bombs, oversized entries, excessive compression ratios, excessive worksheet dimensions, deeply nested structures, malformed formulas, and integer overflow.
- Set explicit caps for compressed file size, expanded size, entry count, sheet count, rows/columns loaded into the viewport, cells per operation, formula length, dependency graph size, and recalculation time.
- Disable macros, VBA execution, external data connections, DDE, OLE activation, external links fetching, and all workbook-driven network access.
- Do not evaluate formulas by executing generated code. Parse to a typed AST and evaluate with bounded operations.
- Write to a new SAF destination or safe temporary document; verify the completed package before replacing/committing output. Never corrupt the source file on failure.
- Autosave recovery data using the existing encrypted local draft storage pattern. Never store workbook contents in plaintext preferences, logs, crash reports, or analytics.
- Structured logs may include operation names, duration, byte counts, and error categories, but never cell contents, formulas, file names containing personal data, or workbook metadata that identifies the user.

## Delivery gates

1. **Workbook foundation:** typed sparse model, multi-sheet state, safe .xlsx import/export, open/save-as, and round-trip fixture tests.
2. **Excel editing core:** grid selection, name box, formula bar, edit lifecycle, row/column operations, clipboard, undo/redo, and encrypted recovery.
3. **Formula engine:** parser, typed evaluator, dependency graph, recalculation, core function suite, cycle/error handling, differential fixture tests.
4. **Home ribbon:** styles, number formats, alignment, merge, resize, and common formatting workflows.
5. **Data and charts:** sort/filter, tables, chart creation/editing, freeze panes, search/replace.
6. **Compatibility hardening:** real-world XLSX fixture corpus, round-trip comparisons against Excel/LibreOffice, fuzzing, malformed ZIP/XML tests, memory/performance tests, and physical-device tests.

A phase is not complete until its tests and device acceptance checks pass. Do not label the module Excel-compatible based only on opening and saving a simple workbook.


## Current implementation status — 27 December 2026

PR #52 is the current implementation branch. It provides a Kotlin/Compose workbook editor, workbook-first entry, bounded OOXML/XLSX import/export, sparse typed cell model, a bounded formula evaluator, worksheet operations, core formatting, and hardware-backed encrypted recovery. Run #892 exposed two stale test expectations for unsupported worksheet-feature diagnostics; those assertions were corrected. XLSX import/export now preserves frozen-row and frozen-column pane settings, validates pane dimensions and orientation, and exposes metadata controls. Instrumentation covers row-only, column-only and combined pane round trips. The grid does not yet visually pin frozen rows/columns during scrolling; this remains a UI implementation gap. Run #898 failed only the new pane-orientation assertion because the test searched compressed ZIP bytes for XML text; corrected to inspect the uncompressed worksheet XML. Exact-head run #914 is queued on commit `03f550b3f52f1ae852f98e5ceeb6e74b65065f7b`; no pass is claimed. The importer rejects unsupported features and package parts rather than silently dropping them, including defined names, merged cells, data validation, conditional formatting, hyperlinks, filters, sheet protection, drawings, tables, rich-text runs, special formulas, and unknown package parts. The original source remains untouched when import is rejected. Formula CONCAT/CONCATENATE now enforces the cell-text limit incrementally to avoid oversized intermediate allocations. This does not complete the parity target above. Charts, tables, data validation, conditional formatting, slicers, PivotTables, named ranges, broad formula coverage, cross-sheet calculation and full Excel round-trip compatibility remain incomplete or unsupported. The main branch does not contain this implementation until PR #52 is merged.

## Current implementation boundary — 27 December 2026

PR #69 merged the first FORMA Sheets implementation baseline. The current implementation includes workbook home/editor entry, a multi-sheet workbook model, a bounded formula parser/evaluator and function catalogue, formatting controls, XLSX import/export, package/resource limits, export read-back verification and encrypted workbook recovery. Exact-head CI passed, including Android instrumentation tests.

This baseline is not full Excel Mobile parity. Data validation, merged cells, pivot tables, slicers, charts, named ranges and several advanced OOXML features are not implemented. Unsupported workbook content is rejected explicitly rather than silently discarded. Real-workbook compatibility testing with Excel Mobile and Google Sheets, physical-device testing, and feature-by-feature parity remain open work.

