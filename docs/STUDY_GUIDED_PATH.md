# Study Studio — Guided Learning Path

## Purpose
The Guided Study Path connects existing Study Studio tools into a deliberate learning cycle. It is an orchestration layer over existing capabilities, not a new learning engine or service.

## Six stages
1. **Prepare** — review the study set's notes and flashcards; use Concept Map to organise key relationships.
2. **Learn** — use the existing Focus Timer for a dedicated 25- or 45-minute block.
3. **Recall** — use Blank Page to retrieve information before revealing reference notes.
4. **Practise** — complete the existing timed written-response practice test and self-assess.
5. **Reflect** — explain a difficult concept in the Feynman editor and compare it with saved notes.
6. **Retain** — complete due flashcard reviews; self-assessment updates the existing five-box Leitner schedule.

## Visibility and entry points
- The Study Studio landing screen displays the six-stage overview before the study-set library, including when the library is empty.
- The learner selects an existing study set below the overview to enter its interactive guided path.
- Inside a selected set, the interactive progress card is placed immediately below the set title and before the notes and flashcard editing controls.
- The overview is informational; it does not create a study set or mark stages complete.

## Interaction and state
- The current stage and completed-stage count are shown in a six-step progress card.
- Learners explicitly confirm completion; opening a tool does not silently mark a stage complete.
- Each stage offers a direct action into the existing study method.
- Existing individual method selectors remain available; the guided path does not lock the learner into a linear sequence.
- Guided-path progress is in-memory for the selected study-set session. It resets when the learner leaves that study set or closes Study Studio.

## Security and scope
- No new persistence format, database, permission, network request, account, upload, AI generation, or external dependency is introduced.
- Existing study material and learning progress continue to use the encrypted local StudySetStore.
- The guided path stores only a bounded in-memory integer stage count.
- No written answer is graded automatically; practice outcomes remain learner-assessed.
- The path makes no guarantee of learning outcomes.

## Verification
StudyStudioCodecTest covers stage ordering, step progression, completion idempotency, progress fraction, and invalid progress bounds. Android CI and physical-device acceptance are tracked in the PR verification record.
