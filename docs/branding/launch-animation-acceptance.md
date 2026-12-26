# FORMA brand artwork and launch acceptance

## Brand assets
- App logo: use the supplied 1024 × 1024 black-background scorpion artwork as the canonical app-logo artwork.
- Banner: use the supplied 1024 × 500 artwork for the Home brand banner.
- Launcher icon: use an Android-native vector adaptation of the scorpion/F identity on a black adaptive-icon background.
- Preserve the black-red metallic scorpion finish, silver F, and silver FORMA wordmark. Do not substitute the rejected single-F-only identity.

## Launch animation
- Use the supplied FORMA Launch Animation choreography: silver F drops into place; the black-red metallic scorpion walks left-to-right and reveals FORMA behind it; the red underline/glow completes the lockup.
- Keep the animation bundled and offline. No video download or remote requests.
- First launch: play the complete 5.6-second sequence. Persist completion so later launches use a 1.5-second accelerated version. The entire launch screen is tappable to open FORMA immediately; do not display a Skip button. Guard completion so repeated taps and animation callbacks transition only once. Keep a bounded fallback timeout.
- Respect system reduced motion / disabled animations by skipping directly to the workspace.

## Android integration
- The launch page is a bundled, trusted asset. Disable network loads, DOM storage, content access, and JavaScript access to external windows.
- Destroy the WebView when the launch screen exits.
- App logo and banner render from local SVG assets without network access.
- Keep the Android adaptive icon native and legible at small sizes.

## Required verification before merge
- Android CI: dependency verification, debug build, unit tests and lint.
- Emulator smoke test: install, launch, ensure the animation completes or can be skipped, and check for fatal exceptions.
- Manual visual inspection: app icon, Home banner, animation sequence, skip behavior and reduced-motion behavior.
- Physical-device testing on Samsung Galaxy A33 and Samsung Galaxy A07.
- Do not merge until CI is green and both physical-device checks are recorded.
