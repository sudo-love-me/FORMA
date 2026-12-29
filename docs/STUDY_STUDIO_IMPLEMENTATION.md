# Study Studio — Initial Offline Implementation

**Status:** Founder-approved initial behavior for this implementation batch; not a new approved roadmap commitment or a production AI feature.

## Scope

- Create and delete named study sets.
- Write and save user-authored notes in a study set.
- Create, review, reveal, navigate and delete user-authored question/answer flashcards.
- Work without an account, network connection, cloud service or AI model.
- Preserve study sets between app launches using encrypted local storage.

## Security and data handling

- Study-set content is private user content.
- The app encrypts the serialized study library with AES-GCM using the existing non-exportable Android Keystore key helper and a purpose-specific authenticated-encryption context.
- Only ciphertext is written to SharedPreferences. If hardware-backed Keystore access, authentication, decryption or persistence fails, the feature fails closed and does not fall back to plaintext.
- Study text is held in Compose memory while the screen is open; it is not stored in ordinary saved-instance state or logged.
- Logs contain only operation names and exception class names, never study content.
- Input lengths, identifiers, set/card counts, serialized byte size, malformed UTF-8, malformed Base64 and trailing data are validated.

## Initial resource limits

- 50 study sets.
- 100 flashcards per set; 1,000 flashcards total.
- 80-character set titles.
- 10,000-character notes.
- 1,000-character flashcard prompts and 2,000-character answers.
- 1.5 MB serialized library.

## Explicit exclusions

No AI summaries, generated answers, OCR, exam-paper interpretation, network calls, accounts, synchronization, cloud processing, sharing, or automatic import from documents are included. Those require separate product, privacy, architecture and security review.

## Verification

StudyStudioCodecTest covers serialization round trips, exact field boundaries, maximum set/card counts, malformed identifiers and content, control characters, oversize input, malformed/truncated payloads and trailing bytes. Android Keystore persistence and physical-device behavior require device verification; an emulator pass does not establish hardware-backed Keystore availability on all target devices.

## Product boundary still unresolved

ID & Photo / ID & Receipts remain planned. The current product source does not define supported ID formats, photo dimensions, crop/print layouts, receipt data model, retention behavior or acceptance criteria. Do not mark that card available until those are approved and implemented.
