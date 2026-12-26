# FORMA brand artwork and launch acceptance

## Brand assets
- App logo: use the supplied 1024 × 1024 black-background scorpion artwork as the canonical app-logo artwork.
- Banner: use the supplied 1024 × 500 artwork for the Home brand banner.
- Launcher icon: use an Android-native vector adaptation of the scorpion/F identity on a black adaptive-icon background.
- Preserve the black-red metallic scorpion finish, silver F, and silver FORMA wordmark. Do not substitute the rejected single-F-only identity.

## Launch animation
- Implement the supplied FORMA choreography with native Jetpack Compose drawing and animation: silver F drops into place; the black-red metallic scorpion walks left-to-right and reveals FORMA behind it; the red underline/glow completes the lockup.
- Keep all launch artwork bundled and offline. No WebView, HTML, JavaScript, video download, or remote requests.
- First launch: play the complete 5.6-second sequence. Persist completion so later launches use a 1.5-second accelerated version. The entire launch screen is tappable to open FORMA immediately; do not display a Skip button. Guard completion so repeated taps and animation completion transition only once.
- Respect the Android system animation scale by skipping directly to the workspace when animations are disabled.

## Android integration
- Render the launch sequence directly in a Compose Canvas, with a single normalized timeline controlling all animation phases.
- Keep the app logo and banner bundled locally; do not change the approved banner artwork.
- Keep the Android adaptive icon native and legible at small sizes.

## Required verification before merge
- Android CI: dependency verification, debug build, unit tests and lint.
- Emulator smoke test: install, launch, ensure the animation completes or can be skipped, and check for fatal exceptions.
- Manual visual inspection: app icon, Home banner, animation sequence, skip behavior and reduced-motion behavior.
- Physical-device testing on Samsung Galaxy A33 and Samsung Galaxy A07.
- Do not merge until CI is green and both physical-device checks are recorded.
