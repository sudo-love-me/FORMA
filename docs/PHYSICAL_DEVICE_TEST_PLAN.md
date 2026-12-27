# FORMA Physical-Device Test Plan

**Status:** Prepared; execution pending physical access  
**Prepared:** 27 December 2026  
**Devices:** Samsung Galaxy A33 and Samsung Galaxy A07  
**Rule:** Emulator results must never be recorded as physical-device results.

## 1. Test record requirements

For every test run, record:
- Test run ID and date/time.
- Device model, Android version, One UI version and available storage.
- FORMA version, build variant and exact Git commit SHA.
- Test case ID and preconditions.
- Exact steps, expected result and actual result.
- Pass / Fail / Blocked.
- Defect link and sanitized evidence, if any.
- Tester.

Do not include user documents, personal data, credentials, signing keys or unredacted file paths in screenshots/logs.

## 2. Install and launch

| ID | Test | Expected result |
|---|---|---|
| DEV-001 | Install the supplied debug APK over a clean install. | Install succeeds without granting unrelated permissions. |
| DEV-002 | Launch FORMA after installation. | App reaches the home screen without crash or ANR. |
| DEV-003 | Force-stop and relaunch. | App starts and navigation state is safe. |
| DEV-004 | Rotate device and change display/font scale. | Layout remains usable; no critical controls are clipped. |
| DEV-005 | Enable TalkBack and navigate primary actions. | Interactive controls expose meaningful accessible names and logical focus order. |

## 3. FORMA Sheets

| ID | Test | Expected result |
|---|---|---|
| SHEETS-001 | Open Discover → FORMA Sheets. | Workbook Home appears before the editor. |
| SHEETS-002 | Create a blank workbook and enter text/numbers. | Values appear in the correct cells and remain after navigation. |
| SHEETS-003 | Use the formula dropdown and apply supported formulas. | Formula text is accepted; supported results and error states are correct. |
| SHEETS-004 | Use undo and redo across edits. | Each action restores the expected workbook state without losing later edits. |
| SHEETS-005 | Search a populated worksheet. | First matching cell is selected; no match and empty-query states are clear. |
| SHEETS-006 | Apply formatting and fill color. | Selected cell style changes and survives save/reopen where supported. |
| SHEETS-007 | Add, rename and switch worksheets. | Worksheet identity, order and cell contents remain correct. |
| SHEETS-008 | Import a valid multi-sheet XLSX file. | Supported content is loaded and unsupported content fails closed with a clear message. |
| SHEETS-009 | Export XLSX to a user-selected destination. | File is written, read back and verified before the recovery draft is cleared. |
| SHEETS-010 | Deny or revoke access to the selected document provider. | FORMA reports failure; the original workbook and encrypted recovery copy remain intact. |
| SHEETS-011 | Edit a workbook, force-stop FORMA, reopen Sheets and choose recovery. | Latest encrypted draft is offered and restored with its workbook identity. |
| SHEETS-012 | Import a malformed/oversized workbook. | Import rejects it within bounded resource limits without crash or ANR. |
| SHEETS-013 | Open a workbook with long text, many cells and multiple sheets. | App remains responsive within documented limits; no silent truncation. |
| SHEETS-014 | Enter deeply nested formulas or long reference chains. | Formula returns a bounded error; app does not crash or hang. |
| SHEETS-015 | Use landscape mode, on-screen keyboard and larger font scaling. | Grid, formula bar and toolbar remain usable. |

## 4. PDF Signature Studio

| ID | Test | Expected result |
|---|---|---|
| PDF-001 | Open a representative PDF. | Preview renders without corrupting the source. |
| PDF-002 | Draw, type and import a signature. | Each supported method creates a usable signature preview. |
| PDF-003 | Undo, redo, erase and clear. | Only the intended signature changes are applied. |
| PDF-004 | Change available fonts and compare cursive/handwritten styles. | Styles remain visually distinguishable and labels are accurate. |
| PDF-005 | Place and resize a signature on a PDF page. | Preview and final output match the selected placement. |
| PDF-006 | Export to a new destination and reopen. | Export completes and the output can be reopened. |
| PDF-007 | Cancel export or revoke destination access. | Original source remains intact and the user receives a clear failure/cancel state. |

## 5. Reliability, storage and privacy

| ID | Test | Expected result |
|---|---|---|
| REL-001 | Test with low available storage. | Save/export fails visibly; original data remains intact. |
| REL-002 | Interrupt a save/export operation. | No success message is shown before completion; recovery remains available. |
| REL-003 | Force-stop during autosave. | Previously committed encrypted draft remains recoverable. |
| REL-004 | Use app offline. | Offline features remain available; network-dependent features explain their requirement. |
| PRIV-001 | Inspect app behavior during local document operations. | No silent document upload occurs. |
| PRIV-002 | Review diagnostic logs. | No document contents, secrets or unnecessary personal data are logged. |
| PRIV-003 | Verify encrypted workbook recovery on the device. | Draft encryption succeeds only with hardware-backed Android Keystore; if hardware-backed storage is unavailable, FORMA fails closed and never falls back to plaintext or software-only secret storage. |

## 6. Execution status

All cases are **Not Run** until tested on the physical device. Do not convert emulator or CI results into physical-device passes.

| Device | OS/build | App commit | Result | Date | Tester |
|---|---|---|---|---|---|
| Samsung Galaxy A33 | Pending | Pending | Not Run | Pending | Pending |
| Samsung Galaxy A07 | Pending | Pending | Not Run | Pending | Pending |

## 7. Release gate

Physical-device testing is a release gate for workflows that handle user documents, signatures, workbook data and recovery. Any failure involving data loss, export corruption, unauthorized upload, sensitive-data exposure, crash on valid bounded input or inaccessible critical action blocks release until resolved and retested.
