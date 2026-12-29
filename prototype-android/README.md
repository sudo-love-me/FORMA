# FORMA Local AI Android Prototype

Isolated Android API 33+ app. Production FORMA remains minSdk 26 and has no dependency on this module.

- Explicit Storage Access Framework model selection; bounded streaming to app-private storage.
- Bounded GGUF metadata inspection before native load.
- llama.cpp pinned to `3234c400b5191de9bab75da54f77ef7c700f6f34`; GGML sources are included in the same pinned repository tree.
- NDK 29.0.13113456, CMake 3.31.6; CPU-only native build for arm64-v8a and x86_64.
- Context 512, batch/ubatch 32, two threads, prompt <=8 KiB/384 tokens, output <=128 tokens/16 KiB, model file <=1.5 GB.
- Kotlin StateFlow/Flow adapter; serialized native work and native cancellation callback.
- Applies the model-declared chat template with a bounded assistant-generation prefix, parses its control tokens, and avoids duplicate BOS/EOS insertion; raw prompt is used only when the model has no template.
- Single-file GGUF only; metadata declaring `split.count` or `split.no` is rejected before native loading.
- Uses llama.cpp extended batch/process APIs instead of deprecated legacy batch/decode APIs.
- No model weights, network permission, downloads, cloud fallback, telemetry, or production document integration.
- The memory preflight is advisory; it is not a hard memory limit.
- Android CI performs a real offline inference smoke with a SHA-256-pinned Apache-2.0 Qwen3 0.6B Q4_K_M test artifact; the model is CI-only and is not packaged or downloaded by the app.
- Actual model inference and performance measurements on target devices remain required before runtime selection or production use.

## CI verification

Android CI run [#1470](https://github.com/sudo-love-me/FORMA/actions/runs/52540675362) passed on commit `89a893650d4a2dd6ea35cc4f03829a7d31433f0f`. It built and linted the modules, ran unit and instrumentation tests, installed/launched FORMA on an x86_64 emulator, and completed a real offline llama.cpp inference smoke using the CI-only SHA-256-pinned Qwen3 fixture described in the audit document. Dependency vulnerability review and OSV scanning also passed.

This is emulator evidence, not physical-device acceptance or a production model/runtime approval. Physical testing on the exact A33/A07 variants is still required.
