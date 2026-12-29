# Study Studio — Offline Learning Workspace

**Status:** Expanded implementation scope for the existing founder-approved offline Study Studio. No approval for AI generation, cloud services, accounts or document ingestion is implied.

## Learning methods
- Active recall: prompts stay visible while learners attempt retrieval; answers are revealed only on request.
- Blank-page testing: learners write what they remember before comparing their response and saved notes in separate reference panels; the recall draft remains independent from due-review answer entry.
- Spaced repetition and Leitner scheduling: five boxes use intervals of 1, 2, 4, 9 and 14 days. Correct recall advances one box; a missed answer returns the card to Box 1. Due dates use local calendar epoch days.
- Interleaving: due review and practice sessions rotate cards across study sets.
- Practice tests: flashcard prompts become written-response questions; self-assessed outcomes update review scheduling. The 15-minute countdown uses a monotonic elapsed-realtime deadline, recalculates remaining time on pause or mode exit, and resumes from the preserved remainder.
- Feynman technique: save a plain-language explanation per study set for revision; the editor indicates whether the current draft matches the saved explanation and can reveal the study notes as a reference without overwriting the learner's explanation.
- Concept maps and flowcharts: author relationships as one directed edge per line using `Concept A -> Concept B`; a shared strict parser validates both saved relationships and preview rendering, so malformed multi-arrow lines are not shown as valid edges.
- Focus blocks: 25-minute and 45-minute focus sessions, 5-minute short breaks and 15-minute long breaks, with pause and reset controls. A monotonic elapsed-realtime deadline drives the countdown so delayed UI frames do not accumulate timer drift. Leaving Focus Timer pauses with the remaining time recalculated; after four completed focus blocks, the interface recommends a long break.
- Timed practice: written-response tests provide a 15-minute countdown, pause/resume and reset.

## Persistence and migration
- Learning progress, review dates, Feynman explanations and concept relationships are included in the encrypted study library.
- The versioned codec reads version 1 libraries with safe defaults (Box 1, immediately due, no review history) and writes version 2 on the next successful save.
- Existing AES-GCM Android Keystore encryption context remains unchanged; only ciphertext is stored.
- No plaintext fallback is permitted. Storage errors fail closed.

## Resource and input limits
- Existing set, card, note, prompt, answer and serialized-library limits remain enforced.
- Review counters are non-negative and validated against integer overflow.
- Leitner boxes are restricted to 1–5; review epoch days cannot be negative.
- Feynman explanations are limited to 5,000 characters.
- Concept maps are limited to 10,000 characters and 100 relationship lines; malformed directed edges are rejected.
- Practice queues remain bounded by the 1,000-card library cap.
- Focus and practice timer state is in-memory only and is not restored after process death or screen recreation.
- Removing a study set or flashcard rewrites the current encrypted library; it does not guarantee physical erasure of prior storage remnants, filesystem journal data or device backups. While the workspace remains composed, the timer uses Android's monotonic elapsed-realtime clock; leaving the Focus Timer mode pauses it and preserves the recalculated remaining time. Resetting or selecting another duration clears the previous deadline.

## UI and transitions
- Study methods are presented as labelled mode chips.
- Method content transitions use short fade and vertical-slide animations while Android animator/transition scales are enabled. A content observer tracks system scale changes; when animations are disabled, method and reference transitions use no-motion enter/exit behavior. The observer is removed with the composable lifecycle. Timer text exposes a descriptive remaining-time label to screen readers without announcing every tick as a live region.
- Review cards expose answers only after explicit learner action; review, blank-page and Feynman reference visibility are isolated by mode to prevent an answer revealed in one mode from leaking into another.
- Mixed sessions identify the source study set and current progress.
- Leitner box counts expose the current review distribution.
- Focus and practice timers use composition-bound coroutines to refresh monotonic deadlines; they do not claim process-death persistence or lifecycle-owner background suspension.

## Explicit exclusions
No AI generation, OCR, network calls, accounts, cloud sync, cloud processing, sharing, automatic document import, or claims of guaranteed learning outcomes. Concept maps are authored text relationships with a preview, not an automatic graph-layout editor.

## Verification
JVM tests cover v1-to-v2 migration, v2 round trips, Leitner intervals, missed-card reset, due-date filtering, mixed-set interleaving, invalid review state, strict concept-map parsing, and focus/practice timer deadline arithmetic, rounding, expiry, invalid clock values, invalid durations and overflow. Exact-head verification for the latest timer refinements is pending. Physical-device hardware-backed Keystore verification and Samsung UI acceptance remain required.
