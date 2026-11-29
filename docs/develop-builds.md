# EnclosureFX — Develop Builds

Development installers are built by [GitHub Actions](https://github.com/nikolajbrinch/enclosurefx/actions/workflows/build.yml) from the current development workflow. They are **not official releases**: they are unsigned, may change between builds and have not completed full install, upgrade, removal, or platform smoke testing.

## Download the latest installers

**[Open the Build workflow runs](https://github.com/nikolajbrinch/enclosurefx/actions/workflows/build.yml?query=branch%3Abuild%2Fgithub-actions-develop)**

1. Open a recent run on `build/github-actions-develop`. Prefer one with a **green** overall status.
2. On the run's **Summary** page, scroll to **Artifacts**.
3. Download the artifact for your operating system and CPU architecture.
4. Unzip the downloaded GitHub Actions artifact. For Linux, choose the appropriate `.deb` or `.rpm` from the ZIP.

**GitHub login is normally required** to download workflow artifacts. Artifact links are tied to individual runs, not permanent public installer URLs. The build workflow currently retains normal installers for **14 days** and experimental Linux ARM64 installers for **7 days**. GitHub may also remove artifacts when runs are deleted or repository policy changes.

| Platform | Artifact name in a successful build | Files inside |
| --- | --- | --- |
| Linux x64 | `enclosurefx-linux-x64-native-installers` | `.deb` and `.rpm` |
| Linux ARM64 (**experimental**) | `enclosurefx-linux-arm64-experimental-installers` | Native AArch64 `.deb` and `.rpm` |
| Windows x64 | `enclosurefx-windows-x64-unsigned-msi` | `.msi` |
| macOS ARM64 | `enclosurefx-macos-arm64-unsigned-dmg` | `.dmg` |
| macOS x64 (Intel) | `enclosurefx-macos-x64-unsigned-dmg` | `.dmg` |

An individual run may not contain all five artifacts if a packaging job failed. Green test jobs alone do **not** mean all installers were produced. Verify the artifact list for the specific run before downloading.

## Build and compatibility notes

- **Linux** packages include the application runtime. The ARM64 build has passed Maven verification and native DEB/RPM package architecture checks in CI, but is still experimental until installed and exercised on real systems.
- **Windows** MSI is unsigned and targets **x64**, not Windows ARM64.
- **macOS** DMGs are unsigned and not notarized. macOS may display security warnings when opening builds from an unidentified developer; review the source and artifact provenance before choosing whether to proceed.
- **macOS ARM64** tests run on macOS 27; the DMG is currently packaged on macOS 26 due to a `jpackage`/`hdiutil` failure observed on the macOS 27 runner.
- Each installer includes a bundled runtime through `jlink`; a separate Java installation is not intended to be necessary for end users.

## Develop builds versus releases

Develop Builds are **temporary CI artifacts**, built for testing and feedback. A future stable download page with permanent, versioned direct links should use **GitHub Releases** (including prereleases when appropriate), not the short-lived Actions artifact store.

The [release process](releasing.md) is not yet verified end-to-end. No public release or Git tag is created by the ordinary Build workflow.

See the [README](../README.md) for product information and local build instructions, or the [backlog](../backlog.md) for installer and release-readiness work.
