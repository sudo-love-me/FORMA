# FORMA brand assets

These files are the canonical, editable vector sources for the FORMA identity.

- `forma-github-banner.svg` — 1600 × 500 horizontal banner, including the wordmark and rust underline.
- `forma-app-mark.svg` — 512 × 512 square mark for app-facing use. It omits the wordmark so the symbol remains legible at small sizes.

## Brand colours

- Near-black: `#0A0A0A`
- Rust: `#B5380C`
- White: `#FFFFFF`

## Use

Keep the SVG files as the source of truth. Export raster sizes only where a platform requires PNG or another raster format. Do not redraw the mark, substitute typography, or change the proportions without a reviewed brand change.

The GitHub banner SVG can be opened directly or exported to PNG for GitHub's repository social-preview setting. The app-mark SVG is the square symbol master; Android launcher/adaptive-icon packaging should be generated from this vector source as a separate platform integration step.

## Technical note

Both files use the standard SVG namespace `http://www.w3.org/2000/svg`. The original supplied namespace was corrected so SVG-aware tools can parse the files.
