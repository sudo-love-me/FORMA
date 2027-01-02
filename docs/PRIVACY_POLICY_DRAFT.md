# FORMA Android privacy policy — internal draft

**Document status:** Draft for founder/legal review. **Not approved, published, hosted or suitable for store submission.**  
**Applies to:** Regular FORMA Android application only. The separate FORMA Local AI Prototype is an experimental app and is not covered by this draft.  
**Effective date:** [insert date]  
**Developer / data controller:** [insert legal developer name or responsible individual]  
**Privacy contact:** [insert monitored privacy contact email]  
**Public policy URL:** [insert permanent HTTPS URL]

## 1. Scope and product behavior

FORMA is an Android-first, local-first productivity application. The current regular app build does not request Android's INTERNET permission and does not include an account service, FORMA-operated cloud document processing, advertising service or remote AI generation. This statement describes the current build only and must be rechecked against the exact production artifact and dependency inventory before publication.

## 2. Information the app may access

Depending on the features the user chooses and the Android permissions or document grants they provide, FORMA may access:

- **Documents and files:** content and metadata for documents the user selects through Android's Storage Access Framework (SAF). The optional Device Storage browser can access shared storage only after the user grants Android's special All files access permission.
- **Media:** images and videos shown in the custom Gallery when the user grants the relevant Android media permission. The app queries local Android MediaStore records for this purpose.
- **Camera:** camera input only when the user initiates a Scan workflow and grants camera permission.
- **App-managed content:** recent-document references and metadata, local drafts, Study content and app preferences needed to provide the selected workflows.
- **External handoff content:** a query the user explicitly chooses to hand to an external search/browser app, or a document the user explicitly chooses to share/open with another app.

The app does not need broad storage access for its scoped SAF document picker and Library import destination-copy flow.

## 3. How information is used

The app uses accessed files and data to provide local document viewing, editing, conversion, export, scanning, file navigation, signature, Study and recovery workflows. In the current regular app build, these operations are performed on the device. The app does not upload document contents, filenames, prompts or extracted text to a FORMA-operated server.

The regular app's AI Home is a pilot shell with generation disabled. The separate local-inference prototype is not integrated into the regular app and is not a production AI service.

## 4. External apps and storage providers

FORMA may open Android's system Sharesheet, an installed document viewer/editor, a browser or another app after the user initiates the relevant action. If the user selects a recipient, that app receives the content or URI permission needed for the chosen action and handles it under its own privacy policy.

A document provider selected by the user may be local or cloud-backed. The provider may synchronize, transmit or retain the selected document under its own account, network and retention policies. FORMA does not control those external practices.

Research Online and external search handoffs require a user-initiated action and disclosure. The chosen external search/browser provider may receive the query. This is not a FORMA-operated in-app network request.

## 5. Storage and security

Certain app-managed sensitive metadata and drafts are encrypted using Android Keystore-backed key material where implemented. This does not mean every user document is encrypted by FORMA. Files saved to a user-selected storage provider remain subject to that provider's storage, account and synchronization controls.

FORMA's current diagnostics are intended to use non-PII operation labels and exception classes. The exact release build must be reviewed to confirm no filenames, document contents, full URIs, credentials or other unnecessary personal information are logged.

## 6. Data retention and deletion

Recent-file references, app-managed drafts and other local app data remain on the device until the user removes them, clears app data or uninstalls the app, subject to each feature's documented behavior. Removing a recent-file reference does not delete the underlying document. Uninstalling FORMA does not delete documents stored in shared storage or external providers.

FORMA does not claim secure deletion from flash storage, backups, provider caches or external synchronization systems. Users should delete copies from the relevant storage provider or recipient app if they want those copies removed.

## 7. Permissions and user control

Android permissions and SAF document grants are requested only when the user invokes a feature that needs them. The user may deny or revoke optional permissions. Some features will be unavailable without their required permission; other scoped file workflows may remain available through SAF.

## 8. Children and intended audience

[Complete after the founder approves the target audience and age classification. Do not make an age or child-directed-service claim in the published policy until reviewed.]

## 9. Changes to this policy

This policy must be updated whenever a release adds accounts, analytics, advertising, network access, cloud processing, new data collection, new permissions or material changes to retention/sharing behavior. The published policy must identify its effective date and provide the privacy contact above.

## 10. Contact and legal review

For privacy questions or requests, contact: **[privacy contact email]**.

This draft is an engineering description, not legal advice. Before publication, the responsible developer must verify every statement against the final release artifact, complete applicable platform declarations, provide a monitored contact address and obtain any legal review appropriate to the distribution channel.


## App-private data recovery disclosure — draft addition

The regular Android application manifest disables Android Auto Backup. FORMA does not promise that app-private drafts, recent-file metadata, collections or preferences will be restored after uninstall, device loss or app-data clearing. Documents saved to a user-selected storage location remain subject to that storage provider and device. Users should save important work to a location they control and maintain separate backups. FORMA does not claim secure deletion of files held by Android storage providers. This wording remains a draft and requires founder approval before publication.
