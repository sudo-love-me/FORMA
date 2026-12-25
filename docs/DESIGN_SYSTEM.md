# FORMA Design System v1.0

**Document ID:** FORMA-DS-001  
**Version:** 1.0  
**Status:** Proposed baseline — team review required  
**Date:** 25 December 2026  
**Applies to:** Android UI first; future Windows and Linux interfaces require platform-specific adaptation  
**Related baseline:** FORMA Master Design & Engineering Standard v1.0  
**Implementation status:** Specification only. No application theme or component code is changed by this document.

> **Decision authority:** This proposal does not approve a final brand palette or settle product-design disagreements. All three brothers are equal product decision-makers. The repository owner, `sudo-love-me`, retains exclusive authority to approve and merge repository changes into `main`.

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

The following values are **candidates for team review**, not approved brand decisions.

Repository evidence at the time of drafting:
- The current Android theme in `MainActivity.kt` uses light primary `#315C75`, secondary `#557D78`, background `#F5F7F8`, and dark background `#10171D`.
- The supplied FORMA logo work uses rust `#B5380C`.
- Earlier UI work has also used `#B86A4D`.

These values are inconsistent. The team should choose one brand accent and then derive accessible light- and dark-theme roles from it. Do not mix the three accent colors ad hoc.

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
- Final logo color and in-app placement require team approval.

## 8. Navigation and information architecture

The current `main` branch has Home, Files, and Settings documented in project status, while the existing workspace enum also includes Create. A separate open PR proposes Home / Files / Scan / Discover / Me. This proposal does not treat that unmerged navigation as the accepted baseline.

Recommended near-term Android primary destinations:
1. **Home** — resume work and expose a few useful, implemented actions.
2. **Files** — browse and search user-authorized local files.
3. **Create** — start only workflows that currently work.
4. **Settings** — appearance and app preferences.

This is a design recommendation for team review, not an approved product decision.

Rules:
- Use stable labels and destinations. A tab must not be a placeholder disguised as a working feature.
- Keep primary navigation to the smallest set of genuinely distinct destinations.
- On phones, use bottom navigation when there are a small number of peer destinations.
- On wider windows, consider a navigation rail or persistent sidebar based on available content width.
- The brand mark/wordmark should have one predictable action; by default it should return to Home, not unexpectedly open profile/settings.
- Search must be a real search interaction, not a decorative field that opens an unrelated screen.
- Keep Scan, Shared, Starred, Discover, Profile, and other future destinations out of primary navigation until their behaviors and acceptance criteria exist.
- Preserve back navigation, editor state, and selected files across ordinary navigation changes.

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

When the team approves this proposal, implement tokens centrally in the existing Kotlin/Jetpack Compose theme rather than scattering literal values across screens.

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
- Compact width and larger window configurations available to the team.
- TalkBack and keyboard/focus navigation for major workflows.

Record screenshots with non-private test content. Do not include real user documents or personal information in evidence.

### 16.4 Acceptance checklist
- [ ] The three brothers have reviewed the brand direction and token proposal.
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
| DS-R-001 | Rust values differ across supplied logo and earlier UI work. | Team selects one brand direction and approves accessible variants. |
| DS-R-002 | Open home-screen PR changes navigation and uses some placeholder routes. | Review/reconcile before adopting its UI as the baseline. |
| DS-R-003 | SVG icon PR is stacked on the home-screen PR. | Review icon implementation, licensing, accessibility, and branch strategy independently. |
| DS-R-004 | Existing theme is defined inside `MainActivity.kt`. | Refactor only after the design tokens are agreed; avoid a broad rewrite in the specification PR. |
| DS-R-005 | Physical-device and accessibility evidence is incomplete. | Execute the device acceptance plan; do not infer acceptance from emulator CI. |
| DS-R-006 | Future desktop layouts may not map directly to phone components. | Define platform-specific adaptation when desktop implementation begins. |

## 19. Change control

- This document is a proposed design baseline until reviewed and adopted by the three brothers through the project's agreed governance process.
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

---

**End of proposed FORMA Design System v1.0**
