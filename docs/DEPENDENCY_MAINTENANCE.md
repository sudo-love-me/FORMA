# Gradle Dependency Maintenance

**Applies to:** FORMA Android project  
**Current CI policy:** Dependency locking and SHA-256 verification are enforced in CI; CI does not generate or push dependency metadata.

## When to update dependency metadata

Update dependency lock and verification metadata only when intentionally adding, removing or upgrading a dependency, or when the build requires a reviewed metadata refresh.

Do not run metadata generation as an automatic step in CI. CI must verify the metadata committed to the pull request, not silently generate trust records for whatever artifacts happened to resolve during that run.

## Contributor procedure

1. Make the dependency change in a dedicated feature branch.
2. Confirm the dependency's official group, artifact, version, repository and upstream release source. Prefer official Google Maven, Maven Central or Gradle Plugin Portal coordinates as appropriate.
3. Review the dependency's maintenance status, licence, transitive dependencies, Android compatibility and known security advisories.
4. Run the project build and tests while generating updated lock and verification metadata:

   ```bash
   ./gradlew --no-daemon --write-locks --write-verification-metadata sha256 assembleDebug testDebugUnitTest
   ```

5. Inspect every changed line in `app/gradle.lockfile` and `gradle/verification-metadata.xml`. Confirm that only expected dependency coordinates, versions and artifact hashes changed.
6. Do not accept a new checksum merely because Gradle generated it. Check the artifact source and expected version against the dependency's official release information. Where upstream publishes signatures or checksums, verify them independently before accepting the new metadata.
7. Run the strict verification command used by CI:

   ```bash
   ./gradlew --no-daemon --dependency-verification strict assembleDebug testDebugUnitTest lintDebug
   ```

8. Include the dependency rationale, licence, source, version, metadata changes and verification evidence in the pull request.

## Security properties and limitations

- Dependency locking records the selected versions for locked configurations; it does not prove that a dependency is safe.
- SHA-256 verification detects artifact changes after a trusted checksum has been committed. It does not independently authenticate the publisher or prove that the first downloaded artifact was benign.
- Gradle verification metadata currently has `verify-signatures=false`. Do not describe checksum verification as signature verification.
- A contributor must not add broad trusted-artifact regular expressions or disable strict verification to make CI pass.
- Review plugin and buildscript dependencies as well as application runtime dependencies.
- Never place repository credentials, personal access tokens or other secrets in Gradle files, command-line arguments, build logs or metadata.
- CI runs with read-only repository permissions and does not push dependency changes to `main`.

## CI action pin maintenance

Third-party GitHub Actions in `.github/workflows/android-ci.yml` are pinned to full commit SHAs. When updating an action:
- Confirm the new SHA from the action's official GitHub repository and intended release tag.
- Review the release notes and source changes.
- Update the SHA and retain a human-readable version comment.
- Run the workflow and review the resulting build/test evidence.


## Generated dependency inventory

Android CI now runs tools/generate_dependency_inventory.py after Gradle dependency resolution. It reads the committed app, prototype and buildscript lockfiles plus POM/archive metadata already present in the Gradle cache. It emits a CycloneDX 1.6 component inventory and a Markdown license-review report as the forma-dependency-inventory workflow artifact.

The generator uses only the Python standard library, performs no network requests, and does not infer a license from a Maven coordinate. POM-declared licenses are recorded verbatim; artifact-only license files and missing metadata are explicitly marked for manual review. The inventory does not encode dependency relationships, Android SDK/NDK contents or bundled assets as SBOM components. Bundled font/icon and prototype notices remain in docs/THIRD_PARTY_NOTICES.md. A generated report is evidence for review, not legal certification.
