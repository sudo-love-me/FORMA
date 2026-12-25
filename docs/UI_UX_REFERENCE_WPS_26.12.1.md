# UI/UX reference study: WPS Office Android 26.12.1

**Status:** Initial desk-research baseline; direct screen-by-screen verification is still required.  
**Reference app:** WPS Office for Android, version **26.12.1** (package `cn.wps.moffice_eng`).  
**FORMA target:** Android-first, offline-first, privacy-focused, dark-by-default creative workspace.

## 1. Purpose and boundaries

Use WPS Office 26.12.1 as a usability and interaction reference. Reproduce useful *interaction principles* and workflow quality in FORMA, not WPS source code, branding, icons, illustrations, proprietary assets, or exact screen artwork.

This is a desk-research baseline, not a claim that every current WPS screen has been inspected. Public version listings identify 26.12.1 as a December 2026 release and describe its changes as bug fixes and stability improvements. Public store descriptions identify document, spreadsheet, presentation, PDF, scanning, file management, and cloud-related workflows. These sources do not establish the exact layout of every screen in this version. A direct capture set from the installed 26.12.1 app is needed before pixel-level or control-by-control conclusions are accepted.

## 2. Evidence and confidence

| Finding | Evidence | Confidence |
| --- | --- | --- |
| Reference version is 26.12.1 | Public Android version listings; package `cn.wps.moffice_eng` | High for version metadata |
| The suite brings document, spreadsheet, presentation, and PDF workflows together | WPS Google Play listing | High for product scope |
| Scanning, PDF conversion/annotation, file sharing, and cloud options are part of the marketed feature set | WPS Google Play listing | High for advertised capabilities; not a guarantee of offline availability |
| A home/file-management surface and a create-new flow are longstanding WPS Android patterns | Historical Android walkthrough imagery | Medium/low for current 26.12.1 layout |
| Exact current colors, spacing, bottom navigation, editor ribbon, dialogs, and gestures | No reliable version-specific screen capture set yet | Unverified |

### Reference sources

- WPS Office Android listing: https://play.google.com/store/apps/details?id=cn.wps.moffice_eng
- WPS version 26.12.1 metadata and changelog: https://aapks.com/apk/wps-office-pdf-word-sheet/version/78007060/
- Additional version history: https://apkpure.net/wps-office-pdf-word-excel-ppt/cn.wps.moffice_eng/versions

## 3. Reverse-engineering capture checklist

Capture these screens directly from WPS **26.12.1** on an Android phone. Record portrait/landscape, device width, system font/display scaling, and whether the screen is online or offline.

1. First launch and onboarding: account prompts, permissions, skip paths, and what appears before sign-in.
2. Home: top bar, search, primary destinations, promotional content, recent files, empty state, and create action.
3. File browser: storage locations, folders, sorting, filtering, list/grid, selection mode, overflow actions, and provider hand-off.
4. Create flow: document, spreadsheet, presentation, PDF, scan, and blank/template entry points.
5. Recent/open document flow: tabs, back behaviour, unsaved-change prompts, and reopen behaviour.
6. Writer: reading mode, editing mode, formatting toolbar/ribbon, contextual selection, keyboard, find, save, and export.
7. Spreadsheet: formula entry, sheet navigation, cell selection, contextual tools, and keyboard.
8. Presentation: slide list, canvas, object controls, presentation preview, and export.
9. PDF: page navigation, zoom, search, annotations, page tools, and password-protected document flow.
10. Share/export: local export, Android Sharesheet, cloud prompts, and account requirements.
11. Settings: theme, language, privacy, storage, offline behaviour, and account controls.
12. Edge cases: no network, denied permissions, low storage, large file, corrupted file, encrypted/password-protected file, and process recreation.
13. Back navigation: Android system Back, app toolbar Back, nested dialogs, editor-to-file-list return, and exit confirmation.
14. Accessibility: TalkBack labels/order, touch target sizes, contrast, dynamic text scaling, and keyboard-only navigation where relevant.

For each capture, note: **what is visible, primary action, secondary actions, navigation result, state retained, network/account requirement, permission requested, and failure/empty behaviour**.

## 4. Patterns FORMA should evaluate and adapt

These are target design principles, not claims about unverified WPS implementation details.

### A. Workspace home
- Put the user's work ahead of product marketing.
- Make search, open/browse, create, and recent files easy to find.
- Keep module entry points visually distinct but part of one coherent workspace.
- Provide useful empty states with a clear next action.
- Preserve recent-file list/grid and collapse preferences already implemented in FORMA.

### B. File management
- Offer predictable locations and a clear route back to the workspace.
- Use consistent list rows/cards, file-type identification, sorting, selection, and overflow actions.
- Keep user-owned document locations authoritative; use Android Storage Access Framework (SAF) and persist only permissions the user grants.
- Never imply FORMA has broad storage access when it only has access to selected SAF URIs.

### C. Create flow
- One consistent create entry point for all modules.
- Separate blank creation, templates, and import/open.
- Clearly identify unfinished modules and unsupported formats; do not make a prototype look like a complete editor.

### D. Editor shell
- Consistent title/header, save state, undo/redo placement when supported, overflow menu, and contextual tool areas.
- Reveal advanced controls progressively; avoid overcrowding narrow phone screens.
- Keep formatting controls reachable above the keyboard and ensure the document remains visible while editing.
- Distinguish viewing from editing and make the current mode obvious.

### E. Navigation and state
- Use a clear top-level navigation model and predictable nested navigation.
- Android system Back should close the topmost transient surface first, then return to the previous screen, and only exit from the workspace root.
- Confirm destructive discard actions; do not discard unsaved work accidentally.
- Preserve drafts and document state through backgrounding and process recreation where feasible.

### F. Visual language
- Keep FORMA's own identity. Use a restrained, professional workspace aesthetic with clear typography, consistent spacing, strong hierarchy, and restrained accent color.
- Dark theme remains the default; ensure surfaces, dividers, text, selection, and disabled states have accessible contrast.
- Use platform-native Android/Material accessibility and interaction conventions where they improve predictability.
- Avoid copying WPS red brand treatment or proprietary iconography.

## 5. FORMA adaptation matrix

| Area | Current FORMA baseline | Intended adaptation |
| --- | --- | --- |
| Workspace shell | Home / Files / Settings in Compose | Refine hierarchy, top-level navigation, and create entry point after screen audit |
| Home | Open file, new note, new presentation, recent files, module cards | More focused workspace dashboard with search, recent work, and clear create actions |
| Files | SAF open flow and recent-document list/grid | Stronger file-browser structure, sorting/filtering/selection where supported |
| Docs | Plain-text editor prototype | Shared editor shell first; richer format support only after engine decision |
| Sheets | Limited CSV editor prototype | Shared editor shell; honest CSV-only status until engine work is complete |
| Slides | Basic slide-outline editor with Markdown export | Template/gallery and preview flow; never imply PPTX export exists |
| PDF | Native Android page-rendering prototype | Reader toolbar/navigation improvements before advanced editing |
| Settings | Theme selection, dark default | Organise appearance, storage/privacy, and app preferences as capabilities mature |
| Offline/privacy | Local-first foundation | No account gate for core workflows; cloud/network features opt-in and clearly disclosed |

## 6. Implementation sequence

Work in small, independently verifiable vertical slices:

1. **Reference capture and audit:** complete the checklist using WPS 26.12.1 screenshots from a real installation.
2. **FORMA shell redesign:** improve app bar, navigation, home hierarchy, create action, spacing, and responsive behaviour without changing file-engine scope.
3. **File experience:** refine recent files and SAF browsing while preserving URI permission and user-control guarantees.
4. **Shared editor shell:** establish common title/save/overflow/back/keyboard patterns; migrate one editor at a time.
5. **Module workflows:** apply the shell to Docs, Sheets, Slides, and PDF one at a time.
6. **Polish and accessibility:** verify A33 and A07, text scaling, touch targets, Back behaviour, dark theme, and offline operation.

Do not combine all editor rewrites into the shell redesign. Each slice requires CI build/tests/lint and physical-device verification on both Samsung A33 and A07 where applicable.

## 7. Acceptance criteria

- The design audit distinguishes verified observations from assumptions.
- No WPS proprietary assets, source, branding, or exact artwork are copied.
- FORMA retains dark-by-default, offline-first, privacy-by-design behaviour.
- Core file operations remain user-directed through SAF; no unnecessary broad storage permission is introduced.
- Every visible control has a working action or is clearly marked unavailable/not yet implemented.
- Back navigation returns through the screen stack instead of unexpectedly exiting.
- No clipped text at normal and enlarged font sizes on A33 and A07.
- Existing drafts, save/recovery behaviour, and recent-file preferences are not regressed.
- CI passes before merge; physical device results are recorded separately from emulator results.

## 8. What is needed to complete the exact-version reverse engineering

A screenshot set from the user's installed WPS **26.12.1** is the authoritative way to confirm the exact interface. Please capture the screens in section 3, beginning with Home, Files, Create, Writer, PDF, and Settings. Screenshots can be sent in batches. Redact personal filenames, account details, email addresses, and document contents.

Until those captures are reviewed, the implementation should follow the principles and staged plan above rather than imitate guessed screen geometry.
