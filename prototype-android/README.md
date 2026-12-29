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
