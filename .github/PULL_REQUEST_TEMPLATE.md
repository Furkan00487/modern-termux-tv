## Summary

<!-- Describe what changed and why. Reference the related issue (e.g., Fixes #123) if applicable. -->

## Scope

<!-- Check all affected modules or areas. -->

- [ ] `:app` (Android TV UI, Compose TV screens, D-pad navigation, Lifecycle, Installer)
- [ ] `:terminal-emulator`
- [ ] `:terminal-view`
- [ ] `:termux-shared`
- [ ] CI / Docs / Resources

## Verification

<!-- State only checks you actually ran and observed. -->

- [ ] `./gradlew test` passed (or awaiting GitHub Actions `Unit tests`)
- [ ] Tested on Android TV device / emulator (Android TV version, ABI, and D-pad remote check: `...`)
- [ ] Not run locally (reason: `...`)

## Checklist

- [ ] Changes are scoped strictly to this task with no unrelated refactors, dependency changes, or CI workflow edits.
- [ ] Existing Modern Termux TV customizations remain intact (Jetpack Compose for TV UI, D-pad focus/action bar behavior, `< 2 GiB` Low-RAM warning & `ExitKillPolicy`, bundled `mksh`, split `arm64-v8a` / `armeabi-v7a` support).
- [ ] Upstream attribution and license notices (`NOTICE`, `GPL-3.0-only`) are updated if external code is ported.
