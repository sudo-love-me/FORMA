# FORMA Motion System — Implementation Specification

**Status:** Founder-selected scope; implementation in progress  
**Target platform:** Android (Jetpack Compose)  
**Branch:** `feature/forma-motion-system`  
**Scope:** 26 explicitly selected motion placements; M21 is intentionally excluded.

## 1. Decision record and scope

The founder selected the exact placements below and approved the interaction profile:

- Carousel control: **user-controlled** (swipe and tap; no autoplay).
- Integration scope: **selected placements plus consistency corrections**.
- Quality direction: **smooth**, restrained, predictable, accessible motion.
- M21: excluded. Do not add placements without a new founder decision.

| ID | Screen | Approved placement |
|---|---|---|
| M01 | Discover | 3D template carousel |
| M02 | Sheets | 3D workbook-template carousel |
| M03 | Study Studio | Study-set selection/detail transition |
| M04 | Home | Featured cards and quick tools |
| M05 | Files | Collection browsing |
| M06 | Files | List/grid switching |
| M07 | Scan Studio | Toolkit/Library |
| M08 | Camera | Capture and scan processing |
| M09 | Study Studio | Learning-method transitions |
| M10 | Study Studio | Flashcard answer reveal |
| M11 | Settings | Category/detail |
| M12 | Gallery | Media selection |
| M13 | Text note and DOCX editors | Editor entry and contextual save feedback |
| M14 | Slides Studio | Setup/editor and slide selection |
| M15 | Sheets workbook editor | Toolbar/panel transitions |
| M16 | PDF Reader | Page/tool transitions |
| M17 | PDF Signature Studio | Signature workflow stages |
| M18 | Conversion tools | Configuration/processing/result states |
| M19 | Page Editing Studio | Preview/tool-panel transitions |
| M20 | Backup and Restore | Operation state transitions |
| M22 | Image viewer | Viewer entry and contextual controls |
| M23 | CSV viewer/editor | Viewer/editor transitions |
| M24 | DOCX preview | Preview/edit transition |
| M25 | Docs tutorial | Tutorial step transitions |
| M26 | SAF folder browser | Folder navigation |
| M27 | Other document tools | Contextual transitions for real state changes only |

This specification records selected UI motion and technical implementation boundaries. It does not approve new document engines, new persistence formats, cloud services, new permissions, or changes to existing data/security contracts.

## 2. Shared motion system

Implement a small, reusable motion layer using existing Compose dependencies and project conventions. Do not add a third-party animation dependency unless a concrete requirement cannot be met by the existing stack and the dependency is separately reviewed.

### 2.1 Timing tokens

Initial target ranges (tune only with measured interaction and accessibility evidence):

- Micro feedback: 100–140 ms.
- Short transitions: 160–200 ms.
- Standard transitions: 220–280 ms.
- Emphasis transitions: 300–380 ms.
- Progress: driven by actual operation state/progress; never fabricated or time-based.

Use decelerating easing for entering content, accelerating easing for exits, and smooth in/out easing for spatial changes. Press feedback may use a restrained spring but must settle promptly and must not alter hit targets.

### 2.2 Reduced motion

Centralise the motion policy and make it available to all selected placements.

- Respect Android animator duration scaling and the Compose/platform animation scaling APIs supported by the project's pinned Compose version.
- When motion is disabled or reduced, remove perspective and significant translation/scale; use immediate state changes or a brief opacity-only fallback.
- Preserve all functionality, focus, semantics, selection and operation feedback without animation.
- Do not claim Android animator duration scale is a complete user reduced-motion accessibility preference. Keep the policy extensible for a dedicated in-app preference if separately approved.
- Never make save, capture, conversion, backup, restore, navigation or other business operations depend on animation completion.

### 2.3 Consistency and lifecycle

- Use semantic design-system tokens; preserve the existing FORMA palette, including rust. Do not create a separate motion colour palette.
- Support light/dark themes and existing contrast requirements.
- Keep animation state bounded and screen-scoped. Avoid retaining Activity, Context, SAF provider or document references in long-lived animation objects.
- Cancel or settle animations safely when a screen leaves composition, lifecycle changes, or a gesture is interrupted.
- Avoid animating high-frequency editor content, text input, canvas strokes, signature paths, spreadsheet cells or PDF rendering.
- Keep accessibility semantics stable; expose selection and state changes independently of visual motion.

## 3. Placement behaviour

### M01–M02: finite 3D template carousels

- Use the existing template card composables and established template selection/navigation callbacks.
- Show one primary centre card with restrained perspective/rotation/scale on adjacent cards.
- Support tap and horizontal swipe. User controls movement; **no autoplay**.
- Finite list only; first/last boundaries are explicit. No infinite wraparound.
- Preserve selected item identity with stable keys. Selection changes only through valid user actions.
- Provide a flat, non-perspective fallback under reduced motion and when layout constraints make the 3D treatment unsuitable.
- Preserve vertical parent scrolling and accessible alternatives (TalkBack, keyboard/focus where supported).
- Avoid repeated image decoding, excessive shadows, off-screen recomposition and unbounded gesture queues.

### M03–M06: navigation and browsing

M05 collection document cards use LazyColumn's item animation support with the existing stable document-URI keys. Enter, exit and placement motion is bounded to visible lazy items and is disabled when the shared platform motion policy is off. This does not change collection membership, file access, removal semantics or source-file persistence.

- M03: transition between study-set selection and detail without losing library state or the selected set.
- M04: restrained featured-card/quick-tool entrance and press feedback; no staggered sequence that delays access.
- M05: contextual collection browsing transitions; preserve current collection and scroll state where the existing screen supports it.
- M06: list/grid transition preserves item identity, scroll position as far as the existing layout permits, and current selection.

### M07–M12: scan, learning, settings and gallery

- M07: refine Toolkit/Library state transition without changing tab semantics.
- M08: capture feedback and processing-stage transitions; never delay shutter/capture initiation.
- M09: learning-method transitions preserve the active study set and relevant method state.
- M10: flashcard answer reveal is explicit, repeat-safe and accessible without animation.
- M11: Settings category/detail navigation; preserve back behaviour and focus.
- M12: gallery selection state must be communicated semantically, not by colour alone.

### M13–M19: editors and document workflows

- M13: gentle editor entry and contextual save feedback; typing and cursor movement remain immediate.
- M14: Slides setup-to-editor and slide selection transitions; do not animate the editing canvas during direct manipulation.
- M15: toolbar/panel transitions only; do not animate cell-by-cell workbook updates.
- M16: PDF page/tool transitions; rendering and page navigation remain independent of transition completion.
- M17: signature workflow stage transitions; drawing, dragging and signature capture remain immediate.
- M18: configuration, review, processing, completion and failure states reflect actual operation state. Success appears only after output is fully written and verified by the existing workflow.
- M19: page preview/tool-panel transitions; preserve the original source on operation failure.

### M20, M22–M27: operations and remaining tools

- M20: backup/restore transitions are state-driven and reflect real progress. Do not invent percentages or imply completion before verification.
- M22: image viewer entry and contextual controls; preserve pinch/zoom/pan responsiveness.
- M23: CSV viewer/editor state changes; keep cell/text editing responsive.
- M24: DOCX preview-to-edit transition; do not imply unsupported format compatibility.
- M25: tutorial step transitions; controls and navigation remain immediately usable.
- M26: SAF folder navigation; provider latency, permission outcomes and errors are represented as real states. Never infer raw filesystem paths from SAF URIs.
- M27: apply only contextual transitions to actual state changes in the existing document tools. No blanket animation of every control or content update.

## 4. Engineering approach

1. Reinspect the current branch and exact source files before each implementation batch.
2. Introduce the shared motion tokens/policy and reusable transition helpers first.
3. Integrate M01–M06, then M07–M12, then M13–M19, then M20 and M22–M27.
4. Keep each batch coherent and add tests alongside implementation.
5. Finish with consistency, accessibility, lifecycle and regression review.
6. Update traceability, project status, verification log and physical-device test plan with evidence.

Use native Compose facilities (including `graphicsLayer` for perspective/rotation/scale where appropriate) where compatible with the project's pinned APIs. Avoid custom gesture handling that breaks nested scrolling or accessibility. Do not use animation callbacks to trigger business operations.

## 5. Verification requirements

Automated tests must cover, where applicable:

- Motion token and policy behaviour, including disabled/reduced animation.
- Carousel first/last bounds, swipe/tap selection, stable identity, repeated input and cancellation.
- Reduced-motion flat fallback and semantic selection.
- Navigation state retention and lifecycle cancellation.
- Flashcard reveal repeat safety and accessible state.
- Capture, editor, conversion, backup/restore and document-operation state transitions.
- No animation-dependent success, persistence or destructive action.
- Light/dark theme and large-font layouts.
- Regression of existing screen navigation, editing, rendering and operation behaviour.

CI results must be tied to the exact latest PR head SHA. A successful emulator/build run does not establish physical-device acceptance.

## 6. Physical-device acceptance

The physical-device batch must include Galaxy A07 and Galaxy A33 when available:

- Portrait and landscape.
- Large font/display scaling.
- Android animation scale disabled and enabled.
- TalkBack/focus navigation.
- Rapid repeated carousel swipes and boundary behaviour.
- Background/resume during transitions and active operations.
- Editors, signature drawing, PDF viewing and large document workflows.
- Reduced-motion fallback, visual stability and responsiveness.

Record exact device model, Android version, build/commit, steps, observed result and any evidence. Do not claim a 60 Hz performance guarantee; treat frame pacing as a measured objective.

## 7. Explicit exclusions and safety constraints

- M21 is excluded.
- No autoplay or infinite carousel.
- No global navigation redesign or unselected motion placements.
- No palette replacement; preserve rust and all existing semantic colours.
- No new document engine, cloud service, permission, backend, network access or unrelated product feature.
- No animation-dependent persistence, success state, transaction or destructive action.
- No raw filesystem assumptions; retain SAF boundaries.
- No sensitive data in diagnostics.
- No unnecessary dependency.
- No changes to `main`, merge, PR closure or ready-for-review action without founder authorisation.

## 8. Current implementation status

**Implementation is in progress.** The following work is committed to the feature branch; this is an implementation inventory, not a claim of completed acceptance.

### Shared foundation
- Shared timing tokens and motion-enabled policy are implemented.
- A single root-level `FormaMotionProvider` observes Android animator-duration, transition-animation and window-animation scales for the FORMA UI tree. Descendant screens, status labels and press-feedback controls read the same composition-local policy rather than registering duplicate observers. The observer is unregistered when the root provider leaves composition. Settings-read or observer-registration failures fail closed to non-animated UI; observer cleanup is guarded so provider failures do not crash disposal.
- Search placeholder shimmer and search-clear text fade now also read the shared policy; when platform motion is disabled, the shimmer is replaced with a static placeholder and the clear transition settles immediately. The infinite shimmer is not allowed to continue independently of the reduced-motion policy.
- The remaining selected-placement exceptions found during the consistency sweep are corrected: Scan Studio navigation icon/background colour feedback and the Image-to-PDF/PDF-to-Word settings-dialog enter/exit transitions now use the shared policy. With motion disabled, they settle immediately without scale/translation. The conversion dialog durations use the shared standard/micro tokens rather than local numeric timings.
- Bottom-navigation pill position, item scale, icon tint and press feedback all use the shared policy; when motion is disabled they settle immediately.
- Destination entry transitions, operation-status transitions and a reusable finite 3D carousel are implemented.
- Motion never triggers or gates business operations.
- No third-party motion dependency, Android permission or network capability was added.

### Placement coverage
| ID | Current implementation evidence | Status |
|---|---|---|
| M01 | Discover finite user-controlled 3D template carousel | Implemented; device validation pending |
| M02 | Sheets finite user-controlled 3D workbook-template carousel | Implemented; device validation pending |
| M03 | Stable-ID keyed study-set library/detail content transition; detail content resolves from the animated target ID | Implemented; visual and state-retention validation pending |
| M04 | Featured content transitions and restrained card/quick-tool press feedback | Implemented; device validation pending |
| M05 | Stable collection-ID keyed detail title transition, animated referenced-item count, and stable-URI keyed LazyColumn document-card entrance/exit/placement transitions; animations are disabled under the shared reduced-motion policy | Implemented; large-list, scroll and device validation pending |
| M06 | Files list/grid content visibility transition and animated toggle label | Implemented; scroll/large-list behaviour needs device validation |
| M07 | Scan Studio Toolkit/Library transition | Implemented through existing transition with shared policy |
| M08 | Camera capture/save status transitions plus an animated indeterminate busy indicator driven by the actual capture/save busy state; shutter initiation remains immediate | Implemented; device validation pending |
| M09 | Study-learning method transitions | Implemented through existing transition with shared policy |
| M10 | Flashcard answer reveal transition | Implemented; accessibility/device validation pending |
| M11 | Settings category/detail content transition keyed to the selected category | Implemented; back/focus validation pending |
| M12 | Gallery selection colour and semantic selected state | Implemented; TalkBack/device validation pending |
| M13 | Text and DOCX editor entry plus animated save-state feedback for preparation, location selection, active write/verification, cancellation, success and failure; status is derived from existing operation callbacks | Implemented; physical-device validation pending |
| M14 | Editor entry, animated selected-slide counter, and direction-aware transition of the read-only slide preview when selection changes; editable title/content fields remain immediate | Implemented; visual and accessibility validation pending |
| M15 | Sheets ribbon/section-panel and status transitions | Implemented; workbook interaction regression pending |
| M16 | Selected-page thumbnail border feedback, restrained reveal of the newly rendered PDF page, and shared animated status feedback for actual PDF export success/cancellation/failure states; PDF rendering and export remain independent of animation completion | Implemented for existing export/status states; File Toolkit remains the existing platform AlertDialog |
| M17 | PDF Signature Studio busy/status feedback | Implemented; drawing remains immediate |
| M18 | Conversion processing and result status feedback, including shared animated status transitions for Image-to-PDF generation/save/verification and PDF-to-Word analysis/generation/save/verification | Implemented for the existing conversion flows; operation success remains state-driven and independent of animation completion |
| M19 | Page thumbnail selection feedback, animated reveal of successfully rendered preview, note-preview overlay and state-driven busy/status feedback; source-preservation behaviour remains unchanged | Partial; full tool-panel transition and device validation remain |
| M20 | Backup/restore processing feedback | Implemented; completion remains state-driven |
| M22 | Decoded image enters with restrained fade/scale after the real load completes | Implemented; device validation pending |
| M23 | Selected-cell/axis colour transition with selected semantics; editor input remains immediate | Implemented; large-table/device validation pending |
| M24 | Preview-to-editor AnimatedContent transition; text editing remains immediate | Implemented; device validation pending |
| M25 | Docs tutorial receives the shared destination-entry transition when opened; its six guidance cards remain a static scrolling reference with no current-step state or step navigation | Entry transition implemented; per-step transition is not applicable to the current interaction model |
| M26 | In-app SAF folder path title transition on navigation | Implemented; provider/permission/device validation pending |
| M27 | Existing document-tool operation status now uses the shared animated status component for actual busy and result-state changes; processing and save operations remain independent of animation completion | Implemented for the generic export tool; other tools retain their existing screen-specific transitions |

### Automated verification status
- Unit tests cover shared motion-policy timing/scale handling (including negative, non-finite and zero scale values) and finite carousel selection bounds.
- CI #1672 passed against the exact current feature-branch head before this documentation-only update: `55403d49ad113fcb010b9ee052bddf3167160b5a`.
- CI #1672 completed successfully for dependency vulnerability review, OSV dependency vulnerability scan, locked dependency verification, Android build, unit tests, Android lint, emulator instrumentation tests, and emulator install/launch.
- The dependency-review prerequisite job was skipped because the repository dependency-graph prerequisite is not enabled; the separate dependency vulnerability review and OSV scan both passed.
- This documentation update requires a new exact-head CI run. Physical-device acceptance remains pending.

### Known limitations and remaining work
- M05: large-list performance, scroll continuity and device validation remain outstanding.
- M06: validate list/grid switching with large libraries and preserve reasonable scroll continuity.
- M16: the existing File Toolkit is an Android Compose `AlertDialog`, not an in-layout panel. Retain the existing dialog interaction rather than replacing its structure solely to add a custom transition.
- M19: the screen has preview and annotation sections but no independently toggled tool-panel state. Its existing note-preview overlay is animated. Do not invent new panel state to claim the placement complete.
- M25: the current `DocsTutorialScreen` renders six static `TutorialStep` cards in a `LazyColumn`. It has no current-step state, next/previous control, or step-selection interaction. The shared destination-entry transition applies when the tutorial opens, but a per-step transition cannot be implemented without changing the tutorial interaction model. That product/design change is not included in this motion-only scope.
- M27: the generic document export tool uses shared animated status feedback for real busy/result states; other tools retain their existing screen-specific transitions.
- Review TalkBack announcements, keyboard/focus navigation, large fonts, portrait/landscape and reduced-motion behaviour on physical devices.
- Validate M01/M02 carousel gestures and boundaries, M05/M06 large lists, camera capture, editor workflows, signature drawing, PDF viewing, conversion, backup/restore, SAF provider navigation, background/resume and large documents on Galaxy A07 and Galaxy A33.
- Android's system SAF picker is system-owned and cannot be animated internally by FORMA.
- Do not mark a placement complete based only on a shared destination transition where the approved placement calls for an internal state transition.


### Global workspace navigation reduced-motion consistency follow-up

- The primary workspace bottom bar visibility transition, HOME/FILES search-clear icon transition, and primary-to-Scan Studio bottom-bar content transition now consume the root shared motion policy.
- When platform motion is disabled, these navigation elements settle immediately with no slide, fade or scale. Keyboard-driven bottom-bar visibility remains immediate as before.
- Standard and short transition timings now use the shared policy tokens rather than local numeric timings.
- Navigation destinations and selected state are unchanged; no tab routing or workspace behaviour was altered.


### Motion-policy regression hardening batch

- Expanded policy tests to exercise zero, negative, NaN, positive infinity and negative infinity independently against each of the three Android animation-scale inputs.
- Added positive finite scale coverage for each input, including fractional and greater-than-one values.
- These are deterministic JVM unit tests for the pure policy function; they do not replace physical-device reduced-motion, TalkBack, focus, gesture or visual validation.
- Carousel selection remains covered by finite-boundary, stable-identity and removed-item tests. The custom swipe interaction and card semantics still require TalkBack/focus and nested-scroll validation on physical devices; no unverified accessibility claim is made.


### Carousel accessibility and finite navigation follow-up

- M01/M02 carousels now expose collection position metadata for the visible cards and a selected-item position description on the carousel container.
- TalkBack-compatible custom actions provide bounded Previous item / Next item navigation. Actions are omitted at the finite boundaries; no wraparound is introduced. Card activation remains unchanged.
- Accessibility navigation uses the same bounded selected index as touch navigation. Tests cover first/last/single-item boundaries, invalid indices and empty collections.
- This adds semantic metadata and explicit accessibility actions; it does not claim physical TalkBack, keyboard/focus, nested-scroll or visual acceptance. Those remain in the consolidated Galaxy A07/A33 device batch.


### Presentation preview reduced-motion consistency follow-up

- The M14 Slides preview's selected-slide content transition and preview-card size transition now use the shared root motion policy and shared timing tokens.
- The static PDF export preview's entrance and size transition also use the shared policy. When motion is disabled, these previews render and update immediately without fade, scale or size animation.
- Slide text, selection, editing, export behaviour and operation state are unchanged. Animation completion is not used to trigger or confirm any business operation.
- This source and documentation batch requires exact-head CI; no build/test result is claimed until that run completes.


### Presentation preview reduced-motion consistency — verified

- Exact-head Android CI run #1681 passed against commit `6a04a99fef6a63f1b623371c696201b911c88128`.
- The M14 selected-slide preview content and preview-card size transitions, plus the static PDF export preview entrance and size transitions, are gated by the shared motion policy and shared duration tokens.
- Reduced-motion updates are immediate. Slide selection, editing and PDF export operations are unchanged and do not depend on animation completion.
- This is automated verification only. Physical visual, accessibility and performance acceptance on Galaxy A07 and Galaxy A33 remains outstanding.


### Galaxy A07 physical-device findings — first partial pass

- **Device:** Samsung Galaxy A07.
- **Checklist:** 35 of 48 checks completed. Study Studio checks 4.1–4.4 remain pending; Backup/Restore and the other M20/M22–M27 checks remain pending; landscape remains pending.
- **Passed areas:** general navigation and motion, Discover and Sheets carousel interaction/boundaries, Files collection browsing and list/grid switching, Scan Studio and camera capture/processing, document/editor workflows M13–M19, TalkBack and large-font checks, disabled Android animation-scale behaviour, portrait, background/resume and rapid navigation.
- **Observed defect — Files Grid Mode:** filenames/actions compete for width in the two-column cards, making file names appear narrow/vertically wrapped. A grid-specific compact card layout now gives the filename the available horizontal width and moves secondary actions into an overflow menu. This correction is committed but requires a fresh CI run and A07 retest.
- **Observed defect — Study Studio:** the learning-method overview and selector used two-column layouts that compress labels/descriptions on a compact screen. The overview cards and method selector now use full-width rows, and the header text receives explicit flexible width and bounded overflow handling. This correction is committed but requires a fresh CI run and A07 retest.
- **Outstanding device acceptance:** rerun the two corrected layouts on A07, complete Study Studio method/reveal tests, complete M20/M22–M27, and test landscape. Galaxy A33 has not yet been tested.
- **Storage preference request:** a first-run default-directory prompt is a separate product change and is not included in this motion PR. It requires a defined SAF grant/revocation, default-output behaviour, and fallback policy before implementation.


### Galaxy A07 compact-layout correction refinement

- The Study Learning Workspace focus-duration choices were also arranged as four unweighted chips in one horizontal row. They now render as two bounded rows of two equally weighted choices, preventing the final options from being pushed beyond a narrow viewport.
- This supplements the full-width learning-method selector and six full-width learning-method overview cards, plus the flexible Study Studio header.
- The Files grid-specific overflow menu preserves Open, Share, Star/Unstar, Organize (when collections are available), and Remove actions while giving the filename a wider horizontal text region.
- These changes are code corrections based on the A07 observation; they are not yet physically revalidated.
