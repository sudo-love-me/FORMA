# FORMA interface review informed by Apple Human Interface Guidelines

**Review date:** 2026-12-25  
**Scope:** Transferable interaction and accessibility principles for the Android-first FORMA interface.  
**Source:** Apple's current Human Interface Guidelines at https://developer.apple.com/design/human-interface-guidelines/

This is a principles review, not a direction to copy iOS controls. Android system conventions remain authoritative on Android; FORMA should use platform-native navigation, dialogs, system bars, and accessibility APIs.

## Principles adopted

### Clear hierarchy and legibility
- Give each screen one clear primary task and make the current location obvious.
- Use a restrained type scale and readable weights; avoid squeezing important text into fixed-width horizontal rows.
- Let labels and descriptions wrap. Prefer vertical stacking or scrolling over clipping, truncating, or shrinking text to force a fit.
- Respect Android font scaling and test larger accessibility font settings, display scaling, portrait/landscape, and compact widths.
- Keep secondary status information visually subordinate without making it unreadable.

### Predictable navigation
- Back should return to the previous workspace state, not unexpectedly exit while a nested screen or editor is active.
- Distinguish dismissing a temporary surface from navigating up a content hierarchy.
- Provide a consistent visible in-app Up/Back affordance on nested screens as well as handling Android system Back.
- Preserve unsaved drafts when leaving an editor; never silently discard user work.

### Adaptive layout
- Design for content-driven breakpoints rather than a single fixed phone width.
- Use vertical layouts when horizontal space is constrained.
- Make long content scrollable and keep primary actions reachable when the keyboard is visible.
- Respect system insets and avoid placing important controls behind system UI.
- Verify layouts at the smallest supported width and with large text before declaring a screen complete.

### Controls and accessibility
- Use familiar labels and recognizable actions.
- Give touch controls comfortable hit areas; Apple recommends at least 44 × 44 pt on its platforms. FORMA should follow Android's own touch-target guidance for Android builds.
- Maintain visible focus and pressed states, logical reading order, screen-reader labels, and sufficient contrast.
- Do not communicate state by colour alone.

### Trust and recovery
- Explain errors in plain language and offer a useful next action.
- Preserve user agency, allow recovery from mistakes, and avoid destructive actions without clear intent.
- Be transparent about file-format limitations and whether an operation is viewing, editing, or exporting.

## Immediate changes triggered by this review

- Correct system Back handling for active document/editor destinations.
- Reflow module and recent-file cards vertically to avoid narrow-screen horizontal clipping.
- Make the text-note editor vertically scrollable and account for the on-screen keyboard.
- Add a dedicated physical-device review for clipped text, font scaling, compact widths, and system navigation.

## References
- [Human Interface Guidelines](https://developer.apple.com/design/human-interface-guidelines/)
- [Layout](https://developer.apple.com/design/human-interface-guidelines/layout)
- [Typography](https://developer.apple.com/design/human-interface-guidelines/typography)
- [Toolbars and navigation controls](https://developer.apple.com/design/human-interface-guidelines/toolbars)
- [Buttons](https://developer.apple.com/design/human-interface-guidelines/buttons)
