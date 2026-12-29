# FORMA Local AI Android Prototype

Standalone Android application, separate from production FORMA.

- Prototype minimum API 33; production FORMA remains API 26.
- Uses Android Storage Access Framework for explicit local GGUF selection.
- Streams into app-private storage with a bounded importer and SHA-256 content addressing.
- Inspects bounded GGUF header and metadata only.
- No native loading, inference, network access, bundled weights or production document integration.
- Valid imports remain in app-private storage; an in-app removal control is not implemented yet.
