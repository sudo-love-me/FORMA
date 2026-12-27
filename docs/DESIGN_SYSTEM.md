# FORMA Design System v1.0

**Document ID:** FORMA-DS-001  
**Version:** 1.0  
**Status:** Proposed baseline — sole-founder review required  
**Date:** 25 December 2026  
**Applies to:** Android UI first; future Windows and Linux interfaces require platform-specific adaptation  
**Related baseline:** FORMA Master Design & Engineering Standard v1.0  
**Implementation status:** Specification only. No application theme or component code is changed by this document.

> **Decision authority:** This proposal does not approve a final brand palette or settle product-design disagreements. The sole founder is the product decision-maker and maintainer. External contributors may provide recommendations, but they do not hold project decision authority. The repository owner retains exclusive authority to approve and merge repository changes into `main`.

---

## 1. Purpose

This document establishes a shared visual and interaction language for FORMA. It is intended to prevent each screen or module from inventing its own colors, spacing, typography, icons, controls, and feedback patterns.

The system should make FORMA feel like one coherent productivity workspace while allowing Docs, Sheets, Slides, PDF, Image Studio, and Vector Studio to have task-specific tools.

The design direction combines:
- **Apple Human Interface Guidelines-inspired principles:** clarity, deference to content, familiar platform behavior, accessibility, and consistency. This is inspiration, not a claim of Apple affiliation or compliance.
- **WPS Office-inspired workflow density:** practical document actions and efficient access to files and tools, without copying its interface or sacrificing clarity.
- **FORMA identity:** restrained geometry, monochrome foundations, and a considered rust accent as a candidate brand direction.
- **Engineering assurance:** documented decisions, testable requirements, controlled changes, and evidence before acceptance.

## 2. Design principles

1. **Content before chrome.** Documents and user work receive the strongest visual priority.
2. **One workspace, coherent modules.** Shared navigation, file handling, typography, spacing, and interaction behavior should remain recognizable across modules.
3. **Honest affordances.** A control must do what its label and icon promise. Planned features must be identified as planned or omitted from active workflows.
4. **Progressive disclosure.** Show common actions first; reveal specialist controls when the task requires them.
5. **User agency.** Make save state, selection, errors, permissions, and destructive actions understandable. Provide undo or recovery where practical.
6. **Local-first trust.** Do not use visual patterns that imply cloud storage, synchronization, or AI processing unless those capabilities exist and are clearly disclosed.
7. **Accessible by default.** Do not rely on color, tiny icons, gestures alone, or fixed text sizes to communicate meaning.
8. **Adaptive, not merely scaled.** Reorganize layouts when available width or input method changes.
9. **Purposeful restraint.** Avoid decorative gradients, unnecessary cards, promotional panels, and duplicate actions that compete with the user's work.
10. **Evidence over assumption.** A token or component is not accepted until its appearance and behavior have been checked in supported themes, text scales, and devices.

## 3. Brand and color system

### 3.1 Decision status

The following values are **candidates for sole-founder review**, not approved brand decisions.

Repository evidence at the time of drafting:
- The current Android theme in `MainActivity.kt` uses light primary `#315C75`, secondary `#557D78`, background `#F5F7F8`, and dark background `#10171D`.
- The supplied FORMA logo work uses rust `#B5380C`.
- Earlier UI work has also used `#B86A4D`.

These values are inconsistent. The founder should choose one brand accent and then derive accessible light- and dark-theme roles from it. Do not mix the three accent colors ad hoc.

### 3.2 Proposed direction

Proposed visual direction for discussion:
- Warm, restrained rust as the distinctive brand accent.
- Charcoal/near-black for primary text and dark surfaces.
- Warm off-white for light-theme canvas and surfaces.
- Neutral grey scale for dividers, secondary text, disabled states, and quiet surfaces.
- Semantic colors reserved for success, warning, error, and information—not used as decorative accents.

Candidate brand seed: `#B5380C` (from the supplied logo work). It may be suitable for light-theme emphasis, but must be tested in actual component contexts and paired with a separately evaluated dark-theme accent. Do not assume one hex value works as foreground, background, border, and icon tint in every theme.

### 3.3 Semantic color roles

Every component must use semantic roles rather than hard-coded hex values.

| Role | Purpose |
|---|---|
| `primary` / `onPrimary` | Main brand action and its readable foreground |
| `primaryContainer` / `onPrimaryContainer` | Low-emphasis brand surface and content |
| `secondary` / `onSecondary` | Supporting actions, used sparingly |
| `background` / `onBackground` | App-level canvas and default content |
| `surface` / `onSurface` | Cards, sheets, dialogs, and content surfaces |
| `surfaceVariant` / `onSurfaceVariant` | Quiet grouping and secondary content |
| `outline` / `outlineVariant` | Boundaries, separators, and field outlines |
| `error` / `onError` | Errors and destructive-state feedback |
| `success` | Successful completion; always paired with text or an icon |
| `warning` | Caution and recoverable risk; always paired with text or an icon |
| `info` | Neutral informational feedback |
| `disabled` roles | Disabled content and controls with distinguishable states |

Use the Material 3 `ColorScheme` semantic roles where possible. Add named FORMA-specific roles only when Material 3 does not express a real product need.

### 3.4 Theme requirements

- Support System, Light, and Dark appearance modes, preserving the existing user setting.
- Light and dark palettes must be designed as pairs, not generated by mechanically inverting colors.
- Maintain clear separation between background, surface, elevated surface, text, and borders.
- Brand accent is for primary actions, selected navigation, and limited identity moments—not every icon or card.
- Status must never be communicated by color alone.
- Document text and document canvas colors must not be unexpectedly recolored by application theme.
- Respect Android system bars and contrast in edge-to-edge layouts.
- Verify disabled controls remain legible and are distinguishable from enabled controls.

### 3.5 Contrast acceptance

Before palette approval:
- Normal text: target at least 4.5:1 contrast against its actual background.
- Large text: target at least 3:1.
- Essential non-text UI boundaries and meaningful graphical indicators: target at least 3:1 against adjacent colors.
- Test all semantic pairs, including disabled, selected, error, and dark-theme states.
- Measure actual rendered combinations; do not infer contrast from the brand hex value alone.

These are minimum acceptance targets, not a substitute for usability testing.

## 4. Typography

Use Android system typography through Material 3 as the initial baseline. Do not add a custom font dependency until there is a clear brand or functional requirement and licence review.

| Token | Proposed size | Typical use |
|---|---:|---|
| `displayLarge` | 32 sp | Rare, high-level workspace title |
| `headlineLarge` | 28 sp | Screen or document title |
| `headlineMedium` | 24 sp | Major section title |
| `titleLarge` | 20 sp | App bar or primary card title |
| `titleMedium` | 16 sp | List/card title |
| `titleSmall` | 14 sp | Compact title or emphasized metadata |
| `bodyLarge` | 16 sp | Main reading and form content |
| `bodyMedium` | 14 sp | Standard supporting content |
| `bodySmall` | 12 sp | Secondary metadata; never essential instructions |
| `labelLarge` | 14 sp | Primary control label |
| `labelMedium` | 12 sp | Secondary control label |
| `labelSmall` | 11 sp | Sparse metadata only |

Rules:
- Use a small, consistent type scale; do not create one-off sizes without a documented reason.
- Prefer sentence case for navigation, buttons, and headings.
- Use weight and spacing to establish hierarchy before adding color.
- Keep line lengths comfortable for reading; avoid full-width long-form text on large displays.
- Support Android font scaling. Do not clamp, truncate, or hard-code line heights in ways that hide user content.
- File names may wrap or ellipsize only where the full name remains available through an accessible label or detail view.
- Spreadsheet cells and specialist editing surfaces may use task-specific typography, but must document the exception.

## 5. Spacing, sizing, and shape

### 5.1 Spacing scale

Use a 4 dp base unit. The following are the standard spacing tokens:

| Token | Value |
|---|---:|
| `space0` | 0 dp |
| `space1` | 4 dp |
| `space2` | 8 dp |
| `space3` | 12 dp |
| `space4` | 16 dp |
| `space5` | 20 dp |
| `space6` | 24 dp |
| `space8` | 32 dp |
| `space10` | 40 dp |
| `space12` | 48 dp |
| `space16` | 64 dp |

Use consistent screen margins and component gaps. Avoid arbitrary values when an existing token is appropriate. Dense editor toolbars may use compact spacing, but must preserve touch and focus requirements.

### 5.2 Touch and control sizing

- Minimum interactive target: 48 × 48 dp wherever practical.
- Icon artwork is usually 24 dp inside its larger interactive target.
- Do not shrink touch targets to fit a crowded toolbar; reorganize the toolbar or use overflow.
- Provide visible pressed, focused, selected, disabled, and loading states.
- Controls must remain operable with TalkBack, keyboard, switch access, and pointer input where supported.

### 5.3 Shape scale

Proposed shape roles:
- Small: 4 dp — compact tags and tightly grouped elements.
- Medium: 8 dp — fields, buttons, and standard controls.
- Large: 12 dp — cards and grouped surfaces.
- Extra-large: 16 dp — prominent sheets or large containers.
- Full: pill/circle only when the control semantics justify it.

Use shape consistently. Do not put every control in a pill or every content region in a rounded card. Document canvases and editing surfaces should remain visually calm and rectangular where appropriate.

## 6. Elevation, borders, and surface hierarchy

- Prefer surface tone and subtle outlines over heavy shadows.
- Reserve elevation for elements that genuinely float above content, such as menus, dialogs, and floating controls.
- Cards should group related content, not merely decorate every row.
- Use dividers only when they improve grouping or scanning.
- Avoid nested cards and repeated borders.
- Keep document pages visually distinct from the surrounding app surface without adding unnecessary framing.
- Do not use elevation as the only indication of focus or selection.

## 7. Iconography and brand assets

### 7.1 Icon family

- Use one coherent icon family across the app.
- The current candidate is Google Material Symbols Rounded, supplied as local SVG assets in the separate icon PR. That work remains subject to review and must not be assumed merged or approved.
- Preserve original SVG assets as source artwork. Any Android rendering adapter must use a controlled, allow-listed asset set.
- Do not fetch icons from a remote server at runtime.
- Do not accept or render arbitrary user-provided SVG through a privileged icon renderer.
- Review upstream licence and attribution requirements before distribution.

### 7.2 Icon rules

- Standard icon artwork: 24 dp; compact 20 dp and prominent 32 dp only when justified.
- Use consistent optical weight and alignment.
- Do not mix emoji, Unicode pictograms, arbitrary icon fonts, and unrelated vector families in the same navigation or toolbar.
- Icons that are not universally recognizable must have visible text labels.
- Decorative icons adjacent to identical text should be hidden from accessibility services to avoid duplicate announcements.
- Icon-only controls require a meaningful localized accessibility description and a sufficiently large touch target.
- Never use an icon to imply a feature that is not implemented.

### 7.3 FORMA identity assets

- Maintain a vector source of truth for the approved logo.
- Keep the full wordmark, app mark, launcher icon, and small in-app brand mark as separately composed assets where their shapes and legibility requirements differ.
- Do not crop a wide repository banner into a launcher icon without a dedicated composition and review.
- Avoid redrawing the logo with text glyphs when an approved vector asset is available.
- Final logo color and in-app placement require sole-founder approval.

## 8. Navigation and information architecture

The product-owner direction for the Android workspace is a five-destination primary navigation:

1. **Home** — resume work and expose real, frequently used actions.
2. **Files** — browse and search user-authorized files and recent documents.
3. **Scan** — request camera permission when selected, capture hardcopy pages, review the page count and remove the last capture, and save a multi-page softcopy PDF.
4. **Discover** — explore available modules, workflows, and learning resources; clearly distinguish working features from planned ones.
5. **Settings** — appearance, privacy, and app preferences. The previous **Me** label is replaced by **Settings**.

This is the current product direction for implementation and review. It supersedes the earlier four-destination recommendation in this document.

Rules:
- Keep this exact order and these exact labels on the phone bottom navigation.
- Each destination must have a real, understandable behavior; a placeholder must be identified as planned, not presented as a working tool.
- Scan must use an explicit runtime camera-permission request initiated by the user. Denial must leave the rest of FORMA usable.
- Search must be an editable, stateful query and filter the data/actions it claims to search. Do not present a decorative search surface that only navigates elsewhere.
- The wordmark returns to Home; Settings is accessed through its labelled destination, not through a misleading profile action.
- Shared and Starred may appear as clearly labelled future file views, but must not be presented as populated features until implemented.
- On wider windows, adapt the same destinations to a navigation rail or sidebar without changing their meaning.
- Preserve editor state and unsaved work during ordinary navigation. Before discarding captured scan pages, request confirmation.
- The Scan destination may temporarily use a focused full-screen camera surface and hide the bottom bar while the camera is active, provided the user has a clear Close/back action and safe-discard confirmation.

## 9. Core component specifications

The following are component behavior contracts. They do not require every component to be implemented immediately.

### 9.1 Buttons

| Variant | Use |
|---|---|
| Primary | One dominant action for the current task |
| Secondary | Important supporting action |
| Tertiary/text | Low-emphasis actions |
| Destructive | Irreversible or data-removing actions, with clear wording |

Requirements:
- Labels use verbs and describe the result (for example, “Save copy”).
- Avoid multiple competing primary buttons in one visual group.
- Show loading and disabled states when relevant.
- Destructive actions require clear consequence text and confirmation when the consequence is not easily reversible.
- Preserve user work if a save/export flow is cancelled or fails.

### 9.2 Text fields and search

- Always provide a persistent label or an equivalent accessible name; placeholder text alone is insufficient.
- Distinguish focus, error, disabled, and read-only states.
- Show validation close to the affected field and explain how to recover.
- Search fields must accept input, expose a clear action when appropriate, and update results predictably.
- Do not present a search icon inside a decorative surface if no search interaction exists.

### 9.3 Cards and lists

- Use cards for meaningful grouped actions or summaries, not as a default wrapper for every item.
- File rows should prioritize name, file context, and a clear open action.
- Keep metadata secondary and avoid duplicate labels.
- Provide explicit empty, loading, error, and permission-denied states.
- Distinguish “Recent” from “On this device” only when the underlying data and behavior are actually different.

### 9.4 Navigation items

- Use consistent icon size, label style, selected indicator, and touch target.
- Selected state must be distinguishable without color alone.
- Labels must describe actual destinations.
- Do not use placeholder destinations as primary navigation.

### 9.5 Dialogs, sheets, and menus

- Use dialogs for decisions that need focused attention.
- Use sheets for contextual actions or supplementary controls.
- Menus should be short, logically ordered, and keyboard/screen-reader accessible.
- Keep destructive actions visually and verbally explicit.
- Do not use a dialog for routine informational feedback that can be shown inline or as a transient message.

### 9.6 Feedback and status

Every asynchronous or potentially lengthy task should communicate the relevant state: in progress, completed, failed, cancelled, or awaiting permission.
- Pair color with text or an icon.
- Explain failures in user language and offer a recovery action when available.
- Never report “saved”, “uploaded”, “converted”, or “synced” before the operation has actually succeeded.
- Do not imply cloud activity for local operations.

## 10. Home and workspace hierarchy

Recommended Home order for the current foundation stage:
1. A concise FORMA identity and page title.
2. Continue working / recent documents, when available.
3. A small set of working quick actions (for example, Open file and Create note).
4. Clearly labelled module availability or planned capabilities, if shown at all.

Rules:
- Prioritize the user's current work over promotional panels.
- Avoid repeating the same recent-file data in multiple tabs or sections.
- Do not claim broad file-format support without a tested compatibility matrix.
- Do not label a generic file picker as PDF editing, signing, conversion, or transfer.
- A planned module must not look like an enabled action.
- Avoid a floating “+” if it duplicates an equally prominent Create destination or lacks a clear purpose.
- Keep the first screen useful on compact phones without requiring extensive horizontal scrolling.

## 11. Adaptive layout rules

Android is the first target. Layouts must respond to window size and task requirements rather than assume one phone resolution.

- Phone: prioritize one main content column, reachable primary actions, and bottom navigation where suitable.
- Medium-width/tablet: consider navigation rail, wider file lists, and two-pane browsing/preview where it improves the task.
- Expanded/desktop: consider persistent navigation, central work area, and optional inspector/tool panels.
- Reflow or collapse secondary panels before clipping content.
- Keep editor content and selection state when changing window size or orientation.
- Do not force horizontal scrolling for primary navigation or essential actions.
- Support split screen and resizable windows where platform behavior permits.
- Breakpoints must be chosen from content fit and verified on real devices; do not copy arbitrary breakpoints without testing.

## 12. Accessibility requirements

- All interactive controls must have meaningful accessible names, roles, state, and actions.
- Decorative graphics must not create redundant announcements.
- Provide visible keyboard focus and logical traversal order.
- Support TalkBack and Android accessibility services.
- Respect system font scaling; inspect at large font settings.
- Maintain sufficient contrast in light and dark themes.
- Do not communicate selection, error, progress, or success through color alone.
- Provide alternatives to drag, swipe, long-press, or other gesture-only operations.
- Ensure controls are reachable and operable with one-handed touch where practical.
- Avoid flashing or unnecessary motion; respect system animation preferences.
- Test text truncation, focus order, content descriptions, and touch targets on actual screens.

Accessibility acceptance is not complete based on code inspection alone. Record device, Android version, screen, text scale, assistive technology, results, and defects.

## 13. Motion and interaction

- Motion should explain cause and effect, hierarchy, or spatial continuity.
- Prefer short, subtle transitions; avoid decorative animation that delays work.
- Preserve continuity when opening a document, changing navigation, or revealing contextual controls.
- Do not use motion as the only feedback for success or failure.
- Respect reduced-motion/system animation settings where applicable.
- Never block essential actions behind an animation.

## 14. Localization and content

- Use clear, concise, literal language.
- Prefer verbs for actions and nouns for destinations.
- Avoid jargon, unexplained abbreviations, and ambiguous labels.
- Do not concatenate translated fragments to construct sentences.
- Allow labels and buttons to expand for translated text.
- Use locale-aware date, time, number, and decimal formatting.
- Ensure file names, paths, and user-authored content are treated as untrusted data and displayed safely.
- Never use color or icon alone to convey a critical warning.

## 15. Design tokens and implementation mapping

When the sole founder adopts this proposal, implement tokens centrally in the existing Kotlin/Jetpack Compose theme rather than scattering literal values across screens.

Suggested mapping:

| Design-system concept | Android implementation direction |
|---|---|
| Semantic colors | Material 3 `ColorScheme` plus minimal documented extensions |
| Typography | Material 3 `Typography` |
| Shapes | Material 3 `Shapes` |
| Spacing | Central `FormaSpacing` values or equivalent |
| Icon sizes | Central dimensions and icon wrapper |
| Component behavior | Reusable Compose components with stable parameters |
| Theme selection | Preserve existing System/Light/Dark preference |
| Accessibility semantics | Compose semantics and explicit content descriptions |

Implementation rules:
- Keep theme and reusable components in a dedicated package/file structure when the codebase is ready for that refactor.
- Avoid adding a dependency for values that can be expressed with existing Compose/Material 3 APIs.
- Do not introduce Rust for UI tokens or layout. Kotlin/Compose is the correct host for Android UI. Rust remains reserved for separately justified processing engines.
- Keep editor-specific controls modular; do not force every specialist editor into generic card/button patterns.
- Add previews for light/dark themes and representative component states where practical.
- Add UI tests for behavior that is important to user data or navigation.

## 16. Verification and acceptance

A design-system implementation is not accepted merely because it compiles.

### 16.1 Static review
- All screen colors resolve through semantic tokens.
- Typography, spacing, shape, and icon sizing use shared definitions.
- No unsupported feature claims or misleading affordances are introduced.
- All new dependencies and assets have licence and maintenance review.
- No user document content is transmitted or logged by design-system components.

### 16.2 Automated verification
- Android build succeeds.
- Unit and UI tests pass where applicable.
- Android lint passes.
- Theme previews cover Light and Dark.
- Accessibility semantics are asserted for critical controls.
- Existing navigation, file selection, save, draft recovery, and settings behavior do not regress.

### 16.3 Visual and device verification
At minimum, record results for:
- Samsung Galaxy A33.
- Samsung Galaxy A07.
- Light, Dark, and System theme.
- Default and enlarged system text.
- Portrait and landscape where supported.
- Compact width and larger window configurations available to contributors and the founder.
- TalkBack and keyboard/focus navigation for major workflows.

Record screenshots with non-private test content. Do not include real user documents or personal information in evidence.

### 16.4 Acceptance checklist
- [ ] The sole founder has reviewed the brand direction and token proposal.
- [ ] One brand accent and its light/dark variants are approved.
- [ ] Semantic color pairs meet contrast targets in actual UI contexts.
- [ ] Typography and spacing tokens are implemented centrally.
- [ ] Shared components have documented states and accessibility semantics.
- [ ] Navigation labels and actions match implemented destinations.
- [ ] No planned feature is presented as operational.
- [ ] Home prioritizes current work and working actions.
- [ ] A consistent, licensed icon set is used.
- [ ] Galaxy A33 and A07 checks are recorded.
- [ ] Accessibility and large-text checks are recorded.
- [ ] Build, tests, lint, and regression checks pass.
- [ ] Known limitations and remaining risks are documented.

## 17. Traceability

| Requirement ID | Requirement | Verification evidence |
|---|---|---|
| DS-COLOR-001 | All app UI uses semantic color roles; no unreviewed per-screen brand colors. | Source scan and theme review |
| DS-COLOR-002 | Light and dark themes meet documented contrast targets. | Contrast report and device inspection |
| DS-TYPE-001 | Text uses the shared type scale and respects system font scaling. | Source review and large-text device test |
| DS-SPACE-001 | Shared spacing and shape tokens are used consistently. | Source review and screenshot comparison |
| DS-ICON-001 | One licensed icon family is used with accessible labels. | Asset/licence inventory and TalkBack test |
| DS-NAV-001 | Every primary navigation item opens a real, correctly named destination. | Navigation UI test and task walkthrough |
| DS-A11Y-001 | Critical controls expose correct semantics and can be operated accessibly. | Compose UI tests and TalkBack test |
| DS-ADAPT-001 | Primary workflows remain usable at supported window sizes and orientations. | Device/window-size test record |
| DS-STATE-001 | Save, error, loading, and recovery states are explicit and truthful. | Workflow tests and user acceptance |
| DS-BRAND-001 | Wordmark, app mark, and launcher assets follow the approved vector identity. | Asset review and device launcher inspection |

## 18. Risks and open decisions

| ID | Risk or decision | Required resolution |
|---|---|---|
| DS-R-001 | Rust values differ across supplied logo and earlier UI work. | Founder selects one brand direction and approves accessible variants. |
| DS-R-002 | Open home-screen PR changes navigation and uses some placeholder routes. | Review/reconcile before adopting its UI as the baseline. |
| DS-R-003 | SVG icon PR is stacked on the home-screen PR. | Review icon implementation, licensing, accessibility, and branch strategy independently. |
| DS-R-004 | Existing theme is defined inside `MainActivity.kt`. | Refactor only after the design tokens are agreed; avoid a broad rewrite in the specification PR. |
| DS-R-005 | Physical-device and accessibility evidence is incomplete. | Execute the device acceptance plan; do not infer acceptance from emulator CI. |
| DS-R-006 | Future desktop layouts may not map directly to phone components. | Define platform-specific adaptation when desktop implementation begins. |

## 19. Change control

- This document is a proposed design baseline until reviewed and adopted by the sole founder through the project's governance process.
- Material token changes require a documented reason and review of contrast, accessibility, and affected screens.
- Implementation changes must use a dedicated branch and pull request targeting `main`.
- The repository owner retains final merge authority.
- Record major design decisions as ADRs or in the relevant design-system revision history.
- Review this system when a new platform, major module, or significant accessibility requirement is introduced.

## 20. References

The following sources are identified in the FORMA Master Design & Engineering Standard v1.0 and inform this proposal. They are reference material, not a claim that FORMA is certified or compliant with those organizations' standards.

- Apple Human Interface Guidelines: https://developer.apple.com/design/human-interface-guidelines/
- Apple Design principles: https://developer.apple.com/design/human-interface-guidelines/design-principles
- Apple Accessibility: https://developer.apple.com/design/human-interface-guidelines/accessibility
- Apple Layout: https://developer.apple.com/design/human-interface-guidelines/layout
- Apple Typography: https://developer.apple.com/design/human-interface-guidelines/typography
- WPS Office features: https://www.wps.com/feature/
- NASA Systems Engineering Handbook: https://www.nasa.gov/reference/systems-engineering-handbook/
- ECSS-E-ST-40C Rev.1 — Software: https://ecss.nl/standard/ecss-e-st-40c-rev-1-software-30-april-2025/
- ECSS-Q-ST-80C Rev.2 — Software product assurance: https://ecss.nl/standard/ecss-q-st-80c-rev-2-software-product-assurance-30-april-2025/


## 21. WPS-inspired office interface specification

This section makes the WPS influence concrete at the workflow level. FORMA should adopt familiar office-suite patterns where they improve speed and discoverability, while retaining its own identity, Android conventions, and restrained visual language. It must not copy WPS branding, artwork, proprietary layouts, or exact visual compositions.

### 21.1 Suite-wide workspace model

FORMA is one suite with task-specific workspaces:
- **Home:** resume work, open files, and start a supported task.
- **Files:** browse and search user-authorized content.
- **Create:** choose a real creation workflow.
- **Settings:** configure the application.

Within an open document, the document workspace takes priority over global navigation. The user should be able to identify the current file, understand whether changes are saved, and reach the tools relevant to the current task without returning to Home.

### 21.2 Home workspace

The Home screen should behave like a practical office start centre, not a promotional landing page.

Recommended hierarchy:
1. Compact app identity and a clear Home title.
2. A prominent **Continue working** or **Recent** section.
3. Primary actions such as **Open file** and supported creation actions.
4. Optional file categories or pinned locations only when backed by real data and behavior.

Requirements:
- Recent items show useful file context and open the selected document.
- Search is a real query field with visible query state, clear action, and predictable results.
- Do not duplicate the same recent-file collection under different names.
- Shared, Starred, cloud, transfer, and scan features remain absent or explicitly marked unavailable until implemented.
- No advertising, upsell panel, or cloud prompt should compete with user documents.
- Avoid horizontal carousels for essential actions on compact phones.

### 21.3 Writer workspace

Writer should use a document-first canvas with compact, task-oriented controls.

**Phone layout**
- Top app bar: Back, document name, save/sync state (local save state only unless sync exists), and a concise overflow menu.
- Editing surface: readable page/document canvas with clear margins and visible cursor/selection.
- Contextual formatting row: appears when text is selected or the keyboard/editor context requires it.
- Common formatting actions: text style, bold, italic, underline, alignment, lists, and undo/redo only when implemented.
- Less frequent actions belong in labelled menus or a secondary tool sheet.
- The keyboard must not obscure the active line or essential controls.

**Expanded layout**
- Provide a persistent tool area or ribbon-like grouped toolbar when width permits.
- Group commands by task (Text, Paragraph, Insert, Review) only as those groups become functional.
- Keep the document canvas central and constrain line length for comfortable reading.
- Tool groups may collapse into overflow rather than shrinking touch targets.

### 21.4 Sheets workspace

Sheets should prioritize cell navigation, selection, and formula entry.

**Phone layout**
- Top bar: Back, workbook name, save state, and overflow.
- Formula/input bar: clearly labelled and associated with the selected cell.
- Grid: primary content area with legible row/column headers and selection state.
- Contextual bottom toolbar: common cell actions such as formatting, alignment, insert/delete, and sheet navigation when implemented.
- Avoid placing every spreadsheet command on screen simultaneously; group advanced operations in a labelled tool panel.

**Expanded layout**
- Show a wider grouped toolbar with common spreadsheet actions.
- Keep formula bar and grid visible together where practical.
- Preserve selected cell, scroll position, and edit state during layout changes.
- Do not claim formula, chart, pivot, or compatibility support until each capability is implemented and tested.

### 21.5 Slides workspace

Slides should make slide structure and presentation content easy to navigate.

**Phone layout**
- Top bar: Back, presentation name, save state, and overflow.
- Main area: current slide canvas, scaled without cropping.
- Slide navigation: compact thumbnail strip or clearly labelled slide list, with the active slide obvious.
- Contextual editing controls: show only the actions relevant to the selected object or slide.
- Presentation/playback is a separate action from editing and must not be implied unless implemented.

**Expanded layout**
- Use a three-region arrangement where space allows: slide thumbnails, central canvas, and contextual inspector/tool panel.
- A grouped ribbon may expose slide, insert, arrange, and format commands as they become functional.
- Keep selection and object handles visible and accessible.
- Avoid tiny thumbnails or controls that cannot be operated accurately.

### 21.6 PDF workspace

PDF is a reading and document utility workspace first. Reading, annotation, form filling, signing, and editing are distinct capabilities and must be represented honestly.

**Phone layout**
- Top bar: Back, file name, page position, and overflow.
- Document canvas: page content with stable zoom and page navigation.
- Contextual toolbar: only show supported actions such as find, zoom, page navigation, or annotation.
- Use a bottom sheet or overflow menu for secondary actions when needed.
- Do not label a generic file picker as PDF editing, signing, conversion, or annotation.

**Expanded layout**
- Consider a page thumbnail/navigation pane and a contextual tool panel.
- Keep the PDF page as the dominant surface.
- Preserve zoom and page position when panels open or close.

### 21.7 Cross-editor command behavior

- Keep Back, file identity, and save state in predictable locations.
- Use consistent command names and icon semantics across editors.
- Undo/Redo must reflect actual command history and be disabled when unavailable.
- Commands that cannot run in the current selection or file state must be disabled with an understandable reason where practical.
- Use contextual controls for selection-specific operations; do not leave irrelevant controls permanently visible.
- Put infrequent or destructive commands in overflow or a clearly labelled menu.
- Saving, exporting, converting, printing, signing, and sharing are separate operations. Never use one label to imply another.
- Preserve the document and editor state through ordinary navigation, rotation, and adaptive layout changes.
- No editor should show cloud status, collaboration presence, or AI processing unless the corresponding service is implemented and explicitly enabled.

### 21.8 Ribbon-inspired controls: desktop and expanded windows

WPS-like ribbon organization is most appropriate on wide screens, not as a miniature desktop ribbon squeezed onto a phone.

When FORMA reaches expanded/desktop layouts:
- Use a compact title/command area with file identity and common actions.
- Group tools under task-oriented tabs only when each tab contains implemented commands.
- Keep command groups visually separated and consistently ordered.
- Support keyboard navigation, visible focus, tooltips, and accessible names.
- Allow secondary groups to collapse or move into overflow.
- Provide a simple/collapsed mode where it improves document visibility.
- Keep the document canvas central; the ribbon must not consume disproportionate vertical space.
- Avoid copying WPS-specific labels, graphics, exact tab arrangements, or branding.

### 21.9 WPS influence acceptance

A screen may be described as WPS-inspired only when it demonstrates:
- Efficient access to real office actions.
- Clear document identity and save state.
- Task-specific tool grouping.
- Contextual controls that reduce clutter.
- A document-first editing canvas.
- Predictable behavior across Writer, Sheets, Slides, and PDF.

A screen does not qualify merely because it contains many icons, a toolbar, or a ribbon.

## 22. Refined Android bottom navigation specification

The bottom navigation bar presents the five primary destinations in a stable order. It must feel deliberate, balanced, quiet, and unmistakably native to FORMA. It is not a shortcut tray for every feature.

### 22.1 Product-owner direction

Use exactly five destinations, in this order:

| Position | Label | SVG icon | Destination |
|---|---|---|---|
| 1 | Home | home | Workspace overview, recent work, useful actions |
| 2 | Files | folder_open | Browse and search user-authorized files |
| 3 | Scan | document_scanner | Camera-based paper-to-PDF scanning |
| 4 | Discover | explore | Available modules, tools, and learning resources |
| 5 | Settings | settings | Appearance, privacy, and app preferences |

The former **Me** destination is named **Settings**. The former **Create** destination is named **Discover**. Creation remains available as an action within Home and Discover rather than occupying a primary navigation slot.

### 22.2 Visual construction

- Use a full-width bottom navigation surface, visually distinct from the content canvas through a subtle top divider or semantic surface tone—not a heavy shadow.
- Respect system navigation/gesture insets. The bar must not overlap Android's gesture area or content.
- Use one consistent, licensed SVG icon family and optical weight. Material Symbols Rounded is the current implementation choice.
- Use 24 dp icon artwork inside a minimum 48 dp interactive target.
- Use short, visible text labels for all five destinations on compact phones.
- Give the selected destination a restrained tonal indicator and clear selected-state semantics.
- Use equal-width items with enough room for the five labels at supported font scales. If labels cannot fit at enlarged text, use an adaptive navigation rail rather than silently removing labels.
- Avoid Unicode glyphs as final interface icons.
- Provide TalkBack labels and meaningful selected state. Decorative icons must not duplicate spoken labels.
- Keep the bottom bar visible on ordinary workspace destinations. A focused full-screen Scan camera may hide it while scanning, provided Close/back behavior is clear and captured pages are protected from accidental discard.

### 22.3 Behavior contract

- Home returns to the workspace overview.
- Files opens the file workspace; the shared query filters recent file names.
- Scan requests camera permission only when the user selects Scan. Permission denial does not block other FORMA functions.
- Scan supports multi-page capture, removal of the last captured page, and saving a separate PDF through Android's document destination picker. OCR and automatic edge detection must be labelled unavailable until implemented.
- Discover exposes available tools and modules, clearly separating implemented workflows from planned modules.
- Settings opens app preferences, including appearance. It replaces the former Me/Profile destination.
- Switching tabs must not silently discard an editor draft or an in-progress scan.
- The system Back action from Scan must return safely and confirm before deleting captured pages.

### 22.4 Acceptance checklist

- [ ] Exactly five destinations are shown in this order: Home, Files, Scan, Discover, Settings.
- [ ] Every tab opens the matching destination and uses the exact visible label.
- [ ] No Me/Profile tab remains.
- [ ] Scan requests camera permission only after a user action.
- [ ] Denying camera permission leaves the rest of FORMA usable.
- [ ] Scan can capture multiple pages and save an image-based PDF.
- [ ] Leaving a scan with unsaved pages requires confirmation.
- [ ] Search filters recent filenames and matching Home actions and shows an empty state.
- [ ] Icons come from the approved, licensed SVG family.
- [ ] Selected and unselected states are clear in Light and Dark themes.
- [ ] All items meet touch-target requirements and respect system insets.
- [ ] Labels remain legible at enlarged text settings.
- [ ] TalkBack and keyboard/focus behavior are verified.
- [ ] Tab switching preserves expected editor state.
- [ ] Compact phones and expanded windows use the appropriate navigation pattern.

## 23. Interface implementation sequence

To avoid a visually inconsistent partial redesign, implement the approved system in the following order:

1. Implement the five-destination information architecture and bottom navigation behavior.
2. Reconcile the brand accent and semantic Light/Dark palettes.
3. Implement central Compose design tokens and the reusable bottom navigation component.
4. Implement shared app bars, buttons, fields, lists, and feedback states.
5. Refine Home and Files around real, working workflows.
6. Apply task-specific phone toolbars and document canvases to existing editors.
7. Add expanded-window ribbon/rail/pane behavior when the corresponding workflows exist.
8. Run build, tests, lint, accessibility checks, and the Galaxy A33/A07 acceptance plan.

Do not implement a visual shell for features that do not exist. Each editor command and navigation destination must be connected to a real capability or clearly disabled/labelled as unavailable.

## 24. Additional traceability

| Requirement ID | Requirement | Verification evidence |
|---|---|---|
| DS-WORKSPACE-001 | Home and Files prioritize user work and working actions over promotion. | Screen review and task walkthrough |
| DS-EDITOR-001 | Writer, Sheets, Slides, and PDF use document-first layouts with task-specific controls. | Per-editor UI review and workflow tests |
| DS-RIBBON-001 | Ribbon-like grouped controls appear only on sufficiently wide layouts. | Window-size screenshots and keyboard test |
| DS-BNAV-001 | Phone navigation exposes exactly Home, Files, Scan, Discover, and Settings, in that order, with a real destination for each. | Compose UI navigation tests |
| DS-BNAV-002 | Bottom navigation respects insets, touch targets, font scaling, and selected-state semantics. | Device screenshots, TalkBack, and large-text tests |
| DS-BNAV-003 | Tab changes preserve expected editor, search, and draft state. | Navigation regression tests |
| DS-EDITOR-002 | Save, export, convert, sign, print, and share are distinct truthful operations. | Action-to-capability traceability review |


---

**End of proposed FORMA Design System v1.0**
