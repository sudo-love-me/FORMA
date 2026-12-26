# FORMA brand and launch-animation acceptance

## Visual identity

- The canonical lockup uses a standalone angular silver F; do not add a shield or enclosing badge.
- The scorpion is predominantly black chrome with selective metallic crimson armor highlights.
- The wordmark is metallic silver and the underline is deep crimson.
- The Android adaptive launcher icon must use the same black/red/silver palette and remain legible at small launcher sizes.

## Launch sequence

Target duration: approximately 5.6 seconds.

1. The standalone silver F settles from above.
2. The scorpion enters from the left and walks toward the center.
3. The letters F, O, R, M and A are revealed individually only after the scorpion passes each letter's position. No unrevealed letter may appear ahead of the scorpion.
4. The scorpion resolves into a smaller center emblem.
5. The crimson underline draws from left to right.
6. The app workspace appears immediately after the animation.

## Accessibility and resilience

- Tapping the launch surface skips the animation and opens the workspace.
- A system animator duration scale of zero skips the animation.
- The animation uses only bundled drawing primitives and must work offline.
- No animation should block access to the workspace indefinitely.
- Verify portrait layout and short/tall display sizes; keep the wordmark and scorpion within safe visible bounds.

## Required verification before merge

- Android CI: Gradle dependency verification, debug build, unit tests and lint.
- Emulator smoke test: install, launch, and check for fatal exceptions.
- Manual visual inspection: scorpion travel direction, exact reveal order, center resolution, underline, skip behavior and reduced-motion behavior.
- Physical-device testing on Samsung Galaxy A33 and Samsung Galaxy A07, including first launch, subsequent launch, rotation/recreation if supported, and rapid tap-to-skip.
- Do not merge until CI is green and both physical-device checks are recorded.
