# FORMA User-Facing Design Audit

**Audit date:** 2026-12-25  
**Scope:** Android app UI source on `main`, proposed home/navigation redesign in PR #15, and SVG icon work proposed in PR #17.  
**Method:** Static review of Jetpack Compose UI source, navigation callbacks, visible labels, theme values, and the FORMA Master Design & Engineering Standard v1.0.  
**Limitations:** No APK was visually inspected in this audit; no screenshots, A33/A07 touch tests, TalkBack session, font-scaling session, or physical-device measurements are claimed. Findings about likely layout/accessibility behavior require device validation.

## 1. Executive assessment

FORMA has a useful foundation: the current app exposes a small set of real workflows, has a recognizable text-based brand header, supports light/dark/system theme selection, and gives users direct access to files and creation actions. The existing editor also communicates local draft recovery.

The proposed PR #15 home redesign is more visually ambitious, but it currently makes the product look more capable than the underlying actions are. Several labels imply PDF editing, signatures, conversion, scanning, transfer, and broad format support even though the callbacks open the generic document picker. Navigation names also do not consistently describe their destinations.

**Recommendation:** Do not accept the proposed home/navigation redesign as-is. First correct action-to-label truthfulness and navigation semantics. Then consolidate the visual system and test the revised design on the Galaxy A33 and A07. Do not add more promotional cards or visual decoration until the main task hierarchy is clear.

This is an internal project audit. It does not establish certification or compliance with Apple, NASA, ECSS, or any external design standard.

## 2. Audit baseline

### Current `main`

- Five bottom destinations in current source order: Home, Files, Scan, Discover, Settings.
- Discover is backed by the existing Create content screen and contains supported creation workflows, including FORMA Sheets.
- Scan is a real destination backed by the Scan screen; it is not the placeholder described in the historical PR #15 proposal.
- Files now includes the merged read-only SAF folder browser (PR #70).
- Home contains a workspace introduction, create/open quick actions, recent files, and a list of planned modules with status labels.
- Files provides a real search field, browse action, new-document action, and recent-file list/grid controls.
- Create distinguishes a plain-text document, a presentation outline, opening an existing file, and a Docs tutorial.
- Settings exposes System / Light / Dark appearance selection and high-level privacy messaging.
- The top app bar is a text wordmark and tagline; bottom navigation currently has no icons.

### Proposed PR #15

- Replaces the four-item navigation with Home / Files / Scan / Discover / Me.
- Replaces the Home content with feature cards, quick-action chips, This Device / Recent / Shared / Starred tabs, import and transfer rows, a broad format claim, recent documents, and a floating create button.
- Changes dark palette values and introduces a blue/rust/pastel-card visual treatment.
- Makes the header wordmark a clickable control that navigates to Me.
- The proposed Scan page is a placeholder and its action opens the generic document picker; Discover opens the existing Create content; Me opens Settings.

### Proposed PR #17

- Adds bundled Google Material Symbols Rounded SVG assets and a local SVG rendering helper.
- Replaces many Unicode glyphs in the PR #15 UI with named SVG icons.
- This is directionally preferable to arbitrary text glyphs, subject to accessibility, rendering, licensing, and integration review.
- PR #17 is stacked on PR #15 rather than independently based on approved `main`; follow the repository's branch policy when this work is recreated.

## 3. Findings and required actions

Priority definitions:
- **P0 — user trust / core task correctness:** resolve before accepting the redesign.
- **P1 — usability and consistency:** resolve before calling the visual foundation stable.
- **P2 — refinement:** improve after core hierarchy and behavior are correct.

| ID | Priority | Finding | User impact | Recommended action |
|---|---|---|---|---|
| UX-001 | P0 | Feature cards and quick actions advertise PDF editing, signatures, conversion, image-to-PDF, PDF-to-Word, and “Any format”, but their callbacks open the generic document picker. | Users expect an operation and instead receive a file picker; the interface overstates capability. | Replace each label with the actual implemented action, or visibly mark it planned/disabled. Only expose an action as available when its workflow exists and is tested. |
| UX-002 | P0 | The “Supports importing 100+ file types” claim is not backed by a support matrix or representative tests. | Misleads users about compatibility and may lead them to trust unsupported files. | Remove the numeric claim. Publish a tested format matrix distinguishing open, preview, edit, and export support. |
| UX-003 | P0 | The proposed Transfer Assistant row also routes to the generic open-document picker. | Suggests cross-device transfer functionality that is not present in the callback. | Remove it or label it accurately as file import. Add a transfer feature only with a real, privacy-reviewed workflow. |
| UX-004 | P0 | Scan is a primary navigation destination although camera scanning is not implemented; its action opens the document picker. | A primary destination promises a scanner and fails to provide one. | Keep Scan out of primary navigation until capture, crop, processing, and save behavior exist. |
| UX-005 | P2 | Discover is the public label for the Create content destination. | The label must accurately communicate that it contains available modules and creation workflows. | Keep the current Home, Files, Scan, Discover, Settings order; make Discover content clearly distinguish working tools from planned modules, and keep Sheets discoverable there. |
| UX-006 | P1 | The FORMA wordmark itself navigates to Me/Settings. | Tapping a brand mark normally signals Home; this behavior is surprising. | Make the wordmark return to Home. Put Settings/Profile behind its own labelled control. |
| UX-007 | P1 | The header search-looking surface navigates to Files, but the home screen's searchText is not connected to an input. A scanner glyph is included in the same clickable surface. | Search looks available but cannot search from Home; the extra icon suggests a second action with no independent behavior. | Implement a real query field with visible filtering and a clear affordance, or remove it. Place Scan separately only when functional. |
| UX-008 | P1 | The second header control shows scanner and explore symbols together but has one callback. | The visual grouping implies two actions while the hit target performs one. | One visible action per hit target; use a clear label or tooltip where icon-only controls are necessary. |
| UX-009 | P1 | This Device and Recent currently show essentially the same recent-document data; This Device is not a full device file browser. | Users cannot infer what content each tab contains. | Rename the working view to Recent, or implement a distinct This Device browser. Do not imply full filesystem access. |
| UX-010 | P1 | Shared and Starred are placeholder states. | Primary-looking tabs create expectations of sharing/favourites. | Keep them out of primary tabs until implemented, or clearly mark them as unavailable without presenting them as active workflows. |
| UX-011 | P1 | The PR #15 visual palette is not yet a unified brand system. | Blue, rust, pastel cards, and neutral surfaces are introduced ad hoc; light and dark schemes do not share a clear semantic mapping. | Define semantic color tokens for background, surface, text, border, primary, secondary, accent, success, warning, and error. Derive both themes from the same token roles. |
| UX-012 | P1 | Rust values differ: UI rust is #B86A4D, while the approved logo SVG uses #B5380C. The existing light theme also uses blue-grey and green accents. | Brand color appears inconsistent across app, logo, and theme. | Agree one approved rust value and map it to semantic tokens. Update logo, launcher, and UI together only after team approval. |
| UX-013 | P1 | The in-app header uses typed “FORMA” text rather than the approved vector logo asset. | The product identity may differ between the app, launcher, and repository banner. | Reconcile approved logo usage, launcher/adaptive icon, splash, and header. Preserve legibility at small sizes; do not force the full banner artwork into a tiny app icon. |
| UX-014 | P1 | The home page stacks multiple horizontally scrolling rows, large feature cards, promotional content, and recent files. | Core actions and recent work may be pushed down, especially on compact phones. | Prioritize Continue/Recent, Open, and Create. Put secondary utilities lower or in a clearly grouped tools area. Validate scroll depth on both target devices. |
| UX-015 | P1 | The floating + duplicates Create/New document actions and has no visible text label. | The main action hierarchy is unclear and its purpose depends on icon interpretation. | Give it one defined action and accessible name, or remove it. Avoid competing primary actions. |
| UX-016 | P1 | Unicode symbols in PR #15 are visually inconsistent across fonts and devices. | Icon shape, weight, alignment, and meaning may vary by system font. | Use a consistent bundled SVG icon family. Keep icon meanings conventional and use a common size, stroke/weight, and alignment. |
| UX-017 | P1 | PR #17's SVG icon helper gives icons content descriptions even when visible adjacent text already names the same action. | Screen readers may announce redundant labels, depending on Compose semantics and parent merging. | Treat decorative icons as decorative when adjacent text labels the action. Give icon-only controls one meaningful accessible name at the control level. Verify with TalkBack. |
| UX-018 | P1 | A fixed five-item bottom bar may become crowded on compact device widths and larger font settings. | Labels may compress or become difficult to read/reach. | Prefer four meaningful destinations at this stage. Test at default and enlarged font/display settings on both phones. |
| UX-019 | P1 | The source shows no single documented spacing, radius, typography, component-size, or touch-target token set. | Screens can drift into slightly different styles as features grow. | Establish a small design-token file and shared components before more screens are added. |
| UX-020 | P2 | Home feature cards use several bespoke pastel fills while other controls use surface containers and separate accent colors. | The screen may feel assembled from unrelated card styles. | Reduce card variants to a small semantic set: primary action, secondary action, and neutral content. Use accent color sparingly. |
| UX-021 | P2 | Recent document rows are visually minimal and show little context beyond the filename. | Users may struggle to distinguish files with similar names or understand file type/location. | Add only verified metadata such as file type and provider/location where available; avoid invented dates or unsupported status labels. |
| UX-022 | P2 | Main and editor screens rely on default Material typography without a documented app-specific type scale. | Headings, helper text, labels, and dense metadata may not form a stable hierarchy. | Define a restrained typography scale with readable body text and system font scaling. Avoid all-caps labels where they add noise. |
| UX-023 | P2 | The Settings screen contains broad privacy statements but little discoverable explanation of permissions and local file behavior. | Users may not understand what is stored locally or what happens when access is revoked. | Add concise, accurate explanations and contextual permission/error guidance. Do not make privacy guarantees broader than verified behavior. |

## 4. Recommended information architecture

For the current feature set, use four primary destinations:

1. **Home** — recent work, one clear Open action, one clear Create action, and a small set of genuinely available shortcuts.
2. **Files** — browse/import through Android's document picker, search recent items, and manage recent entries.
3. **Create** — new plain-text note, presentation outline, and other currently implemented creation flows. Clearly label prototype output types.
4. **Settings** — appearance and concise privacy/storage information.

Do not add Scan, Shared, Starred, Transfer, or Profile as primary destinations until those features have distinct, implemented user workflows. A future scanner may be a contextual action in Files or Create before it deserves a permanent navigation slot.

## 5. Recommended Home hierarchy

Suggested content order:

1. Header: approved compact FORMA identity and one functional search entry point.
2. Welcome/continue area: recently opened work, if available.
3. Primary actions: **Open file** and **New text document**.
4. Recent files: useful filename and verified type; list/grid preference may remain available.
5. Available tools: PDF preview, image preview, CSV editor, and presentation outline, each described by its actual capability.
6. Planned capabilities: optional, visually separated roadmap information—not disguised as working shortcuts.

Avoid repeating the same Create/Open action in the header, hero card, quick-action row, and floating button.

## 6. Visual system recommendations

### Brand and color
- Treat the approved FORMA logo as the source of brand identity.
- Select one rust accent with the product decision-makers; do not infer that the logo and current UI rust values are interchangeable.
- Use semantic tokens rather than hard-coded colors inside individual screens.
- Keep the main UI neutral and restrained; use rust as a brand accent, not as a color for every icon and call to action.
- Define light and dark values together and verify text/icon contrast.

### Typography
- Use a compact, consistent hierarchy: screen title, section title, card title, body, helper/metadata.
- Keep body and helper text comfortably readable.
- Respect Android font scaling; do not solve overflow by clipping or silently shrinking text.
- Avoid unnecessary uppercase labels and excessive competing headline styles.

### Spacing and components
- Establish a repeatable spacing scale and standard card/button/text-field dimensions.
- Standardize corner radii, icon box sizes, dividers, and elevation.
- Use a small number of reusable card styles.
- Keep touch targets comfortable and ensure labels do not wrap into confusing shapes.

### Icons
- Prefer one icon family with consistent visual weight.
- Use icons to reinforce a visible label, not replace an unclear label.
- Do not use two symbols to represent multiple actions inside one clickable surface.
- Decorative icons should not be announced separately by screen readers when the adjacent text already describes the control.
- Bundle icons locally; no remote icon dependency is needed at runtime.

### Motion and feedback
- Use short transitions only where they clarify navigation or state changes.
- Respect system animation settings.
- Provide visible loading, empty, success, and error states.
- Do not use promotional motion or decoration that delays document tasks.

## 7. Accessibility and responsive validation

The following are not verified by static source review and must be tested on both Galaxy A33 and Galaxy A07:

- TalkBack reading order and accessible names for every interactive control.
- No duplicate announcements from icon plus visible label.
- Touch target size and spacing, especially in bottom navigation and quick actions.
- Default and enlarged system font/display settings.
- Contrast in light and dark modes.
- Portrait and landscape behavior where supported.
- Keyboard appearance and dismissal in editor screens.
- Empty, loading, error, unavailable-permission, and success states.
- Scroll depth and discoverability of Open/Create/Recent on compact screens.
- Consistent Back behavior from nested flows.

Record actual device/build details and screenshots in the physical-device acceptance record. Do not mark these checks passed based on emulator screenshots alone.

## 8. Suggested acceptance gates for the redesign

A revised Home/navigation PR is ready for product review only when:

- Every visible action has a distinct, accurately named behavior.
- No unimplemented workflow is presented as available.
- File format claims match a maintained support matrix.
- Primary navigation names match their destinations.
- Search accepts and applies a query, or is not shown as a search control.
- The logo returns to Home and is consistent with the approved brand assets.
- Light/dark palettes use the same semantic token roles.
- Typography, spacing, icon sizes, and component styles are documented and reused.
- TalkBack, font scaling, touch targets, and contrast are checked on both target devices.
- Screenshots should cover Home, Files, Scan, Discover, Settings, editor, PDF preview, and key empty/error states.

## 9. Implementation order

1. **P0 truthfulness:** remove unsupported feature claims and correct misleading labels/actions.
2. **P1 navigation:** settle Home / Files / Create / Settings and fix header behavior.
3. **P1 design tokens:** agree logo/rust, semantic colors, typography, spacing, and icon conventions.
4. **P1 layout:** simplify Home around Open, Create, Continue/Recent.
5. **P1 accessibility:** accessible control names, TalkBack, font scaling, contrast, and touch target checks.
6. **P2 polish:** refine cards, metadata, motion, empty states, and small visual details.

Do not begin a broad visual rewrite before the product decision-makers agree on the information architecture and brand tokens. Make the smallest coherent changes, capture before/after screenshots, and keep the changes on a dedicated branch.

## 10. References

- FORMA Master Design & Engineering Standard v1.0, especially Sections 2.1–2.5 (design philosophy, visual direction, navigation, accessibility), 3.3 (traceability), 6.4 (branch/PR workflow), and 7 (verification/validation).
- FORMA Team Governance & AI-Assisted Development Policy.
- Current repository UI source: `app/src/main/java/org/forma/app/MainActivity.kt`.
- Proposed home/navigation UI: `app/src/main/java/org/forma/app/FormaHomeScreen.kt` in PR #15.
- Proposed icon system and SVG assets in PR #17.
