# FORMA Android Physical-Device Acceptance Plan

## Current artifact selection rule — 2 January 2027

- **Integration PR:** #100, branch `integration/forma-pre-device-2027-01-02`.
- **Last verified candidate snapshot:** PR head `7d41a32fb1d0a40868fa4379349ed485917f8383`; Android CI [run #2111](https://github.com/sudo-love-me/FORMA/actions/runs/53278001890) passed on that exact head.
- **Artifact selection:** use only `forma-debug-apk` from the latest successful Android CI run whose PR `head_sha` exactly matches the live PR #100 head. The branch may advance after this snapshot; if it does, run #2111 and its artifact are historical and must not be used for current acceptance.
- **Last verified debug artifact:** ID `18457518862`, ZIP SHA-256 `12772402166ac4ff3a6f38b90b959b4ecf7b948be6a4ed3cc6250fa9d3b4ab5c`; regular APK SHA-256 `2972908d447aee30e0d274b6b39b5599115a815fcaf11f54e0e694ce52efcd6e`. Artifact expires 16 January 2027.
- **Regular FORMA APK:** artifact contains only `app-debug.apk` and `app-debug.apk.sha256`. The separate prototype APK is excluded.
- **Signing status:** CI debug APK is for acceptance testing only; it is not production-signed and must not be distributed as a stable release.
- **Target devices:** Samsung Galaxy A07 and Samsung Galaxy A33. Emulator success is not physical-device acceptance.

**Status:** Proposed test procedure; results are not yet recorded.  
**Applies to:** Samsung Galaxy A33 and Samsung Galaxy A07.  
**Purpose:** Provide a repeatable, non-programmer-friendly procedure for checking real-device behavior before accepting Android changes or considering a release.

This plan supplements automated verification. A successful emulator run does not replace physical-device testing or user acceptance. Execute only the scenarios supported by the build under test. If a workflow is not implemented, record **Not Applicable — not implemented**, not Pass.

**Build rule:** For the integrated pre-device acceptance suite, download only the `forma-debug-apk` artifact from the latest successful Android CI run whose `head_sha` matches current PR #100 `head_sha`. The artifact contains only app-debug.apk and app-debug.apk.sha256; do not install the separate prototype APK. Verify and record the checksum, exact commit, app version, device model, Android build and provider. Do not use historical PR #87 artifacts or superseded PR #100 artifacts. This is a debug acceptance build, not a production-signed release.

**Debug-signing limitation:** GitHub-hosted runners use a runner-generated Android debug keystore. Different CI runs may therefore have different debug certificates, and an APK from a later run may not install as an in-place update over an earlier CI debug build. Use a clean test installation. Before uninstalling an existing FORMA build, save any user-created documents to user-selected storage and confirm no app-private drafts are needed; uninstalling clears app-private data. Production upgrade/migration testing remains Not Run until a founder-controlled production signing key is configured.

## 1. Authority and references

Use this plan with:

- The official FORMA Team Governance & AI-Assisted Development Policy.
- FORMA Master Design & Engineering Standard v1.0, especially its verification/validation distinction and test-report record.
- `docs/REQUIREMENTS_BASELINE.md`, particularly FRM-002, FRM-003, FRM-004, FRM-010 through FRM-015, FRM-020, FRM-030, FRM-032, FRM-040, FRM-041, FRM-043, FRM-044, and FRM-045.

This procedure is a project test plan. It is not a claim of NASA, ECSS, Apple, or WPS certification or compliance.

## 2. Test record — complete before testing

Copy this block into the test report for each device/build:

| Field | Value |
|---|---|
| Test run ID | `FORMA-ATP-YYYYMMDD-DEVICE-01` |
| App version / version code | |
| Git commit SHA / PR | |
| APK source | CI artifact URL or release location |
| Device | Galaxy A33 / Galaxy A07 |
| Android version / security patch | |
| Available storage before test | |
| Network state | Wi-Fi / mobile / airplane mode |
| Tester | |
| Date and local time | |
| Result summary | Pass / Fail / Blocked / Not Applicable |
| Defect links | |
| Evidence location | Written results and redacted log excerpt only if needed; no screenshots required |

Run the same applicable scenarios on both devices. Record differences rather than assuming the phones behave identically.

## 3. Safety and preparation

1. Back up any personal files that could be affected. Use disposable test documents, not private or irreplaceable files.
2. Install the exact APK intended for the test and record its version and commit.
3. Confirm the device has enough free storage for test copies.
4. Prepare a small test set:
   - a plain-text file;
   - a CSV file with a header and several rows;
   - a valid, ordinary PDF with multiple pages;
   - a tall-page or unusually large PDF, if available;
   - a valid image;
   - a malformed or unsupported file for error handling.
5. Use files whose contents are safe to disclose to the test team. Do not capture personal document content in evidence.
6. Confirm the source files are backed up and note their names and sizes so that source preservation can be checked.
7. Record whether each test provider is local device storage or a cloud-backed document provider. Cloud provider availability can depend on its own app/account and is not evidence of FORMA uploading content.

## 3.1 Install the current debug APK using Android's interface

1. Open the live [PR #100 page](https://github.com/sudo-love-me/FORMA/pull/100) and confirm the current head SHA.
2. Open the latest successful [Android CI workflow run](https://github.com/sudo-love-me/FORMA/actions/workflows/android-ci.yml) whose recorded PR `head_sha` exactly matches that live PR head. Do not use a run that is in progress, cancelled, failed, or tied to an earlier commit.
3. Download the `forma-debug-apk` artifact from that run. Confirm its artifact metadata identifies the same PR head SHA. Do not use run #2111's artifact if the PR has advanced beyond `7d41a32fb1d0a40868fa4379349ed485917f8383`.
4. Extract the ZIP with the phone's file manager or a computer. The artifact must contain `app-debug.apk` and `app-debug.apk.sha256`. Verify the APK checksum against the checksum file before installation. If the contents or digest differ, stop.
5. Install only `app-debug.apk` for regular FORMA testing. The separate local-inference prototype is not part of ordinary FORMA acceptance and is not included in this artifact.
6. Open `app-debug.apk` from Downloads or the file manager. If Android asks, allow **Install unknown apps** only for the app used to open the APK, install FORMA, then disable that permission again.
7. If Android reports a signature/package conflict, do not uninstall an existing FORMA installation until any data you need has been exported or backed up. CI debug signing is not a stable production identity; a clean install may be required.
8. Record the APK SHA-256, exact CI run and PR head SHA, device model and Android version in the test record. No ADB, PowerShell or source-code changes are required for these tests.

No screenshots are required. Report each scenario as Pass, Fail, Blocked or Not Run, with the step number and exact visible error text where applicable.

## 4. Result rules

- **Pass:** The observed behavior meets every stated expected result.
- **Fail:** The behavior contradicts an expected result, data is lost/corrupted, the app crashes, or the user cannot recover.
- **Blocked:** The scenario could not be completed because of a device, provider, account, environment, or build problem. Explain the blocker.
- **Not Applicable — not implemented:** The feature is not present in the tested build. Do not count this as a pass.
- **Not Run:** The scenario was not attempted.

For every Fail or Blocked result, record the exact step, expected result, observed result, device, app version and exact visible error text. A redacted log excerpt may be added only if needed; screenshots are not required. Do not include document contents, account details, tokens, or other sensitive information.

## 5. Physical-device scenarios

### ATP-001 — Install, launch, and basic stability

**Traceability:** FRM-002, FRM-040

1. Install the recorded APK.
2. Launch FORMA from the app launcher.
3. Navigate through each currently implemented bottom-navigation destination.
4. Open and close the main available screens.
5. Press Android Back from an open screen and from a nested workflow.
6. Background the app, return to it, and repeat the basic navigation.

**Expected:** The app installs and launches; available destinations respond; Back navigation is predictable; no crash, frozen screen, or unexpected loss of current work occurs.

### ATP-002 — File selection and Storage Access Framework behavior

**Traceability:** FRM-010, FRM-011, FRM-012

1. Use FORMA's file-selection/import action to select a test file from device storage.
2. Repeat using each available document provider (for example, the device's local document picker and any installed provider).
3. Open a supported file.
4. Return to the file list and reopen the same file.
5. Where the provider supports it, remove or revoke access to the selected item, then try to open it again.
6. Use the app's recovery action to select the file again.

**Expected:** FORMA uses the provider-returned document access rather than assuming a raw filesystem path. It does not silently move, delete, or upload the source. If access is revoked or the provider item becomes unavailable, FORMA reports the problem and offers a clear reselection path.

**Record:** Provider name/type, file type, whether persisted access was granted, and the observed recovery behavior.

### ATP-003 — Recent-file list and source preservation

**Traceability:** FRM-011, FRM-013

1. Open several test documents.
2. Return to the workspace and inspect Recent Files.
3. Close FORMA and launch it again.
4. Check that recent entries remain available.
5. Remove a recent entry if the UI provides that action.
6. Confirm the original source file still exists and can be opened independently through the provider.

**Expected:** Recent entries behave as documented and survive restart where required. Removing a recent entry must not delete the source document.

### ATP-004 — Save, Save As, cancellation, and failure behavior

**Traceability:** FRM-011, FRM-015

Execute only for editor/file types that the build actually supports.

1. Open a disposable editable test document.
2. Make a small, recognizable change.
3. Use the normal Save action, if available.
4. Reopen the saved document and verify the change.
5. Use Save As/export to create a second copy in a provider destination.
6. Cancel a Save As operation before confirming the destination.
7. Where safely possible, attempt a write to a read-only or unavailable destination, or simulate provider unavailability.
8. Reopen the original source and compare it with the pre-test copy.

**Expected:** The app reports success only after the provider write completes. Cancellation does not create a misleading success message. A failed write is reported clearly; the source remains intact and recoverable. The exported copy can be reopened and checked.

**Do not** deliberately fill a personal device's storage to force a failure. Use a controlled test destination or record Blocked if no safe failure simulation is available.

### ATP-005 — Draft recovery across backgrounding and process restart

**Traceability:** FRM-011, FRM-040

1. Open the text-note editor if implemented.
2. Enter a unique, non-sensitive test phrase.
3. Wait for the app's normal autosave/debounce interval.
4. Navigate away or background the app, then return.
5. Force-stop the app through Android Settings (not merely swipe it away from Recents).
6. Launch FORMA again and inspect draft recovery.
7. Repeat after making a second edit and immediately backgrounding the app.

**Expected:** The latest confirmed saved draft is restored according to the app's documented recovery behavior. The app does not claim a save that did not complete. Record any lost characters and the timing of the last edit.

### ATP-006 — PDF reader rendering and navigation

**Traceability:** FRM-020, FRM-032, FRM-042

1. Open the valid multi-page PDF.
2. Navigate to the next and previous pages.
3. Enter the first page, last page, zero, a number beyond the page count, and non-numeric input where the UI allows it.
4. Open the tall-page or unusually large PDF.
5. Open the malformed/unsupported PDF.
6. Close the reader and reopen the original file independently.

**Expected:** Valid pages render and page navigation remains within document bounds. Invalid page input is rejected with understandable feedback. Large or unusual pages do not crash the app or freeze it indefinitely. Malformed input fails safely with an error; the source remains unchanged.

**Record:** PDF page count, approximate file size, whether any page failed, and observed responsiveness. A successful preview does not prove all PDF features are supported.

### ATP-007 — Image preview and resource handling

**Traceability:** FRM-010, FRM-032

1. Open a representative image.
2. Confirm the image preview appears and can be closed.
3. Repeat with a large image that is safe for the device's available memory.
4. Try an unsupported or malformed image.
5. Reopen the original image outside FORMA to confirm it remains unchanged.

**Expected:** Supported images preview without a crash. Unsupported or malformed images produce a recoverable error. The source is not modified by previewing.

### ATP-008 — CSV editor workflow

**Traceability:** FRM-010, FRM-015, FRM-032

Execute only if the CSV editor is present in the tested build.

1. Open the test CSV.
2. Inspect the header and several rows.
3. Edit one cell and use Undo/Redo if available.
4. Save/export a copy.
5. Reopen the exported copy in FORMA or another trusted CSV viewer.
6. Try an empty or malformed CSV if safe test data is available.

**Expected:** Values remain associated with the correct rows/columns. Undo/Redo behaves as labelled. Exported data can be reopened. Errors do not silently overwrite the original.

### ATP-009 — Offline behavior

**Traceability:** FRM-030

1. Enable airplane mode and ensure Wi-Fi/mobile data are off.
2. Launch FORMA.
3. Open a local test document through the local provider.
4. Exercise supported local-only viewing/editing and save/export actions.
5. Restore network connectivity after the test.

**Expected:** Core local workflows that are represented as offline-capable continue without requiring an account or network connection. If a provider itself requires network access, record that provider limitation separately; do not attribute it to FORMA without evidence.

This scenario checks offline usability only. It does not replace code review, network inspection, or a dedicated test that verifies no document content is transmitted.

### ATP-010 — Keyboard, clipboard, and text input

**Traceability:** FRM-004, FRM-045

Execute in text/CSV editing screens that are implemented.

1. Enter text using the on-screen keyboard.
2. Move the cursor and select a word or range.
3. Copy and paste harmless test text.
4. Use Back while the keyboard is visible.
5. Change focus between fields.
6. Test a longer line and multiline text.

**Expected:** Text input remains legible and editable; the keyboard does not permanently cover required controls; cursor, selection, copy, and paste behave predictably; Back dismisses the keyboard before unexpectedly leaving the editing task.

### ATP-011 — Accessibility and touch interaction

**Traceability:** FRM-004

1. Enable Android TalkBack and navigate the primary workspace and implemented file workflows.
2. Confirm interactive controls announce meaningful labels and state.
3. Navigate without relying on color alone.
4. Increase system font/display size.
5. Check that important controls remain visible and reachable.
6. Check touch targets and spacing on both devices.

**Expected:** Core navigation and file actions can be identified and operated with accessibility services. Text remains readable at larger settings; controls are not clipped or made unreachable. Record any unlabeled icon, confusing reading order, contrast concern, or obstructed action.

### ATP-012 — Compact layout, orientation, and system interruption

**Traceability:** FRM-003, FRM-040

1. Exercise the app in the normal portrait configuration on both phones.
2. If the device/app supports it, rotate to landscape and inspect the same workflows.
3. Change font/display size and repeat the main navigation and editor checks.
4. Receive a harmless system interruption (for example, a notification) while viewing or editing a disposable test document.
5. Return to FORMA.

**Expected:** Core controls remain reachable and the current workflow remains understandable. Any unsupported orientation behavior is recorded as a limitation rather than silently marked Pass.

### ATP-013 — Unsupported and malformed file recovery

**Traceability:** FRM-012, FRM-014, FRM-032, FRM-041

1. Select a file type not listed as supported by the tested build.
2. Select a malformed test file.
3. Observe the error and available recovery actions.
4. Return to the file list and open a known-good supported file.

**Expected:** FORMA does not misidentify unsupported content as a supported document. Errors are understandable and recoverable; the user can return to the file list and continue working.

## 6. User acceptance review

After technical scenarios, the founder may independently perform the core tasks they expect to use:

- Find and open a local document.
- Navigate the workspace.
- View a supported PDF.
- Create or edit a note if that capability is present.
- Save/export a copy if that capability is present.
- Recover from an unsupported file or unavailable permission.

For each task, record: **Could the tester complete it? What was confusing? Was the result what they expected?** Product acceptance is the sole founder's decision; a technical Pass alone is not user acceptance.

## 7. Defect severity guidance

| Severity | Example | Required response |
|---|---|---|
| Critical | Source document lost/corrupted; private content transmitted without consent; app cannot launch | Stop acceptance; block release candidate; investigate immediately |
| High | Save reports success but output is missing; repeatable crash in a core workflow; permission failure with no recovery | Block affected workflow/release gate until resolved |
| Medium | Navigation, layout, or accessibility defect with a workaround | Record, assign, and agree whether it blocks the change |
| Low | Cosmetic inconsistency with no functional impact | Record for prioritization |

## 8. Completion and evidence

A device test run is complete only when:

- The tested APK and commit are identified.
- Both Galaxy A33 and A07 results are recorded, or an explicit reason is given for a missing device.
- Every applicable scenario has a result.
- Failures and blockers have defect references or written explanations.
- Evidence contains no private document content or credentials.
- The tester records whether the intended user task was achieved.

Attach the completed report to the relevant PR or release record. Update `docs/VERIFICATION_LOG.md` only with actual results. Never convert an unrun, blocked, or emulator-only scenario into a physical-device Pass.


## 9. Additional FORMA Sheets and Signature Studio scenarios

These scenarios supplement the original ATP cases for the newer FORMA Sheets and PDF Signature Studio workflows. Execute only when the tested build includes the feature. Unsupported items are Not Applicable — not implemented.

### ATP-014 — FORMA Sheets Workbook Home and editor

**Traceability:** FRM-010, FRM-011, FRM-032

1. Open Discover → FORMA Sheets.
2. Confirm Workbook Home appears before the editor.
3. Create a blank workbook, enter text and numbers, then navigate between cells.
4. Add, rename and switch worksheets.
5. Use formula dropdown, supported formulas, undo and redo.
6. Search a populated worksheet and test no-match/empty-query states.
7. Apply supported formatting and fill color.
8. Export to a new destination, reopen and compare the workbook.

**Expected:** Workbook Home is the entry point; supported actions behave as labelled; formulas produce expected values/errors; export is read back and verified; the original source remains intact.

### ATP-015 — XLSX import limits and unsupported content

**Traceability:** FRM-012, FRM-032, FRM-041

1. Import a valid multi-sheet XLSX containing text, numbers, booleans and supported formula source cells.
2. Import a malformed archive, a package with duplicate entries, unsafe paths, duplicate relationships or non-empty ZIP directory entries.
3. Import a workbook with excessive cells, dimensions, styles, relationships or oversized parts.
4. Import a workbook with unsupported active content, macros, external relationships, defined names, merged cells, data validation, conditional formatting, hyperlinks, filters, sheet protection, drawings, tables, rich-text runs, special formulas or unknown package parts.

**Expected:** Supported data round-trips within documented limits. Malformed, oversized or unsupported content is rejected with a clear error; the original source remains untouched. FORMA does not silently strip unsupported package parts or worksheet/workbook features, and does not crash.

### ATP-016 — Encrypted workbook recovery

**Traceability:** FRM-011, FRM-040, FRM-041

1. Edit a workbook and wait for the encrypted recovery status to confirm a successful save.
2. Force-stop FORMA and relaunch.
3. Open FORMA Sheets Workbook Home and choose Recover unsaved workbook.
4. Confirm the recovered workbook contains the latest confirmed edits and correct worksheet identity.
5. Create or open a different workbook while a previous recovery exists.
6. Confirm FORMA does not silently overwrite the earlier recovery; explicitly recover or discard it.
7. Test the confirmed discard flow and verify that the recovery card disappears only after successful cleanup.

**Expected:** Recovery uses Android Keystore hardware-backed authenticated encryption. If hardware-backed key storage is unavailable, the app fails closed and never falls back to plaintext or software-only secret storage. A prior unsaved workbook cannot be silently overwritten by a different workbook.

### ATP-017 — XLSX export integrity and recovery retention

**Traceability:** FRM-011, FRM-015, FRM-041

1. Export a workbook to a provider that supports creating and reopening documents.
2. Confirm export success is shown only after the destination can be read back and its bytes match the expected output.
3. Repeat with a provider/destination that denies reopening or fails writes, if a safe test environment is available.
4. Cancel Save As before confirming a destination.

**Expected:** The encrypted recovery draft is cleared only after successful read-back verification. If write/read-back verification or cleanup fails, FORMA retains the recovery copy and reports the condition. Cancellation does not claim success.

### ATP-018 — Formula and resource-exhaustion boundaries

**Traceability:** FRM-032, FRM-041

1. Enter supported formulas and verify expected results.
2. Enter invalid formulas and circular references.
3. Enter deeply nested formulas and long cell-reference chains.
4. Open a workbook at the documented cell, dimension, style and range limits.
5. Try a workbook that exceeds those limits.
6. Use CONCAT/CONCATENATE on a range containing multiple maximum-length text cells and confirm the result is rejected without freezing or crashing.

**Expected:** Unsupported or excessive formulas return bounded spreadsheet errors. Oversized concatenation returns a spreadsheet error before building an oversized intermediate result. Import rejects content beyond configured limits. The app remains responsive and does not crash, hang or allocate unbounded resources.

### ATP-019 — PDF Signature Studio

**Traceability:** FRM-010, FRM-011, FRM-032, FRM-041

1. Open a disposable multi-page PDF.
2. Draw a signature, type a signature, and import a signature image where supported.
3. Test undo, redo, erase and clear.
4. Compare Cursive (bundled Satisfy), Dancing Script, Casual and other available fonts; confirm Cursive and Dancing Script are visibly distinct.
5. Confirm the preview and placed/exported signature use the same typeface and appearance.
6. Place and resize the signature on a page.
7. Export to a new destination and reopen the PDF.
8. Cancel export or simulate provider write failure.

**Expected:** Signature editing is predictable; preview and final placement match; Cursive is visually distinct from Dancing Script; source PDF remains unchanged; export is verified; failure/cancellation does not destroy the working signature or source.

### ATP-020 — Password-protected PDF signing and password visibility

**Traceability:** FRM-066, FRM-067

1. Select a supported password-protected PDF through the normal file picker.
2. Confirm FORMA keeps the selected document and presents a password prompt rather than returning to the picker.
3. Confirm the password field is masked by default. Enter an incorrect password and verify a clear error appears while the same PDF remains selected for retry.
4. Toggle password visibility on and off. Confirm the entered value does not change and the accessibility action name changes between Show password and Hide password.
5. With the correct user password, verify the document opens with its user-level restrictions; verify signing requires the owner password where the PDF permissions require it.
6. With the correct owner password, sign a disposable document and export to a new destination.
7. Reopen the signed output with the expected password and verify that encryption and applicable permissions remain intact.
8. While the password is revealed, send FORMA to the background and resume it. Confirm the field is masked again.
9. Cancel the password prompt and force-stop/relaunch before retrying. Confirm the password is not restored from a draft, recent-file metadata or logs.

**Expected:** Password processing stays local; the selected PDF is not silently discarded after an incorrect password; reveal/hide does not mutate the value; backgrounding remasks the field; passwords are not persisted or logged; signed output retains the supported PDF encryption/permission state. Record unsupported encryption modes as Not Applicable/Unsupported, not Pass.

### ATP-021 — Study Studio learning, timers, encrypted persistence and accessibility

**Traceability:** STU-001 through STU-009; FRM-004; FRM-030

Run on both Samsung Galaxy A33 and Galaxy A07 using synthetic study content only.

1. Open Discover → Study Studio while offline. Create two study sets with short titles, notes and at least three flashcards each. Confirm both sets and their cards appear.
2. Save a notes edit and a Feynman explanation. Leave the set, return, and confirm the latest successfully saved content remains.
3. Review a flashcard. Confirm the question appears before the answer; reveal and hide the answer using both the card and labelled control. Navigate previous/next and select a card from the list.
4. Use Blank page. Enter a response before revealing reference notes. Confirm learner text and reference content are distinct and that clearing the response does not alter saved notes.
5. Use Due review. Confirm a correct self-assessment advances the Leitner box and a missed response returns the card to Box 1. Confirm the displayed schedule matches 1/2/4/9/14-day intervals.
6. Start a 15-minute mixed practice test. Confirm questions rotate across both study sets. Pause after a short interval, wait while paused, then resume. Confirm the countdown resumes from the preserved remaining time rather than continuing while paused. Switch to another method while running, return, and confirm the timer remains paused with accurate remaining time. Reset and complete/timeout behavior using a test build or controlled test clock if available; do not wait 15 minutes unless needed.
7. Start a focus session and a break. Confirm pause/resume, reset, mode-exit pause, and the long-break recommendation after four completed focus blocks. Confirm the timer does not continue in the background after leaving its mode.
8. Use Concept map. Save at least two valid directed relationships and confirm the local preview matches them. Enter a malformed multiple-arrow relationship and confirm save is rejected with clear, non-sensitive feedback.
9. Force-stop and relaunch FORMA. Confirm study sets, notes, flashcards, Leitner progress, Feynman text and concept-map text are restored. Confirm timers are not restored and are documented as in-memory only.
10. Remove a disposable study set. Confirm it disappears from the library and its cards/notes are no longer presented. Treat this as logical removal from the active encrypted dataset, not proof of secure erasure from storage remnants or backups.
11. With TalkBack enabled, navigate all six methods, flashcard review, timer controls, save/remove actions and error/status messages. Confirm tappable cards announce as buttons, controls have meaningful labels, state changes are announced, and reading order is logical.
12. Increase font/display size and test portrait and landscape where supported. Confirm fields, method selectors, timer controls, progress and action buttons remain reachable without clipping or horizontal scrolling.
13. Enable Android's reduced-animation setting (or remove animations at system level if that is the device's supported control). Navigate between methods and reveal answers. Record whether transitions appropriately reduce or stop motion; any unsupported behavior is a defect to report, not an assumed Pass.
14. If safely reproducible, make secure storage unavailable or use a test installation with invalidated Keystore state. Confirm Study Studio fails closed, does not show plaintext fallback, offers a retry path, and never reports a failed save as successful. Do not delete production/user study data to create this condition.

**Expected:** Study workflows preserve the approved learning rules and remain offline. Timer pause/resume and mode exit use accurate remaining time. Encrypted study data survives process restart; timer state does not. TalkBack, larger text and system motion settings do not make core controls inaccessible. Storage/key failures preserve fail-closed behavior and truthful status.

**Record:** Device/model, Android version, app commit, TalkBack/font/motion settings, timer action sequence, observed results, and any defect. Do not capture private study content in screenshots or logs.
 

### ATP-022 — Scan Studio and multi-page camera capture

**Traceability:** PR #87 implementation scope; FRM-011, FRM-015, FRM-032 and FRM-064 where applicable. Camera capture does not currently have a dedicated formal FRM requirement ID.

1. Open Discover → Scan Studio → Quick Scan. Confirm Android requests camera permission only after the user explicitly enters the scanner.
2. Deny camera permission. Confirm the screen explains the requirement and offers a clear retry/settings path without crashing. Grant permission and confirm the camera preview starts.
3. Capture at least three synthetic paper pages. Confirm the page count increments and thumbnails appear in capture order.
4. Open a captured-page preview, close it, then delete a page. Confirm only the selected page is removed and remaining pages retain their order.
5. Capture another page and create a PDF. Confirm the Android document picker opens for a destination.
6. Cancel the destination picker. Confirm the captured pages remain available and the app does not claim a save.
7. Save to a local device destination. Reopen the PDF independently and verify page count, page order, legibility and orientation.
8. Confirm the saved document appears in Scan Library / Recent Files where applicable and opens from there.
9. Repeat with airplane mode enabled and a local destination.
10. Start a scan, press Back/Close, choose Keep scanning, then repeat and confirm Discard scan explicitly removes the unsaved temporary capture from the active workflow.
11. If a safe provider failure can be reproduced, attempt save to a destination that refuses writes or read-back. Confirm FORMA does not report success and retains the captured pages for retry. Do not fill device storage.
12. Background and resume during camera preview. Confirm CameraX is rebound to the active lifecycle and no camera resource remains active after leaving the scanner.
13. Record any camera permission denial, camera-in-use conflict, low-storage failure, preview stall, overheating, crash or unexpected memory pressure.

**Expected:** Camera permission is least-privilege and user-initiated; multi-page capture/review/delete works; PDF creation is bounded; save success follows read-back byte verification; failed/cancelled saves retain the scan; the source captures are not exposed in logs. A physical camera test is mandatory because emulator CI cannot validate the actual camera pipeline.

### ATP-023 — Convert Studio and Page Editing Studio

**Traceability:** FRM-011, FRM-015, FRM-059, FRM-061, FRM-062 and FRM-064 where applicable.

1. Open a multi-page PDF containing selectable text and launch Convert Studio.
2. Review the extraction preview. Confirm the displayed limitation states that layout, images, tables, charts and OCR are not reconstructed.
3. Export to TXT with page separators enabled. Reopen the output and confirm page text and separators.
4. Repeat with page separators disabled. Confirm page text remains in order without blank page breaks.
5. Export to DOCX. Reopen the document in a trusted viewer and verify that the text is present and the file is a valid DOCX package.
6. Use an image-only PDF. Confirm the app does not claim OCR extraction and reports that no selectable text is available.
7. Test malformed, unsupported, oversized and newline-heavy PDFs. Confirm bounded processing, a clear safe error where limits are exceeded, and no source modification or app crash.
8. Open a password-protected PDF. Confirm the password field is masked by default, wrong-password retry is safe, and correct-password extraction works locally. Toggle Show, background FORMA, then resume; confirm the field is remasked and cleared before another attempt.
9. Open Page Editing Studio with a multi-page PDF. Navigate to a non-first page and add a short supported text note.
10. Preview the result and save it to a new destination. Reopen the output and confirm the note is on the selected page and the original source remains unchanged.
11. Cancel export or use a safe failing destination. Confirm no success message is shown and the source remains intact.
12. Repeat with invalid/overlong note text if the UI permits input. Confirm validation prevents unsupported characters/lengths before export.

**Expected:** Conversion extracts selectable text only and accurately communicates fidelity limitations. Page Editing adds a bounded page-content text note, not a movable annotation object. Both workflows save a separate output and preserve the source on cancellation/failure.

## 10. Result status for current devices

No physical-device execution is claimed by this plan. All cases remain Not Run until completed on the actual Galaxy A33 and Galaxy A07. Record emulator/CI results separately.


## SAF folder-browser acceptance — PR #70

Run these cases on both the Samsung Galaxy A33 and A07. Use a test folder containing only synthetic, non-sensitive files.

| Case | Steps | Expected result |
|---|---|---|
| Select a folder | Open FORMA Files, choose a folder through Android's folder picker, grant read access | Selected folder appears; no broad storage permission is requested; write access is not retained |
| Restart restoration | Force-stop and relaunch FORMA | Selected folder is restored only while the persisted read grant remains valid |
| Nested browsing | Open several nested folders, then navigate back to the root | Correct folder contents and breadcrumb/path are shown; navigation remains bounded |
| Open supported files | Open a synthetic PDF, image, CSV and text file from the selected tree | Existing document workflows open the correct file; recent entry is stored without exposing document content in logs |
| Provider metadata bounds | Use a test provider/folder with many children or unusually long names where available | Listing stops at the configured child limit and rejects invalid metadata without crashing |
| Permission revoked | Revoke FORMA's folder access in Android settings or remove the grant through the provider | Access fails closed with reselection guidance; no stale file content is shown as current |
| Switch selected folder | Choose a different test folder while recent files still reference the first | New selection is restored; old tree grant remains only while recent/collection references require it |
| Remove recent references | Remove recent items and collection references from the old tree | The old tree grant is released only after all references are removed |
| Remove selected folder | Use the folder removal control | Selected-tree metadata is removed; referenced recent files remain usable only while their persisted read grant remains |

Record the Android provider/package, device model, Android build, app commit, exact result and any failure. Never use private documents or include document content in screenshots/logs. If a provider-specific case cannot be reproduced safely, record Blocked/Not Run rather than Pass.

## ATP-038 — Privacy-disclosed external search handoff (Galaxy A07 / A33)

**Purpose:** Verify the explicit research-query disclosure and Android search chooser. This test does not validate search-provider privacy, source accuracy or local AI synthesis.

**Preconditions**
- Install `app-debug.apk` from the combined integration `forma-debug-apk` artifact ID `18452708797`, produced by Android CI [run #2084](https://github.com/sudo-love-me/FORMA/actions/runs/53265750375) on application-code head `9e2e6f8fcc753f76810d462a64944a98bf91b9c9`. Artifact ZIP SHA-256: `f94ce3f40f9e72cc48f90e673cb01c172289e23bf52e879a6830d3be1cf48605`; expires 16 January 2027. Debug build only; not production-signed.
- Record device model/variant and Android version.
- Use a non-sensitive synthetic query such as `photosynthesis study guide`. Never enter account, health, financial, personal or private document information.

**Steps**
1. Open FORMA → AI Unified Home → Research.
2. Enter the synthetic query and tap **Search online**.
3. Verify that FORMA displays the disclosure before launching another app. Confirm it explains external query handling, possible provider retention, no automatic attachment of Study/Work context and possible data charges.
4. Tap **Cancel**. Verify FORMA remains open and no search app is launched.
5. Tap **Search online** again, then tap **Continue**.
6. Verify Android displays the system search-app chooser or an available search handler. Select a browser/search app if offered.
7. Verify the external app receives the entered query and FORMA remains in the background. Do not infer that FORMA can see search results.
8. If no compatible handler is available, verify FORMA displays its safe fallback message and does not crash.
9. Repeat with a query containing Unicode characters. Verify it remains intact and no malformed text is sent.
10. Verify that no selected Study Studio notes or Work document content appears in the external search query.

**Expected**
- No external app opens before the explicit disclosure confirmation.
- Cancel performs no handoff.
- Continue sends only the bounded query using Android `ACTION_WEB_SEARCH`.
- FORMA does not make a direct network request and has no research-specific `INTERNET` permission.
- No compatible search handler results in a safe message, not a crash.
- Query text is not written to logs or persistent app storage.

**Record**
- Device and Android version.
- Available chooser targets and selected app.
- Whether cancel prevented handoff.
- Whether the selected app received the exact query.
- Any crash, missing handler, accessibility issue or disclosure text clipping.

**Pass condition:** all expected behavior is observed on each target device. If `ACTION_WEB_SEARCH` is unsupported on a device, record the limitation; do not silently replace it with a hard-coded provider URL or add direct networking.

## ATP-030 — Research Online browser Sharesheet import

**Traceability:** Research Online bounded external-search handoff and explicit user-shared source intake; see `docs/RESEARCH_SOURCE_CONTRACTS.md` and PR #94.

Run on both the Samsung Galaxy A33 and Galaxy A07 using only public pages and synthetic search text. Record the exact app commit, Android build, Chrome version and device model.

1. Install `app-debug.apk` from the combined integration `forma-debug-apk` artifact ID `18452708797` (run #2084; see the artifact details at the top of this plan) and launch FORMA.
2. Open **Research Online**, enter the synthetic query `photosynthesis study guide`, confirm the external-search handoff and choose Chrome.
3. In Chrome, use the three-dot menu and select **Share**, then choose FORMA. Do not select a private page, account page or personal content.
4. Confirm FORMA opens the Research Online share-preview flow. The preview must display only bounded text supplied by Android; no page is fetched or opened by FORMA.
5. Review the preview and explicitly confirm import. Confirm one source appears in the current Research Online session inbox and is identified as an Android Sharesheet source.
6. Repeat the share, but cancel/dismiss the preview. Confirm no source is added.
7. Open a public page with a short synthetic paragraph. Select a short passage, use Android's text-selection Share action and choose FORMA. Confirm the bounded passage is previewed and enters the inbox only after explicit confirmation.
8. Repeat with a URL-only browser share. Confirm it is shown as URL metadata only and FORMA does not fetch the URL.
9. If a safe test fixture is available, repeat with an unsupported attachment/share type. Confirm the Research Online receiver does not import it and does not crash.
10. Background and resume FORMA during preview. Confirm the preview is either safely retained by the current activity flow or dismissed without silently importing content. Record the actual result.
11. Leave Research Online and return to it. Confirm session-only sources follow the documented activity/session lifecycle and no source is unexpectedly persisted across recreation.
12. Capture only non-sensitive screenshots of the preview and inbox. Do not include private browser history, account details, page contents unrelated to the synthetic test, or raw Intent/log payloads.

**Expected:** Chrome's page-share and text-selection share flows reach FORMA's single `ACTION_SEND` / `text/plain` receiver. URI metadata accompanying text is ignored and never dereferenced; bounded `EXTRA_TEXT` may be used when ClipData contains URI-only items. Unsupported streams, nested intents, top-level data URIs, malformed/oversized text and conflicting text remain rejected. Import requires explicit preview confirmation; cancellation adds nothing. No browser page is fetched, no source content is sent to an inference runtime, and no private content is logged.

**Record:** Device/model, Android build, Chrome version, app commit SHA, share type (page URL or selected text), preview outcome, confirmation/cancellation outcome, inbox result, any error message and any lifecycle anomaly. Do not record raw shared text in the test report.

**Status:** Not Run — physical-device acceptance required. Emulator receiver-registration tests do not establish Chrome/provider compatibility.


## Default output directory — Galaxy A07 and A33

| ID | Test | Steps | Expected result |
|---|---|---|---|
| ATP-024 | Optional first-export folder setup | Open Files and browse without opening a file or export action. Then invoke a generated-file export (for example PDF-to-Word). Choose a folder in the optional prompt; repeat with Not now and with cancelling the folder picker. | Ordinary Files navigation shows no permission or output-folder prompt. Choosing a folder resumes the same export automatically in Android's create-document picker. Not now/cancel resumes the same export in the normal save picker without a second tap. No broad storage permission is requested. |
| ATP-025 | Select and persist folder | From the first-export prompt or Settings → Permissions & Privacy, choose a test folder through Android's SAF picker. Complete the export, then close/reopen FORMA and export another test file. | Folder selection persists with a scoped read/write grant; supported save dialogs start in the selected folder; the user confirms each filename and save. |
| ATP-026 | Default location for output | Save a text note, DOCX, CSV, XLSX, Slides export, scan PDF, image-to-PDF, PDF-to-Word, converted document, edited PDF, signed PDF, signature PNG, PDF Reader export and backup. Also open Backup Restore and select its restore destination. | Supported Android save dialogs and the restore destination picker open at the chosen folder when the provider honours EXTRA_INITIAL_URI. Filename remains editable; user confirms each save. Cancellation preserves source/editor state. |
| ATP-027 | Change and clear | Change the folder in Settings, save a test copy, then clear the default folder and start another export. | New folder is used after change. After clear, normal Android save picker is used. Existing files are not moved. |
| ATP-028 | Cleared or unavailable grant | Clear the default folder in FORMA Settings and export a test copy. If the Android/provider UI exposes a safe way to revoke or make the test folder unavailable, repeat without clearing app data. | FORMA does not pass an unverified initial URI; normal save picker remains usable; no crash or loss of source/editor state. |
| ATP-029 | Shared SAF tree grant | Select the same tree for the default output folder and the in-app read-only SAF browser. Add recent-file/collection references, then change/remove the browser selection and clear/replace the default folder. | Browser and recent-file/collection features retain read access. Write access is retained only while the default output setting references the tree, then downgraded to read-only while other references remain; the full grant is released only when no references remain. |

Record device model, Android build, provider/package, app commit, exact output type and result. Use synthetic files only; do not include folder URI, filenames or document contents in logs/screenshots.


### ATP-036 — Default FORMA Output Directory and SAF grant lifecycle

**Purpose:** Verify user-selected default output folder persistence, export routing, permission revocation/recovery and source preservation.

**Test build:** Install `app-debug.apk` from the combined integration `forma-debug-apk` artifact ID `18452708797` (run #2084; see the artifact details at the top of this plan). Debug build only; not production-signed.

**Devices:** Galaxy A07 and Galaxy A33. Test at least the Android DocumentsUI local provider; record provider and OS/One UI version.

**Steps:**
1. Open FORMA Settings and choose Default Output Directory. Select a local writable folder through Android's SAF folder picker and grant access.
2. Confirm the setting shows a safe folder label, not a raw URI. Force-stop/reopen FORMA and confirm the selection remains available.
3. Export representative DOCX, PDF, XLSX, CSV and presentation outputs. Confirm Android's Create Document picker opens in the selected folder where the provider supports an initial URI.
4. Complete each save, reopen the output and verify content. Confirm success is shown only after the provider write completes; original source files remain unchanged.
5. On a fresh app profile, start an export and decline/cancel the first default-folder prompt. Confirm the current export continues through the normal Save picker and no default grant is persisted.
6. Revoke the selected tree permission in Android settings or make the provider unavailable. Start another export; confirm a clear reselect path. Cancel reselect and confirm normal Save picker fallback.
7. Clear the default folder in Settings. Confirm later exports no longer use the previous initial folder and unrelated recent/browser tree grants remain intact.
8. Test a read-only or failing provider and low-storage condition. Confirm errors are visible, partial output is not reported as success, and the source remains intact.
9. Test TalkBack on the setting, prompt, folder picker handoff and clear action. Confirm accessible labels and logical focus.
10. Repeat offline using a local provider. If a cloud-backed SAF provider is selected, verify that the provider's own transfer/sync behavior is user-initiated and not a silent FORMA fallback.

**Expected:** SAF-only user selection; encrypted app-private URI reference; least-privilege persisted read/write grant; safe revocation recovery; normal Save picker fallback; no source mutation or premature success; no raw URI/document content in logs.

**Record:** Device/OS, provider, folder type, operation, expected/actual result and defect IDs. Mark A07 and A33 separately.


### ATP-034 — Shared motion and reduced-motion behavior

**Purpose:** Verify the app-wide motion provider, immediate interaction behavior when Android animations are disabled, and lifecycle-safe settings observation.

**Test build:** Install `app-debug.apk` from the combined integration `forma-debug-apk` artifact ID `18452708797` (run #2084; see the artifact details at the top of this plan). Debug build only; not production-signed.

**Devices:** Galaxy A07 and Galaxy A33, recording Android/One UI version, display size and font scale.

**Steps:**
1. With Android animation scales enabled, launch FORMA and navigate between Home, Files, Sheets, Study Studio and PDF. Confirm transitions are brief and do not delay taps, Back or save actions.
2. In Files, switch List/Grid and open/close a folder. In Study Studio, change study methods and carousel selection. Confirm selection and navigation state remain correct.
3. Enable Android's Remove animations accessibility setting or set animator, transition and window animation scales to 0 in Developer options. Return to FORMA and repeat the same workflows.
4. Confirm transitions become immediate, content does not jump/clip, and all actions remain available. Re-enable animation scales and confirm motion returns without restarting FORMA.
5. Change animation settings while FORMA remains open; confirm the UI responds without duplicate observers, crashes or stale state.
6. Background and resume FORMA, rotate/recreate the activity where supported, and repeat navigation. Confirm no crash, leaked observer or lost destination.
7. With TalkBack enabled, traverse carousel items and use Previous/Next custom actions. Confirm the selected item is announced and focus order remains logical.

**Expected:** No motion when platform animation settings disable it; no action is blocked by animation; selection, Back stack, focus and layout remain deterministic; observer is removed when the owning composition is disposed.

**Record:** Device/OS, font scale, animation setting, exact steps, expected/actual result and defects. Mark each device separately; emulator results do not substitute for this test.

### ATP-035 — Guided Study Path and Study Studio compact workflow

**Purpose:** Verify the six-stage guided path, Study Studio interaction, bounded local progress and compact-screen accessibility.

**Test build:** Install `app-debug.apk` from the combined integration `forma-debug-apk` artifact ID `18452708797` (run #2084; see the artifact details at the top of this plan). Debug build only; not production-signed.

**Devices:** Galaxy A07 and Galaxy A33. Record OS/One UI version and font scale.

**Steps:**
1. Open Study Studio and enter Guided Study Path. Confirm all six stages are visible, ordered and readable without horizontal clipping.
2. Select each stage in turn. Confirm the active stage and progress indicator update, and Back returns to the expected Study Studio destination.
3. Use Prepare and Understand with a local study set. Confirm the source set remains unchanged.
4. Use Practice and Recall. Confirm prompts and answer controls remain responsive and invalid/empty answers do not advance progress.
5. Use Review on due cards. Grade known/unknown answers and confirm scheduling changes are bounded and persisted only through the existing encrypted Study Studio store.
6. Use Retain when due cards exist and verify the empty state when none are due.
7. Start, pause, resume and finish the focus timer. Background/resume and rotate; confirm no duplicate timer or stale countdown.
8. Open Study Set A, type an unsaved flashcard question and answer, then return to the set list and open Study Set B. Confirm both draft fields are empty and no text from A appears in B. Return to A and confirm the abandoned draft is not restored. Repeat by selecting All study sets before opening B.
9. Set font scale to 1.3x and 1.5x. Verify full-width stage rows remain readable and controls do not overlap.
10. Enable TalkBack and traverse the six stages and study controls. Verify accessible names, logical focus and touch targets.
11. Disable network and repeat the workflow; no account/network dependency or document upload should occur.

**Expected:** Local-only operation, deterministic stage order, no source mutation, bounded state, readable compact layout, recoverable navigation and no crash or data loss.

**Record:** Device/OS, font scale, network state, exact step, expected/actual result and defect IDs. Mark A07 and A33 separately.
## ATP-039 — FORMA AI Unified Home context, theme and lifecycle (Galaxy A07 / A33)
**Purpose:** Verify the AI pilot shell's honest disabled state, bounded local context selection, visual adaptation and transient-data lifecycle. This test does not validate inference quality because generation is not implemented.
**Preconditions**
- Install `app-debug.apk` from the combined integration `forma-debug-apk` artifact ID `18452708797` (run #2084; see the artifact details at the top of this plan).
- Prepare one saved Study Studio set containing synthetic, non-sensitive notes.
- Prepare one small UTF-8 plain-text file with synthetic content in device storage.
- Record device model/variant, Android version/build, selected theme and font/display scale.
**Steps**
1. Open FORMA Home and select **FORMA AI**. Verify Study appears before Work on one Unified Home screen.
2. Verify the Study and Work task actions are visibly disabled or marked not configured. Confirm no sample/generated answer is presented as real output.
3. Open Study context selection. Select the prepared study set and verify only its notes are previewed. Clear the selection and verify the preview is removed.
4. Open Work context selection and choose the prepared local plain-text file through Android's document picker.
5. Verify the bounded preview matches the synthetic file. Attempt an unsupported MIME type or connected/cloud document provider if one is available; verify it is rejected with safe feedback.
6. Return to the AI Home and press Back/Close. Reopen it and verify prior transient Work content is not restored.
7. Repeat in Light and Dark appearance modes.
8. Increase Android font/display scale. Verify labels, previews, disclosures and buttons remain readable, reachable and non-overlapping.
9. Enable TalkBack and navigate the AI Home, context selectors, disclosure and Close action. Verify meaningful labels, logical focus order and accessible disabled-state descriptions.
10. Rotate the device or trigger the supported configuration change, then background and resume FORMA. Verify no crash and no unexpected persistence of selected context.
11. If safe and available, repeat Work selection with malformed UTF-8, blank text and content above the documented byte/character limits. Verify safe rejection.
12. Verify the AI Home and context selection do not require network access. Do not use private documents or personal text.
**Expected**
- AI Home is a single screen with Study before Work and predictable Back/Close behavior.
- Study context comes only from an explicitly selected saved Study Studio set.
- Work context comes only from an explicitly selected supported local `text/plain` provider; content is read with strict UTF-8 and documented size limits.
- Unsupported providers, MIME types, malformed/blank/oversized content and storage failures fail closed.
- Selected content is transient in-memory context only; it is not persisted in saved state, preferences, drafts, files or logs.
- Generation remains honestly unconfigured. No mock output, cloud fallback, network request or model download occurs.
- Light/dark theme, font scaling, TalkBack and lifecycle transitions do not hide content or controls.
**Record**
- Device/Android build, app commit, theme and font/display scale.
- Supported and rejected provider behavior.
- Study/Work selection and transient-state observations.
- Accessibility, clipping, overlap, crash or lifecycle defects.
- Redacted screenshots only; never include note or document content.
**Pass condition:** all applicable expected behavior is observed. Provider-specific scenarios unavailable on a device are Blocked/Not Run, not Pass. Emulator results do not replace physical-device acceptance.

### ATP-037 — Isolated local llama.cpp runtime on Galaxy A07

**Traceability:** PR #93 isolated local-runtime evaluation; approved evaluation scope only. This is not production FORMA AI acceptance.

**Current test build:** Use `prototype-android-debug.apk` from the combined integration `forma-debug-apk` artifact ID `18452708797`, produced by Android CI [run #2084](https://github.com/sudo-love-me/FORMA/actions/runs/53265750375) on application-code head `9e2e6f8fcc753f76810d462a64944a98bf91b9c9`. The ZIP also contains `app-debug.apk` for the FORMA app; do not install that APK for the isolated prototype runtime test. Artifact ZIP SHA-256: `f94ce3f40f9e72cc48f90e673cb01c172289e23bf52e879a6830d3be1cf48605`; app-debug.apk SHA-256: `3dbd06b891b4d2ce24e694408c7a6add581bf79d9d8346fb22764afc4de401dc`; prototype-android-debug.apk SHA-256: `472d2acde7e143ea4f70c65f036d314e996b42fbe83e1d0522b45bbb74f7541d`; expires 16 January 2027. Debug build only; not production-signed.

**Pinned model fixture:** Qwen3 0.6B Q4_K_M, single-file GGUF, pinned Hugging Face revision `8e42d41f70cb6c571f58c3f31bd9287b372d97cc`. Download URL: https://huggingface.co/Qwen/Qwen3-0.6B-GGUF/resolve/8e42d41f70cb6c571f58c3f31bd9287b372d97cc/Qwen3-0.6B-Q4_K_M.gguf. Expected SHA-256: `b0638f08417a2d3c8652760462eb5407c6e30173cf9608ad0820757a281eea0e`. This is a test/evaluation fixture, not a production model recommendation.

**Preconditions:** Use a Galaxy A07 with adequate free storage for the ~397 MB model and app-private staging. Close other heavy applications. Record the device's Android version/build, available storage and available memory. Do not use private documents or sensitive prompts.

1. Download the `forma-debug-apk` artifact from the exact successful CI run recorded in the PR, extract the APK and install it. If Android reports an update/signature conflict, do not bypass it; report the exact message. This is a debug test build and may require uninstalling a differently signed prototype build, which removes that prototype's app data.
2. Download the pinned GGUF from the URL above. Keep it as a local file and do not load it yet.
3. Open the prototype app and explicitly import the downloaded GGUF through the system file picker. Confirm metadata review shows the expected Qwen3 0.6B model identity. Compare the SHA-256 displayed by FORMA with the expected digest above; do not load the model if they differ.
4. Tap **Load model into memory**. Wait until the loading progress indicator appears. The cancellation control must change to **Cancel model loading** and become enabled. Tap it once. Confirm the app reports that loading was cancelled safely, the model is not shown as loaded, and **Load model into memory** becomes available again. Record cancellation latency. If **Cancel model loading** remains greyed out, do not keep tapping or proceed with this cancellation case; record Fail and report the screen state.
5. Retry **Load model into memory** once. Confirm the runtime can load the same model after cancellation. Record the successful cold-load duration and any memory-preflight rejection. Do not force bypass memory checks.
6. After the model is loaded and the prompt field is enabled, type the exact text `Reply with READY.` into the prompt field and tap **Generate offline response**. This is an ordinary test prompt, not a command. Confirm a visible user-facing answer appears and no internal `<think>` reasoning text is displayed. Record time to first visible output and total generation duration.
7. Ask: `What is today's date and local time?` Confirm the app answers directly from Android's device-local clock and reports that model inference was not needed. Record the device date/time and the displayed answer. If they differ, mark Fail; do not correct the device clock during the test.
8. Generate a second short synthetic prompt. Confirm the model remains responsive and no previous answer is accidentally presented as the new answer.
9. Start a longer synthetic generation and press Cancel. Confirm cancellation returns control promptly, no stale output appears, the prompt field becomes unavailable while the model is unloaded, and the Load model button becomes available.
10. Press Load model into memory again. If preflight rejects the load, record the displayed available/required memory values, close other heavy apps or wait for Android to reclaim memory, and retry once. Do not bypass memory checks or repeatedly retry if the device becomes unstable.
11. After a successful reload, generate `Reply with READY.` again. Confirm recovery after cancellation.
12. Press **Unload model from memory**. Confirm the prompt and output are cleared, generation is disabled, and the model can be loaded again without re-importing.
13. Press **Switch model**, select a second valid single-file GGUF fixture if one is available and approved for this evaluation, and confirm the old model is unloaded before the newly selected model can be loaded. If no second fixture is available, record this step as Blocked — no approved second fixture; do not download an unreviewed model.
14. If the app rejects the model, generation produces no visible answer, only internal reasoning appears, the device becomes unstable, or the app crashes/restarts, stop testing and report the exact screen/message. Do not repeatedly retry a failure that causes memory pressure or overheating.

**Record:** Device model/variant, Android build/API level, app commit, model SHA-256, available storage/memory before load, cold load time, time to first visible output, total generation time, cancellation latency, available/required memory after cancellation, reload result, unload result, switch-model result, device-clock accuracy, thermal behaviour, and exact outcome. Screenshots must not contain private content. Never include raw logs containing prompts or paths.

**Expected:** The pinned test model loads only after live memory preflight; cancellation during model loading returns the runtime to a reloadable state without retaining a partial native session; recognized current date/time requests are answered deterministically from the device-local clock; synthetic prompts produce visible user-facing output without internal reasoning; generation cancellation, reload, unload and supported model switching are safe. A successful emulator run does not substitute for this physical-device test.

**Status:** Not Run — founder physical-device acceptance required.

## ATP-040 — Library import destination copy and source preservation (Galaxy A07 / A33)

**Purpose:** Verify the two-step SAF import flow: select a source document, then choose a destination for a verified copy. The original source must remain unchanged.

**Test build:** Install the app-debug.apk from the latest successful combined PR #100 artifact recorded in the verification log. The exact artifact must include this import-flow commit; debug build only, not production-signed.

**Preconditions:** Use a local synthetic PDF and a second small synthetic text/PDF file. Record device model, Android/One UI build, source provider and destination provider. Do not use private or financial documents.

**Steps**
1. Open FORMA → Files → Import your first file (or Select files). Confirm Android's system document picker opens only after the user taps the import action.
2. Select one synthetic PDF. Confirm FORMA then opens Android's Create Document picker so the user can choose the destination and filename.
3. Choose a local test folder and confirm the save. Verify the copy appears in that folder and the original source remains in its original location with unchanged size/content.
4. Verify the copied file appears in FORMA's recent library list, opens successfully, and remains available after force-stop/reopen.
5. Select two synthetic files in one source-picker session. Confirm FORMA presents one destination picker per file, handles duplicate names safely, and reports the final copied/failed counts accurately.
6. Repeat and cancel the first destination picker. Confirm no copy is reported as successful, no source is changed, and the remaining queue is cancelled visibly.
7. Repeat and cancel a later destination picker after one successful copy. Confirm the completed copy remains in the library and only the current/remaining items are reported as cancelled.
8. Attempt a source larger than the 250 MB bound (or a provider-reported oversized source). Confirm it is rejected, no success is reported, and the source remains unchanged. If a partial destination was created, FORMA must not automatically delete it because a generic SAF provider cannot prove that the URI is a newly created, disposable file; inspect and remove only the synthetic test artifact manually if needed.
9. Use a read-only or failing destination provider if available. Confirm a safe error is shown, no success is reported, and the source remains unchanged.
10. Reopen the destination picker and recreate the Activity (for example, rotate the device) before returning a destination. Confirm FORMA does not delete or overwrite the selected destination when the in-memory import queue is unavailable, and reports that the import must be retried.
11. Verify the import flow works offline with a local provider and does not request broad/all-files storage access.
12. Enable TalkBack and repeat the source selection, destination selection and cancellation path. Confirm focus and system picker transitions remain understandable.
13. Rotate/background/resume during a destination picker where supported. If the operation is interrupted, verify no source mutation occurs and the user can retry; record any empty/partial destination that the provider does not allow FORMA to clean up.

**Expected**
- The first SAF picker requests read plus persistable permission; no broad storage permission is requested.
- A destination picker follows source selection. The user chooses the copy location and confirms each destination.
- FORMA accepts at most 10 files per batch, 500 MB total per batch and 250 MB per file, with a five-minute per-file timeout; it verifies byte count and SHA-256 by reading each destination back.
- Only verified copies with persisted read access enter the encrypted recent-file index.
- The original source is never moved, overwritten, deleted or uploaded.
- Copy failures, cancellation, unavailable providers and storage errors are visible. Partial destination files are retained rather than automatically deleted because a generic SAF provider cannot prove that a URI is a newly created disposable file.
- No URI, filename, document content or provider error message is written to logs.

**Record:** Device/OS, source and destination provider, synthetic file size, copied/failed counts, destination read-back result, source-preservation result, cancellation/timeout behavior, accessibility outcome and defect IDs. Mark Galaxy A07 and Galaxy A33 separately. Do not submit screenshots containing filenames, paths or document content.

**Pass condition:** all applicable steps pass on each device. Provider limitations are Blocked/Not Run, not Pass; emulator tests do not replace physical-device acceptance.


## ATP-041 — In-app update check and APK installation (Galaxy A07 / A33)

**Preconditions**
- Use an exact-head CI artifact for the current PR head.
- For end-to-end installer tests, both the installed candidate and test update APK must be signed with the same controlled signing identity and the update APK must have a higher version code. Do not attempt to upgrade a debug-signed build with a production-signed APK.
- Use a controlled test release with an APK digest and accurate synthetic release notes. Do not publish a public production release for testing.

**Steps**
1. Open FORMA → Settings. Confirm **Check for Updates** appears immediately above **About FORMA**.
2. Open Check for Updates. Confirm the installed version name and version code are displayed.
3. Confirm the automatic update checks switch is ON by default. Turn it OFF, leave the screen, return and confirm it remains OFF.
4. With automatic checks OFF, tap **Check for Updates**. Confirm the animated checking state and result appear inside FORMA and no browser opens.
5. Turn automatic checks ON. Confirm a check occurs when the screen is opened after the 24-hour interval; a recent successful check should not cause repeated requests on every recomposition.
6. With no stable release available, confirm FORMA reports that no stable release is published and remains usable offline.
7. With a controlled newer stable release available, confirm installed and latest versions are distinct and the publisher's What's New / What's Current / What's Fixed sections display without invented text.
8. Tap **Update Now**. Confirm download progress is visible and FORMA remains in the app.
9. During an active APK transfer, tap **Cancel download**. Confirm cancellation returns control, no installer opens, the partial APK is not offered as installable, and retry is available. Repeat during the Verify phase using **Cancel verification**; confirm no APK is marked Ready and no installer opens. Record cancellation latency.
10. Interrupt the network during download. Confirm the update fails safely, no installer opens, partial data is not offered as an installable APK, and retry is available.
11. Test a wrong digest, wrong package, non-increasing version code and signing-certificate mismatch. Confirm each is rejected before installer handoff.
12. With a valid APK and installation permission disabled, tap Install update. Confirm Android's per-source install permission screen opens, not a browser. Return to FORMA and retry.
13. With permission enabled, tap Install update. Confirm Android's system package installer opens and the user must explicitly confirm.
14. Complete the controlled update. Confirm FORMA reopens at the higher version and existing local documents, recent-file metadata and settings remain intact.
15. Repeat with TalkBack and increased font scale. Confirm controls/statuses are announced and remain usable.

**Expected**
- No browser is opened at any stage.
- Android owns final installation confirmation; FORMA never silently installs.
- Network, checksum, package, version, signer, storage and permission failures do not block access to existing local work.
- Only a newer stable release is eligible. Prereleases and drafts are excluded.
- A debug-signed app is never permitted to install an APK signed by a different production key.

**Current status:** Not Run. End-to-end installation is blocked pending a controlled same-signer test APK and production signing-key custody. Record Galaxy A07 and Galaxy A33 separately, including OS/build, candidate SHA, release tag, installer result and document-preservation result.

## ATP-042 — In-place update data-preservation acceptance (Galaxy A07 / A33)

**Preconditions**
- Install a prior candidate using a controlled signing identity.
- Create synthetic test documents in user-selected SAF locations and in the FORMA Library; record their SHA-256 digests.
- Create a Text draft, Slides draft, CSV/workbook recovery draft and Signature Studio draft where supported.
- Create a collection, star a document, set the default output directory, and change theme/font/update preferences.
- Prepare a higher-version APK with the same application ID and exact same signing identity. Never uninstall the prior candidate.

**Steps**
1. Record installed version name/code, APK digest and signing-certificate fingerprint.
2. Confirm the test documents open and the draft content is present before update.
3. Apply the higher-version APK over the installed app through the controlled in-app updater and Android installer.
4. Reopen FORMA and verify version name/code advanced.
5. Re-open each test document and compare its bytes/digest with the pre-update record.
6. Verify recent-file entries, collections, starred state, default output folder and persisted SAF access.
7. Reopen each recovery draft and compare its content with the pre-update synthetic value.
8. Verify theme, font scale and automatic-update preference are unchanged.
9. Repeat from a version that skips at least one intervening release, using the supported migration path.
10. Repeat failure cases: cancel download, interrupt network, reject digest, reject signer mismatch and cancel Android installation. Verify all pre-existing files and drafts remain unchanged.
11. Verify update cache cleanup does not touch any user-selected SAF location or app-private durable data.
12. Repeat with system animations disabled and confirm the updater uses static/reduced-motion progress states.

**Expected**
- The update is an in-place package replacement; no uninstall, clear-data, reset or user-file cleanup occurs.
- Every pre-existing synthetic document remains byte-for-byte identical.
- Recoverable drafts, settings, collection metadata and SAF references remain usable.
- Rejected/cancelled/failed updates do not alter pre-existing user content.
- A migration failure preserves the only recoverable source and reports the failure rather than presenting an empty replacement.

**Current status:** Not Run. Record Galaxy A07 and A33 separately. This test requires a controlled same-signer prior and target APK; debug-to-production signer transitions are invalid.

## Update and data-preservation acceptance supplement

Use [UPDATE_AND_DATA_PRESERVATION_ASSURANCE_CASE.md](UPDATE_AND_DATA_PRESERVATION_ASSURANCE_CASE.md) as the canonical acceptance contract. For ATP-041 and ATP-042, additionally verify:

- Candidate and installed APK share the same controlled signing identity; a CI debug signer is not acceptable evidence for production signer continuity.
- Candidate package is org.forma.app and versionCode is strictly greater than the installed version.
- The APK digest, package, version and signing certificate are verified before FileProvider/installer handoff.
- Download progress reflects actual bytes; Verify has no fabricated percentage; Android owns install progress.
- Hash representative SAF files before/after and verify open/edit/save, collections, starred/recent state, settings and recoverable drafts.
- Exercise cancellation, interrupted network, permission denial, installer cancellation, skipped-version update and reduced-motion behavior.
- Never uninstall or clear app data as part of these tests. Stop on signer mismatch.

**Current status:** ATP-041 and ATP-042 remain Not Run on Galaxy A07 and Galaxy A33. Production same-signer testing is blocked until protected production signing credentials and a controlled prior/target APK pair exist.


**Update test-plan modification log — 2027-01-03 00:16 +08:00:** Added explicit download and verification cancellation acceptance for ATP-041.
