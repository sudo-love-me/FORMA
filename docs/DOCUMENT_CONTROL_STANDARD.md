# FORMA Document Control and Timestamp Standard

**Document ID:** FORMA-GOV-DOCCTRL-001  
**Version:** 1.0  
**Created:** 2027-01-02T20:31:00+08:00 (Asia/Manila)  
**Last modified:** 2027-01-02T20:31:00+08:00 (Asia/Manila)  
**Status:** Engineering documentation-control requirement  
**Applies to:** All maintained FORMA notes, documents, records, source files, configuration, test evidence, generated artifacts and release files.

## 1. Mandatory document metadata

Every maintained human-readable note or document must display, at minimum:

- **Created:** original creation date and time in ISO 8601 format, including UTC offset and named time zone.
- **Last modified:** date and time of the latest substantive modification, in the same format.
- **Modification log:** append-only dated entries that state what changed and, when useful, why. Record the author or responsible automation where known.
- **Document identity:** stable document ID where the artifact is a controlled project record, plus a version or revision identifier where applicable.
- **Status/authority:** distinguish draft, proposed, approved, superseded and current records. Never imply founder approval from an engineering edit.

Use the format `YYYY-MM-DDTHH:mm:ss+08:00 (Asia/Manila)` for Philippine-local timestamps, or the applicable IANA time zone and UTC offset for another location. Store timestamps with seconds. Do not use ambiguous values such as “today”, “yesterday”, or date-only values for modification events.

## 2. Creation-date integrity

- Preserve the actual original creation timestamp when it is known from reliable document metadata or repository history.
- Do not substitute a preparation date, approval date, import date or last-modified date for the creation date.
- If the original creation timestamp cannot be established, write **Unknown — original timestamp not recoverable from available evidence**. Do not invent or backdate it.
- When an existing record is first brought under this standard, record the date of standard adoption separately from the original creation date.

## 3. Modification-log rules

- Keep a chronological, append-only log. Add a new entry for each substantive content or status change; do not rewrite history to make a document appear continuously current.
- Each entry includes timestamp, change summary, and author/automation identity when known. Link the relevant commit, PR, issue, test run or decision record where applicable.
- A status-only update is still a modification and must be logged.
- Correcting a prior log entry requires a new correction entry; retain the original entry unless it contains sensitive information or a demonstrable factual error that must be corrected.
- For large coordinated batches, a single entry may identify all affected files and link the commit that contains the batch.

## 4. Source code, configuration and binary artifacts

- Do not add repetitive hand-maintained timestamps to every Kotlin, Java, XML, Gradle or other source file. Git commit author/committer timestamps and immutable commit SHAs are the authoritative per-file creation/modification history for tracked source and configuration files. Document the policy here and link the relevant commit in change records.
- Where a source file already has a meaningful file header or generated-file metadata block, keep it consistent; never insert volatile build-time timestamps into source code.
- Binary/generated deliverables must carry timestamp and provenance metadata in an adjacent manifest or release record: creation/build time, source commit SHA, workflow/run ID, artifact digest, tool/version and subsequent replacement/supersession history.
- User documents created or edited by FORMA must use document-native metadata when supported. Do not alter user content solely to inject metadata if doing so could corrupt, invalidate or change the file format; record metadata in the associated Library/sidecar record instead.

## 5. Scope and rollout

- This standard applies to new and existing maintained notes and files, including README files, architecture/security/ADR documents, release plans, checklists, task registers, test plans, verification logs, status reports, Notion pages and project decision notes.
- Existing documents must be brought into compliance as they are next substantively edited. For critical release-control records, apply the metadata immediately.
- Notion's native Created time and Last edited time are useful system metadata, but a modification log must still be maintained in the page for material changes.
- Do not claim complete rollout until the maintained-document inventory has been audited and each item is either compliant or explicitly recorded as an exception.

## 6. Initial modification log

| Timestamp | Change | Author |
|---|---|---|
| 2027-01-02T20:31:00+08:00 (Asia/Manila) | Established mandatory creation/last-modified timestamps and append-only modification logs; defined evidence-based handling of unknown creation dates and Git provenance for source/configuration files. | FORMA engineering assistant |

## 7. Review and compliance

During document review, verify that timestamps are timezone-aware, creation dates are evidence-backed, the latest modification matches the actual edit, and the log preserves prior history. A missing or unverifiable timestamp is a documentation-control defect, not a reason to fabricate a value.
