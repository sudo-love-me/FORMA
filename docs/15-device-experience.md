# FORMA device experience specification

**Status:** Proposed design baseline  
**Platform sequence:** Android first, Windows second, Linux third

## Design objective

FORMA should feel native and focused on every supported device. It must not simply stretch a phone screen onto a tablet or compress a desktop editor into a phone.

## Phone experience

- Prioritise the active document and its most common actions.
- Use compact navigation and contextual toolbars.
- Keep secondary and advanced controls discoverable without permanently consuming document space.
- Support portrait and landscape layouts.
- Make file opening, saving, sharing, and recovery easy to reach.
- Keep touch targets comfortable and support system text scaling.
- Avoid dense multi-pane layouts as the default.

## Tablet and foldable experience

- Use available width for persistent navigation and contextual panels when useful.
- Support two-pane workspace/file browsing and document editing where the task benefits.
- Adapt to fold posture and window size changes.
- Support keyboard, stylus, pointer, drag-and-drop, and split-screen where platform APIs permit.
- Allow panels to collapse and restore without losing document state.

## Desktop experience

- Use a persistent navigation/sidebar, central content area, and optional inspector/tool panels.
- Support keyboard-first operation, shortcuts, menus, pointer precision, window resizing, and multi-window workflows.
- Use native file dialogs and platform conventions where appropriate.
- Avoid assuming Android storage or lifecycle patterns apply unchanged to desktop.
- Treat Windows and Linux packaging, update mechanisms, and accessibility as separate platform work.

## Shared design principles

1. Content-first layouts.
2. Progressive disclosure for advanced tools.
3. Consistent terminology and interaction patterns.
4. Clear focus, selection, and editing states.
5. Undo/redo and confirmation for destructive operations.
6. Respect system theme, text scale, and accessibility preferences.
7. Do not rely on colour alone to convey state.
8. Preserve task state through rotation, resizing, and process recreation where feasible.

## Adaptive navigation direction

- Phone: bottom navigation for primary workspace destinations, with contextual document controls.
- Tablet: navigation rail or drawer depending on width and task.
- Desktop: persistent sidebar and menus.

These are starting patterns, not fixed pixel specifications. Breakpoints must be selected from content needs and tested on real devices.

## Verification matrix

At minimum, validate:
- Small phone, standard phone, large phone.
- Tablet portrait and landscape.
- Foldable or resizable window configuration where available.
- Keyboard and pointer input.
- Stylus interaction for features that claim stylus support.
- Large system font and screen reader.
- Light and dark themes.
- Split-screen and lifecycle recreation.

## Acceptance criteria

- No primary action is clipped or inaccessible at supported window sizes.
- Navigation and editing state survive ordinary resize and rotation events.
- Accessibility checks cover every major screen.
- Each module documents device-specific limitations.
- Desktop implementation is not declared complete based only on Android layout reuse.