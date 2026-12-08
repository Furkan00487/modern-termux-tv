# Accessibility

This document defines the accessibility goals, contributor guidelines, supported environments, known limitations, and issue-reporting process for **Modern Termux TV**.

## Priorities

The following targets guide engineering work on this project. They describe ongoing design priorities rather than a formal third-party conformance audit:

- **Non-touch and D-pad operability:** Every terminal action, drawer control, dialog, and setting must remain reachable and operable using a standard Android TV D-pad remote or hardware keyboard without requiring touch input.
- **Focus visibility and containment:** Interactive TV controls must expose clear focus states, predictable directional navigation, and explicit focus entry/exit behavior in drawers and modal overlays.
- **Screen reader semantics:** Interactive Android Views and Jetpack Compose for TV controls should expose clear programmatic labels (`contentDescription`), roles, and state for Android TalkBack.
- **Ten-foot legibility and contrast:** Maintain a high-contrast dark palette (`TermuxTvTheme`: `#0E1113` background, `#E6ECEF` primary text, `#80CBC4` accent) suitable for television viewing distances, and avoid relying on color alone to convey status.

## Contributor Expectations

When modifying TV screens, custom views, input handlers, or documentation:

- **Interactive TV UI (`:app`, `:terminal-view`):**
  - Verify complete D-pad directional navigation (`DPAD_UP`, `DPAD_DOWN`, `DPAD_LEFT`, `DPAD_RIGHT`, `DPAD_CENTER`, `BACK`, `MENU`) without unreachable elements or focus traps.
  - Configure explicit `focusRequester` entry points when introducing new drawers, toolbars, or modal overlays.
  - Provide descriptive `contentDescription` labels on actionable icon buttons and controls; set `contentDescription = null` only on purely decorative icons.
  - Spot-check Compose semantics and run `./gradlew test` (including TV focus and Compose tests in `app/src/test/java/com/termux/app/tv/`) before submitting a pull request.
- **Documentation:**
  - Maintain sequential heading levels without skipping levels.
  - Use Markdown list syntax rather than manual indentation or symbols, write descriptive link text, and include alternative text for any images.

## Supported Environments and Current Implementation

- **Optional Touchscreen and Leanback Support:** Declares `android.hardware.touchscreen` with `android:required="false"` and registers `LEANBACK_LAUNCHER` in `app/src/main/AndroidManifest.xml` for remote-only operation.
- **Explicit D-Pad Navigation Architecture:**
  - Long-pressing `OK` (`DPAD_CENTER`) or pressing `MENU` moves focus to the **Top TV Action Bar** (`TvTerminalActionBar`).
  - Short-pressing `OK` toggles the soft keyboard at a shell prompt, or sends Enter in alternate-screen TUI applications and when the keyboard is already visible.
  - The **Sessions Drawer** (`TerminalDrawerPanel`), **TV Settings** (`TvSettingsScreen`), **About / System Report** (`TvAboutScreen`), **Extra Keys**, and **Low-RAM Warning** (`LowRamWarningOverlay`) manage explicit `focusRequester` targets and drawer/overlay focus boundaries.
- **Remote Scroll Mode:** Supports terminal history scrolling via the Top Bar **Scroll** mode or TV remote `CH+` / `CH-` keys without touch gestures.
- **Terminal Screen Reader Support (`TerminalView`):** When an Android accessibility service is enabled (`AccessibilityManager.isEnabled()`), `TerminalView` updates its content description with the current visible terminal text buffer.
- **Compose TV UI (`TermuxTvTheme`):** Implements focusable controls and semantic icon labels across settings, drawer, and dialog overlays.

## Known Limitations

- **High-frequency terminal output:** Rapidly redrawing output (build logs, progress indicators, or full-screen curses/TUI programs such as `htop` or `vim`) refreshes terminal cells continuously and is difficult for Android screen readers to track in real time.
- **Viewing distance legibility:** Depending on screen resolution and seating distance, users may need to increase the terminal font size manually.
- **Right-to-left (RTL) layout:** `android:supportsRtl="false"` is configured in `app/src/main/AndroidManifest.xml`, so RTL layout mirroring is currently disabled.

## Reporting Accessibility Issues

If you encounter unreachable focus targets, D-pad focus traps, missing `contentDescription` labels, or contrast issues on Android TV:

1. Search existing issues to avoid duplicates.
2. Open an [Accessibility Issue](https://github.com/Furkan00487/modern-termux-tv/issues/new?template=03-accessibility.yml) (or a general [Bug Report](https://github.com/Furkan00487/modern-termux-tv/issues/new?template=01-bug-report.yml)) with your TV/box model, Android TV OS version, remote or keyboard hardware, assistive service details, and steps to reproduce.

### How Reports Are Handled

- Accessibility reports are treated as technical defect feedback during triage.
- Reporters are never required to disclose medical diagnoses or personal health information.
- Where a practical workaround exists (such as hardware keyboard shortcuts, Scroll Mode, or font adjustment), it will be documented in the issue thread.
- Triage status and resolution progress are communicated directly on the GitHub issue.

## Ownership and Feedback

Accessibility documentation and triage are maintained by the repository maintainers (`Furkan00487`). Suggestions for improving this document or contributor workflows may be submitted via an issue or pull request.
