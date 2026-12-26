# FORMA single-letter brand and launch acceptance

## Visual identity

- The complete app identity is a single geometric, metallic-silver capital F.
- Do not include a scorpion, spider, mascot, wordmark, underline, shield, or enclosing badge.
- Use a restrained black background and subtle crimson edge accent.
- The same F silhouette must be used in the in-app brand panel, Android adaptive launcher icon, and launch intro.
- Keep the F bold, legible, and centered at small launcher sizes.

## Launch experience

- Use a short, elegant vector-only reveal of the single F (approximately 1.25 seconds).
- The F fades/scales into place with a restrained metallic sheen; no extra symbols or text.
- Tap-to-skip opens the workspace immediately.
- A system animator duration scale of zero skips the intro.
- The workspace must appear automatically after the short intro; never wait indefinitely.

## Accessibility and resilience

- Use bundled vector/drawing primitives; no video, network request, or large raster animation.
- Verify portrait layout and short/tall display sizes.
- Keep the monogram centered and within safe visible bounds.

## Required verification before merge

- Android CI: Gradle dependency verification, debug build, unit tests and lint.
- Emulator smoke test: install, launch, and check for fatal exceptions.
- Manual visual inspection: F silhouette, metallic finish, centering, skip behavior and reduced-motion behavior.
- Physical-device testing on Samsung Galaxy A33 and Samsung Galaxy A07.
- Do not merge until CI is green and both physical-device checks are recorded.
