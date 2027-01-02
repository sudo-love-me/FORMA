# FORMA third-party notices and bundled asset licenses

FORMA is distributed under the Apache License 2.0; see the repository-root LICENSE.

## Bundled assets

- **Signature Studio fonts:** per-font names and license terms are recorded in [SIGNATURE_FONTS_LICENSES.md](../app/src/main/assets/licenses/SIGNATURE_FONTS_LICENSES.md). The corresponding font license files are retained with the assets.
- **Material Symbols Rounded:** the bundled icon font's Apache License 2.0 notice is retained at [LICENSE](../app/src/main/assets/icons/material-symbols-rounded/LICENSE).
- **Satisfy font:** the bundled font license is retained at [SATISFY-LICENSE.txt](../third_party/fonts/SATISFY-LICENSE.txt).
- **llama.cpp:** the MIT license file at [llama.cpp-LICENSE.txt](../prototype-android/src/main/assets/third_party/llama.cpp-LICENSE.txt) applies to the separate FORMA Local AI Prototype, not the regular FORMA application APK.

## Gradle dependencies

For each Android CI candidate, the workflow generates:
- forma-gradle-components.cdx.json — CycloneDX 1.6 component inventory from the committed Gradle lockfiles.
- forma-dependency-licenses.md — POM-declared license metadata and unresolved/artifact-only entries requiring manual review.

Both are published as the forma-dependency-inventory workflow artifact. The inventory separates regular app runtime dependencies from app test-only, prototype-only and build-tool components. It does not encode dependency relationships or bundled assets as SBOM components.

A POM declaration or embedded license filename is not a legal determination. The regular-app release-runtime scope was manually reviewed for candidate RC.1 in [DEPENDENCY_LICENSE_REVIEW.md](DEPENDENCY_LICENSE_REVIEW.md); unresolved/artifact-only optional and excluded entries remain listed in the generated report and must be revisited if their scope changes. Do not infer license terms from a group ID, artifact name or repository badge.
