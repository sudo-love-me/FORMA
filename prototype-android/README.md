# FORMA Local AI Android Prototype

Isolated Android API 33+ app. Production FORMA remains minSdk 26 and has no dependency on this module.

- Explicit Storage Access Framework model selection; bounded streaming to app-private storage with SHA-256 content addressing and same-directory no-replace publication.
- Bounded GGUF metadata inspection before native load.
- llama.cpp pinned to `3234c400b5191de9bab75da54f77ef7c700f6f34`; GGML sources are included in the same pinned repository tree.
- NDK 29.0.13113456, CMake 3.31.6; CPU-only native build for arm64-v8a and x86_64.
- Context 384, batch/ubatch 16, two threads, prompt <=8 KiB/256 tokens, output <=128 tokens/16 KiB, model file <=1.5 GB.
- Kotlin StateFlow/Flow adapter; serialized native work, native cancellation callback, bounded response buffering and Qwen3 reasoning suppression.
- Model loading displays an indeterminate horizontal progress indicator and a monotonic elapsed-time counter; the timer stops on success, failure or cancellation. No percentage is shown because the current native progress callback is not yet bridged to UI progress updates.
- Applies the model-declared chat template with a bounded assistant-generation prefix, parses its control tokens, and avoids duplicate BOS/EOS insertion; Qwen3 uses `/no_think` and its internal reasoning is removed before display.
- Single-file GGUF only; metadata declaring `split.count` or `split.no` is rejected before native loading.
- Uses llama.cpp extended batch/process APIs instead of deprecated legacy batch/decode APIs.
- No model weights, network permission, downloads, cloud fallback, telemetry, or production document integration.
- The memory preflight is advisory; it is not a hard memory limit.
- Android CI performs a real offline inference smoke with a SHA-256-pinned Apache-2.0 Qwen3 0.6B Q4_K_M test artifact; the model is CI-only and is not packaged or downloaded by the app.
- Actual model inference and performance measurements on target devices remain required before runtime selection or production use.

## CI verification

Android CI run [#1471](https://github.com/sudo-love-me/FORMA/actions/runs/52543157100) passed on exact PR head `43907edb26b74b9dd7308d9865fb843bb71f5c7a`. It built and linted the modules, ran unit and instrumentation tests, installed/launched FORMA on an x86_64 emulator, and completed a real offline llama.cpp inference smoke using the CI-only SHA-256-pinned Qwen3 fixture. Dependency vulnerability review and OSV scanning also passed.

The dependency-review prerequisite job was skipped by configured event conditions; it is not counted as a pass. The other two dependency review/scanning jobs passed.

This is emulator evidence, not physical-device acceptance or a production model/runtime approval. Physical testing on the exact A33/A07 variants is still required. The partial A07 inventory and model shortlist are recorded in `docs/23-llama-android-prototype-audit.md` and `docs/24-local-ai-model-shortlist-and-device-evaluation.md`.
