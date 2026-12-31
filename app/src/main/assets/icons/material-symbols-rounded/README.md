# FORMA icon assets

FORMA uses Google's Material Symbols Rounded 24 px SVG assets for interface icons.

- Upstream: https://github.com/google/material-design-icons
- Upstream browser: https://fonts.google.com/icons
- Style: Material Symbols Rounded, 24 px, outlined (unfilled)
- Licence: Apache License 2.0
- Source path pattern: `symbols/web/<icon>/materialsymbolsrounded/<icon>_24px.svg`

These are bundled local SVG files. They are not fetched at runtime and do not use an icon font or remote service. Keep the upstream SVG viewBox and path data intact when updating an icon. FORMA applies tint at render time.

The SVG assets are copyrighted by their respective contributors and redistributed under Apache-2.0. See `LICENSE` in this directory for the upstream licence text.

## Icon mapping

| UI meaning | Asset |
| --- | --- |
| Home | home.svg |
| Files | folder_open.svg |
| Scan | document_scanner.svg |
| Discover | explore.svg |
| Settings | settings.svg |
| Search | search.svg |
| Edit PDF / annotation | edit_document.svg |
| Convert | swap_horiz.svg |
| Create / New document | add.svg |
| PDF | picture_as_pdf.svg |
| Document / recent file | description.svg |
| Slides | slideshow.svg |
| Import / browse | upload_file.svg |
| Share | send.svg |
| PDF signature | signature.svg |
| Draw | draw.svg |
| Add to Starred | star_outline.svg |
| Remove from Starred | star.svg |


The two Star assets are small FORMA-authored SVG variants used for the local Starred control; they are not copied from the upstream Material Symbols collection.
