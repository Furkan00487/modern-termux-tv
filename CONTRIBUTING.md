# Contributing to Modern Termux TV

Please review these project guidelines before opening an issue or pull request.

> **Repository scope:** `Furkan00487/modern-termux` is archived and read-only. Active development takes place in [`modern-termux-tv`](https://github.com/Furkan00487/modern-termux-tv) (Android TV) and [`modern-termux-advanced`](https://github.com/Furkan00487/modern-termux-advanced) (phone/tablet with integrated X11).

## Module Layout

- `:app` — Main application, Jetpack Compose for TV UI (`androidx.tv:tv-material`), D-pad navigation policies, Low-RAM protection (`< 2 GiB` warning & `ExitKillPolicy`), and bootstrap/`mksh` installer.
- `:terminal-emulator` — Core VT terminal emulation engine.
- `:terminal-view` — Android terminal rendering and input handling.
- `:termux-shared` — Shared Termux constants, utilities, and shell/result infrastructure.

## Local Setup and Testing

```bash
git clone https://github.com/Furkan00487/modern-termux-tv.git
cd modern-termux-tv
```

Run the unit test suite (matching the GitHub Actions `Unit tests` workflow):

```bash
./gradlew test
```

Local split release builds (`./gradlew downloadBootstraps assembleRelease`) are unsigned unless signing environment secrets are configured. Official signed `arm64-v8a` and `armeabi-v7a` APKs are built exclusively in GitHub Actions.

## Pull Request Guidelines

1. **Keep changes focused:** Submit one logical change per pull request. Avoid unrelated formatting edits, drive-by refactoring, or unsolicited modifications to CI workflows and Gradle dependencies.
2. **Preserve TV UX and customizations:** Ensure changes work without a touchscreen via a standard TV D-pad remote, and preserve Compose for TV focus handling, `< 2 GiB` Low-RAM protection, `ExitKillPolicy`, and bundled `mksh` defaults.
3. **Leave version bumps to releases:** Incrementing `versionCode` in `app/build.gradle.kts` triggers bootstrap and MOTD updates in `TermuxInstaller`. Do not modify `versionCode` or `versionName` in regular feature or bugfix PRs unless coordinated with a maintainer.
4. **Commit conventions:** Use [Conventional Commits](https://www.conventionalcommits.org) prefixes (`feat:`, `fix:`, `refactor:`, `docs:`, `ci:`). Append `[skip ci]` to documentation-only commits.
5. **Verifiable submissions only:** Report only tests and device checks you actually executed. Low-effort automated pull requests with unverified descriptions or broad unrelated diffs will be closed without review.

## Issues and Support

- Search existing issues before opening a new report.
- Use the [Bug Report](https://github.com/Furkan00487/modern-termux-tv/issues/new?template=01-bug-report.yml) or [Feature Request](https://github.com/Furkan00487/modern-termux-tv/issues/new?template=02-feature-request.yml) template and fill in all required TV model, Android TV OS, and ABI details.
- For package runtime issues inside `$PREFIX`, report upstream at [termux/termux-packages](https://github.com/termux/termux-packages).

## Licensing and Attribution

This project is licensed under **GPL-3.0-only** ([`LICENSE`](LICENSE)), while `:terminal-emulator` and `:terminal-view` retain Apache-2.0 upstream notices. When porting upstream or third-party code, document origin and modifications in [`NOTICE`](NOTICE).

## Code of Conduct and Accessibility

Participation is governed by [`CODE_OF_CONDUCT.md`](CODE_OF_CONDUCT.md). User-facing UI and documentation changes must follow [`ACCESSIBILITY.md`](ACCESSIBILITY.md).

## Security

Do **not** open public issues or pull requests for security vulnerabilities. Follow [`SECURITY.md`](SECURITY.md).
